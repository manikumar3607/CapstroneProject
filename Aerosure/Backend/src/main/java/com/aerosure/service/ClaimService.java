package com.aerosure.service;

import com.aerosure.entity.*;
import com.aerosure.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ClaimService {

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ReinsuranceRepository reinsuranceRepository;

    @Value("${aerosure.upload.dir:uploads/claims}")
    private String uploadDir;

    public Claim submitClaim(Long policyId, Double claimAmount, String incidentDescription) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new com.aerosure.exception.ResourceNotFoundException("Policy not found"));

        if (policy.getStatus() != PolicyStatus.ACTIVE) {
            throw new com.aerosure.exception.AerosureException("Cannot submit claim for non-active policy");
        }

        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        // 1. Expiry Check
        if (policy.getExpiryDate() != null && now.isAfter(policy.getExpiryDate())) {
            throw new com.aerosure.exception.AerosureException("Policy has expired on " + policy.getExpiryDate());
        }

        PolicyProduct product = policy.getPolicyProduct();

        // 2. Interval Check (Claim-to-Claim duration)
        if (product.getMinClaimIntervalDays() != null) {
            claimRepository.findFirstByPolicyIdOrderBySubmissionDateDesc(policyId).ifPresent(lastClaim -> {
                long daysSinceLast = java.time.temporal.ChronoUnit.DAYS.between(lastClaim.getSubmissionDate(), now);
                if (daysSinceLast < product.getMinClaimIntervalDays()) {
                    throw new com.aerosure.exception.ClaimIntervalException("Must wait at least " + 
                        product.getMinClaimIntervalDays() + " days between claims. " + 
                        (product.getMinClaimIntervalDays() - daysSinceLast) + " days remaining.");
                }
            });
        }

        // 3. Per-Claim Limit Check
        if (product.getMaxCoverageAmount() != null && claimAmount > product.getMaxCoverageAmount()) {
            throw new com.aerosure.exception.InsufficientCoverageException("Claim amount exceeds the per-claim limit of " + 
                product.getMaxCoverageAmount());
        }

        // 5. Aggregate Limit Check
        Double remainingLimit = product.getAggregateLimit() != null ? 
            product.getAggregateLimit() - (policy.getTotalPaidOut() != null ? policy.getTotalPaidOut() : 0.0) : Double.MAX_VALUE;

        if (claimAmount > remainingLimit) {
            throw new com.aerosure.exception.AggregateLimitExceededException(
                "Claim amount " + claimAmount + " exceeds the remaining policy coverage of " + remainingLimit);
        }

        // Authorized Payout Logic removed from here and moved to approval stage
        // to record the exact requested claimAmount.

        // Existing Active Claim Check (Duplicate prevention)
        boolean hasActiveClaim = claimRepository.findAll().stream()
                .anyMatch(c -> c.getPolicy().getId().equals(policyId) && 
                               (c.getStatus() == ClaimStatus.PENDING_ASSIGNMENT || 
                                c.getStatus() == ClaimStatus.UNDER_REVIEW));
        
        if (hasActiveClaim) {
            throw new com.aerosure.exception.AerosureException("A claim for this policy is already being processed.");
        }

        Claim claim = Claim.builder()
                .policy(policy)
                .claimAmount(claimAmount)
                .incidentDescription(incidentDescription)
                .status(ClaimStatus.PENDING_ASSIGNMENT)
                .submissionDate(now)
                .build();

        Claim savedClaim = claimRepository.save(claim);

        // Notify Admins
        userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .forEach(admin -> notificationService.createNotification(admin, 
                    "New claim #" + savedClaim.getId() + " requires assignment.", "CLAIM_ASSIGNMENT"));

        return savedClaim;
    }

    public Claim uploadDocument(Long claimId, MultipartFile file) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        try {
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);

            String uniqueFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            claim.setDocumentPath(filePath.toString());
            claim.setDocumentOriginalName(file.getOriginalFilename());
            return claimRepository.save(claim);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store document: " + e.getMessage());
        }
    }

    public Claim assignClaimsOfficer(Long claimId, Long officerId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        claim.setAssignedClaimsOfficer(officer);
        claim.setStatus(ClaimStatus.UNDER_REVIEW);
        Claim savedClaim = claimRepository.save(claim);

        notificationService.createNotification(officer, 
            "Claim #" + claimId + " has been assigned to you for review.", "CLAIM_REVIEW");

        return savedClaim;
    }

    public Claim approveClaim(Long claimId, String officerUsername) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        User officer = userRepository.findByUsername(officerUsername)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        // Calculate Payout based on mathematical business logic
        Policy policy = claim.getPolicy();
        PolicyProduct product = policy.getPolicyProduct();
        
        double requestedAmount = claim.getClaimAmount();
        double coverageLimit = product.getAggregateLimit() != null ? product.getAggregateLimit() : Double.MAX_VALUE;
        double totalPaidBefore = policy.getTotalPaidOut() != null ? policy.getTotalPaidOut() : 0.0;
        double deductible = product.getDeductibleAmount() != null ? product.getDeductibleAmount() : 0.0;
        
        // Payout = min(ClaimAmount, CoverageLimit - TotalPaidOut) - Deductible
        double maxAvailable = Math.max(0, coverageLimit - totalPaidBefore);
        double calculatedPayout = Math.min(requestedAmount, maxAvailable) - deductible;
        final double finalPayout = Math.max(0, calculatedPayout);
        
        claim.setApprovedPayoutAmount(finalPayout);
        claim.setStatus(ClaimStatus.APPROVED);
        claim.setReviewedBy(officer);
        Claim savedClaim = claimRepository.save(claim);

        // Update Policy Aggregate Payout
        policy.setTotalPaidOut(totalPaidBefore + finalPayout);
        policyRepository.save(policy);

        // Reinsurance Share Calculation
        reinsuranceRepository.findByPolicyId(policy.getId()).ifPresent(re -> {
            double reinsurerShare = (finalPayout * re.getSharePercentage()) / 100.0;
            // In a real system, we would trigger a payment from the reinsurer here.
            // For Aerosure, we'll notify the admin about the reinsurance recovery.
            userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .forEach(admin -> notificationService.createNotification(admin, 
                    "Reinsurance recovery of " + reinsurerShare + " triggered for Claim #" + claimId + 
                    " from " + re.getReinsurerName(), "REINSURANCE_RECOVERY"));
        });

        // Notify Customer and Admin
        User customerUser = claim.getPolicy().getAerospaceAsset().getCustomer().getUser();
        notificationService.createNotification(customerUser, 
            "Your claim #" + claimId + " has been approved for a payout of $" + finalPayout + " (Requested: $" + requestedAmount + ").", "CLAIM_APPROVED");
        
        userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .forEach(admin -> notificationService.createNotification(admin, 
                    "Claim #" + claimId + " has been approved.", "CLAIM_APPROVED"));

        return savedClaim;
    }

    public Claim rejectClaim(Long claimId, String officerUsername) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        User officer = userRepository.findByUsername(officerUsername)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        claim.setStatus(ClaimStatus.REJECTED);
        claim.setReviewedBy(officer);
        Claim savedClaim = claimRepository.save(claim);

        // Notify Customer
        User customerUser = claim.getPolicy().getAerospaceAsset().getCustomer().getUser();
        notificationService.createNotification(customerUser, 
            "Your claim #" + claimId + " has been rejected.", "CLAIM_REJECTED");

        return savedClaim;
    }

    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    public List<Claim> getClaimsByCustomer(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return claimRepository.findByPolicyAerospaceAssetCustomerId(customer.getId());
    }

    public List<Claim> getClaimsByOfficer(String username) {
        return claimRepository.findByAssignedClaimsOfficerUsername(username);
    }

    public Claim getClaimById(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new com.aerosure.exception.ResourceNotFoundException("Claim not found"));
    }
}

