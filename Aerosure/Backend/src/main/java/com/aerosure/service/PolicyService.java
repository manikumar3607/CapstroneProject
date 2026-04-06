package com.aerosure.service;

import com.aerosure.dto.ApplyPolicyRequest;
import com.aerosure.entity.AerospaceAsset;
import com.aerosure.entity.PaymentFrequency;
import com.aerosure.entity.Policy;
import com.aerosure.entity.PolicyProduct;
import com.aerosure.entity.PolicyStatus;
import com.aerosure.entity.Role;
import com.aerosure.entity.User;
import com.aerosure.entity.Customer;
import com.aerosure.repository.AerospaceAssetRepository;
import com.aerosure.repository.PolicyProductRepository;
import com.aerosure.repository.PolicyRepository;
import com.aerosure.repository.UserRepository;
import com.aerosure.repository.ClaimRepository;
import com.aerosure.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PolicyService {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private PolicyProductRepository policyProductRepository;

    @Autowired
    private AerospaceAssetRepository aerospaceAssetRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private NotificationService notificationService;

    public Policy applyPolicy(ApplyPolicyRequest request) {
        if (request == null || request.policyProductId() == null || request.assetId() == null) {
            throw new RuntimeException("Missing required policy application details (Product ID or Asset ID)");
        }
        
        Long policyProductId = request.policyProductId();
        Long assetId = request.assetId();
        
        PolicyProduct policyProduct = policyProductRepository.findById(policyProductId)
                .orElseThrow(() -> new RuntimeException("Policy Product not found for ID: " + policyProductId));

        if (!policyProduct.isActive()) {
            throw new RuntimeException("This policy product is currently inactive and cannot be applied for.");
        }

        AerospaceAsset asset = aerospaceAssetRepository.findById(assetId)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        // Validation: Check if asset already has an active or pending policy for this product
        boolean exists = policyRepository.findAll().stream()
                .anyMatch(p -> p.getAerospaceAsset().getId().equals(assetId) &&
                               p.getPolicyProduct().getId().equals(policyProductId) &&
                               (p.getStatus() == PolicyStatus.ACTIVE || 
                                p.getStatus() == PolicyStatus.PENDING_ASSIGNMENT ||
                                p.getStatus() == PolicyStatus.UNDER_REVIEW ||
                                p.getStatus() == PolicyStatus.APPROVED));
        
        if (exists) {
            throw new RuntimeException("This asset already has an active or pending policy application for this product.");
        }

        PaymentFrequency freq = request.paymentFrequency() != null ? request.paymentFrequency() : PaymentFrequency.ANNUAL;

        // Compute estimated risk score and premium at application time so the UI never shows 0
        double estimatedRisk = calculateRiskScore(asset, policyProduct);
        double estimatedPremium = calculatePremium(
                policyProduct.getBaseRate(),
                asset.getEstimatedValue(),
                policyProduct.getMaxCoverageAmount(),
                estimatedRisk,
                freq);

        Policy policy = Policy.builder()
                .policyProduct(policyProduct)
                .aerospaceAsset(asset)
                .riskScore(estimatedRisk)
                .premium(estimatedPremium)
                .status(PolicyStatus.PENDING_ASSIGNMENT)
                .isPaid(false)
                .paymentFrequency(freq)
                .build();

        Policy savedPolicy = policyRepository.save(policy);

        // Notify Admins
        userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .forEach(admin -> notificationService.createNotification(admin, 
                    "New policy application #" + savedPolicy.getId() + " requires assignment.", "POLICY_ASSIGNMENT"));

        return savedPolicy;
    }

    /**
     * Multi-factor AI Risk Scoring Engine.
     * Combines 5 weighted factors into a normalized 1.0–10.0 risk score.
     */
    private double calculateRiskScore(AerospaceAsset asset) {
        return calculateRiskScore(asset, null);
    }

    private double calculateRiskScore(AerospaceAsset asset, PolicyProduct product) {
        if (asset == null) return 1.0;

        // --- Factor 1: Aircraft Age (weight 25%) ---
        int currentYear = java.time.LocalDate.now().getYear();
        int mfgYear = (asset.getManufacturingYear() != null) ? asset.getManufacturingYear() : currentYear;
        int age = Math.max(0, currentYear - mfgYear);
        // 0-5 years: low, 5-15: medium, 15-30: high, 30+: very high
        double ageFactor = Math.min(age * 0.15, 10.0);

        // --- Factor 2: Asset Value Tier (weight 20%) ---
        double value = (asset.getEstimatedValue() != null) ? asset.getEstimatedValue() : 0.0;
        double valueFactor;
        if (value < 100_000) valueFactor = 1.0;
        else if (value < 500_000) valueFactor = 3.0;
        else if (value < 2_000_000) valueFactor = 5.5;
        else if (value < 10_000_000) valueFactor = 7.0;
        else valueFactor = 9.0;

        // --- Factor 3: Coverage-to-Value Ratio (weight 20%) ---
        double coverageRatio = 1.0;
        if (product != null && product.getMaxCoverageAmount() != null && value > 0) {
            coverageRatio = Math.min(product.getMaxCoverageAmount() / value, 3.0);
        }
        double coverageFactor = Math.min(coverageRatio * 3.0, 10.0);

        // --- Factor 4: Product Base Rate (weight 15%) ---
        double baseRate = (product != null && product.getBaseRate() != null) ? product.getBaseRate() : 1.0;
        // Maps base rate (typically 0.5–5.0%) to risk factor
        double rateFactor = Math.min(baseRate * 2.0, 10.0);

        // --- Factor 5: Claims History on this Asset (weight 20%) ---
        long claimsCount = claimRepository.findByPolicyAerospaceAssetCustomerId(
                asset.getCustomer() != null ? asset.getCustomer().getId() : 0L
        ).stream()
                .filter(c -> c.getPolicy() != null && c.getPolicy().getAerospaceAsset() != null
                        && c.getPolicy().getAerospaceAsset().getId().equals(asset.getId()))
                .count();
        double claimsFactor = Math.min(claimsCount * 2.5, 10.0);

        // --- Weighted Combination ---
        double weightedScore = (ageFactor * 0.25)
                + (valueFactor * 0.20)
                + (coverageFactor * 0.20)
                + (rateFactor * 0.15)
                + (claimsFactor * 0.20);

        // Normalize to 1.0–10.0 range
        double finalScore = Math.max(1.0, Math.min(weightedScore, 10.0));
        return Math.round(finalScore * 100.0) / 100.0;
    }

    private double calculatePremium(Double baseRate, Double estimatedValue, Double maxCoverageAmount, double riskScore, PaymentFrequency frequency) {
        // Guard against nulls — treat missing inputs as safe defaults
        double rate = (baseRate != null) ? baseRate : 0.0;
        double value = (estimatedValue != null && estimatedValue > 0) ? estimatedValue : 0.0;
        double coverage = (maxCoverageAmount != null && maxCoverageAmount > 0) ? maxCoverageAmount : value;

        // The insured value is capped at the lesser of the asset value and the policy coverage limit
        double insuredValue = Math.min(value, coverage);
        double annualPremium = (insuredValue * rate / 100.0) * riskScore;

        if (frequency == PaymentFrequency.MONTHLY) {
            // 5% commercial surcharge for monthly financing, divided by 12
            return Math.round((annualPremium * 1.05) / 12.0 * 100.0) / 100.0;
        }

        return Math.round(annualPremium * 100.0) / 100.0;
    }

    public Policy assignUnderwriter(Long policyId, Long underwriterId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));
        User underwriter = userRepository.findById(underwriterId)
                .orElseThrow(() -> new RuntimeException("Underwriter not found"));

        policy.setAssignedUnderwriter(underwriter);
        policy.setStatus(PolicyStatus.UNDER_REVIEW);
        Policy savedPolicy = policyRepository.save(policy);

        notificationService.createNotification(underwriter, 
            "Policy #" + policyId + " has been assigned to you for review.", "POLICY_REVIEW");

        return savedPolicy;
    }

    public Policy approvePolicy(Long policyId, String underwriterUsername) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        User underwriter = userRepository.findByUsername(underwriterUsername)
                .orElseThrow(() -> new RuntimeException("Underwriter not found"));

        // Risk score and premium are already calculated upon application
        // and may have been manually adjusted by the underwriter.
        // We persist the current values rather than overriding them.

        policy.setStatus(PolicyStatus.APPROVED);
        policy.setApprovedBy(underwriter);
        Policy savedPolicy = policyRepository.save(policy);

        // Notify Customer to pay
        User customerUser = policy.getAerospaceAsset().getCustomer().getUser();
        notificationService.createNotification(customerUser, 
            "Your policy application #" + policyId + " has been approved! Please proceed with payment.", "POLICY_PAYMENT");

        return savedPolicy;
    }

    public Policy rejectPolicy(Long policyId, String underwriterUsername) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        User underwriter = userRepository.findByUsername(underwriterUsername)
                .orElseThrow(() -> new RuntimeException("Underwriter not found"));

        policy.setStatus(PolicyStatus.REJECTED);
        policy.setApprovedBy(underwriter);
        Policy savedPolicy = policyRepository.save(policy);

        // Notify Customer
        User customerUser = policy.getAerospaceAsset().getCustomer().getUser();
        notificationService.createNotification(customerUser, 
            "Your policy application #" + policyId + " has been rejected.", "POLICY_REJECTED");

        return savedPolicy;
    }

    public Policy payPolicy(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));
        
        if (policy.getStatus() != PolicyStatus.APPROVED && policy.getStatus() != PolicyStatus.EXPIRED) {
            throw new RuntimeException("Policy cannot be paid until it is approved or expired.");
        }

        policy.setIsPaid(true);
        policy.setStatus(PolicyStatus.ACTIVE);
        
        // Initial Payment Tracks
        if (policy.getTotalPaidPremiums() == null) {
            policy.setTotalPaidPremiums(0.0);
        }
        policy.setTotalPaidPremiums(policy.getTotalPaidPremiums() + policy.getPremium());

        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        if (policy.getStartDate() == null) {
            policy.setStartDate(now);
        }
        if (policy.getPolicyProduct().getDurationInMonths() != null) {
            policy.setExpiryDate(now.plusMonths(policy.getPolicyProduct().getDurationInMonths()));
        }

        Policy savedPolicy = policyRepository.save(policy);

        // Notify Admin and Underwriter
        if (policy.getAssignedUnderwriter() != null) {
            notificationService.createNotification(policy.getAssignedUnderwriter(), 
                "Payment received for policy #" + policyId + ". It is now active.", "POLICY_PAID");
        }
        
        userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .forEach(admin -> notificationService.createNotification(admin, 
                    "Payment received for policy #" + policyId + ". It is now active.", "POLICY_PAID"));

        return savedPolicy;
    }

    public Policy renewPolicy(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        // Only allow renewal if expired or limit reached
        boolean isExpired = policy.getExpiryDate() != null && java.time.LocalDateTime.now().isAfter(policy.getExpiryDate());
        boolean limitReached = policy.getTotalPaidOut() != null && policy.getPolicyProduct().getAggregateLimit() != null && policy.getTotalPaidOut() >= policy.getPolicyProduct().getAggregateLimit();

        if (!isExpired && !limitReached) {
            throw new RuntimeException("Policy does not require renewal yet.");
        }

        // Reset for new term
        policy.setTotalPaidOut(0.0);
        policy.setStatus(PolicyStatus.ACTIVE); 
        policy.setStartDate(java.time.LocalDateTime.now());
        if (policy.getPolicyProduct().getDurationInMonths() != null) {
            policy.setExpiryDate(policy.getStartDate().plusMonths(policy.getPolicyProduct().getDurationInMonths()));
        }
        policy.setLastRenewalDate(java.time.LocalDateTime.now());
        
        if (policy.getTotalPaidPremiums() == null) {
            policy.setTotalPaidPremiums(0.0);
        }
        policy.setTotalPaidPremiums(policy.getTotalPaidPremiums() + policy.getPremium());

        return policyRepository.save(policy);
    }

    /**
     * Allows an Underwriter to override the AI-computed risk score and premium.
     */
    public Policy updateRiskAndPremium(Long policyId, Double newRiskScore, Double newPremium) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        if (newRiskScore != null) {
            policy.setRiskScore(Math.max(1.0, Math.min(newRiskScore, 10.0)));
        }
        if (newPremium != null && newPremium > 0) {
            policy.setPremium(Math.round(newPremium * 100.0) / 100.0);
        }

        return policyRepository.save(policy);
    }

    @Autowired
    private CustomerRepository customerRepository;

    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    public List<Policy> getPoliciesByCustomer(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return policyRepository.findByAerospaceAssetCustomerId(customer.getId());
    }

    public List<Policy> getPoliciesByUnderwriter(String username) {
        return policyRepository.findByAssignedUnderwriterUsername(username);
    }

    // ──────────────── DTO Methods (no @JsonIgnore issues) ────────────────

    public List<com.aerosure.dto.PolicyDTO> getAllPoliciesAsDTO() {
        return policyRepository.findAll().stream().map(this::toDTO).toList();
    }

    public List<com.aerosure.dto.PolicyDTO> getPoliciesByCustomerAsDTO(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return policyRepository.findByAerospaceAssetCustomerId(customer.getId())
                .stream().map(this::toDTO).toList();
    }

    public List<com.aerosure.dto.PolicyDTO> getPoliciesByUnderwriterAsDTO(String username) {
        return policyRepository.findByAssignedUnderwriterUsername(username)
                .stream().map(this::toDTO).toList();
    }

    public com.aerosure.dto.PolicyDTO toDTO(Policy p) {
        AerospaceAsset asset = p.getAerospaceAsset();
        com.aerosure.entity.PolicyProduct prod = p.getPolicyProduct();
        return new com.aerosure.dto.PolicyDTO(
                p.getId(),
                asset != null ? asset.getId() : null,
                asset != null ? asset.getModel() : null,
                asset != null ? asset.getManufacturer() : null,
                asset != null ? asset.getSerialNumber() : null,
                asset != null ? asset.getManufacturingYear() : null,
                asset != null ? asset.getEstimatedValue() : null,
                prod != null ? prod.getId() : null,
                prod != null ? prod.getName() : null,
                prod != null ? prod.getBaseRate() : null,
                prod != null ? prod.getMaxCoverageAmount() : null,
                prod != null ? prod.getAggregateLimit() : null,
                prod != null ? prod.getDeductibleAmount() : null,
                prod != null ? prod.getDurationInMonths() : null,
                p.getRiskScore(),
                p.getPremium(),
                p.getStatus(),
                p.getIsPaid(),
                p.getPaymentFrequency(),
                p.getTotalPaidOut(),
                p.getTotalPaidPremiums(),
                p.getStartDate(),
                p.getExpiryDate(),
                p.getLastRenewalDate(),
                p.getAssignedUnderwriter() != null ? p.getAssignedUnderwriter().getId() : null,
                p.getAssignedUnderwriter() != null ? p.getAssignedUnderwriter().getUsername() : null,
                p.getApprovedBy() != null ? p.getApprovedBy().getUsername() : null,
                asset != null && asset.getCustomer() != null ? asset.getCustomer().getId() : null,
                asset != null && asset.getCustomer() != null ? asset.getCustomer().getCompanyName() : null
        );
    }
}
