package com.aerosure.controller;

import com.aerosure.dto.SubmitClaimRequest;
import com.aerosure.entity.Claim;
import com.aerosure.service.ClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    @Autowired
    private ClaimService claimService;

    @Autowired
    private com.aerosure.service.AIVerificationService aiVerificationService;

    @PostMapping("/{claimId}/ai-verify")
    @PreAuthorize("hasRole('CLAIMS_OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<?> verifyClaimWithAI(@PathVariable("claimId") Long claimId) {
        try {
            com.aerosure.dto.AIVerdict verdict = aiVerificationService.verifyClaim(claimId);
            return ResponseEntity.ok(verdict);
        } catch (Exception e) {
            String fullError = "AI Verification Exception: " + e.getMessage();
            if (e.getCause() != null) {
                fullError += " | Cause: " + e.getCause().getMessage();
            }
            return ResponseEntity.status(500).body(java.util.Map.of("message", fullError));
        }
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Claim> submitClaim(@RequestBody SubmitClaimRequest request) {
        return ResponseEntity.ok(claimService.submitClaim(request.policyId(), request.claimAmount(), request.incidentDescription()));
    }

    @PostMapping(value = "/{claimId}/upload", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Claim> uploadDocument(
            @PathVariable("claimId") Long claimId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(claimService.uploadDocument(claimId, file));
    }

    @PostMapping("/{claimId}/approve")
    @PreAuthorize("hasRole('CLAIMS_OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<Claim> approveClaim(
            @PathVariable("claimId") Long claimId,
            Authentication authentication) {
        String officerUsername = authentication.getName();
        return ResponseEntity.ok(claimService.approveClaim(claimId, officerUsername));
    }

    @PostMapping("/{claimId}/reject")
    @PreAuthorize("hasRole('CLAIMS_OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<Claim> rejectClaim(
            @PathVariable("claimId") Long claimId,
            Authentication authentication) {
        String officerUsername = authentication.getName();
        return ResponseEntity.ok(claimService.rejectClaim(claimId, officerUsername));
    }

    @PostMapping("/{claimId}/assign/{officerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Claim> assignClaimsOfficer(
            @PathVariable("claimId") Long claimId,
            @PathVariable("officerId") Long officerId) {
        return ResponseEntity.ok(claimService.assignClaimsOfficer(claimId, officerId));
    }

    @GetMapping
    public ResponseEntity<List<Claim>> getAllClaims(Authentication authentication) {
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isOfficer = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLAIMS_OFFICER"));
        boolean isCustomer = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));

        if (isAdmin) {
            return ResponseEntity.ok(claimService.getAllClaims());
        } else if (isOfficer) {
            return ResponseEntity.ok(claimService.getClaimsByOfficer(username));
        } else if (isCustomer) {
            return ResponseEntity.ok(claimService.getClaimsByCustomer(username));
        } else {
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
    }

    @org.springframework.beans.factory.annotation.Value("${aerosure.upload.dir:uploads/claims}")
    private String uploadDir;

    @GetMapping("/{claimId}/document")
    @PreAuthorize("hasRole('CLAIMS_OFFICER') or hasRole('ADMIN') or hasRole('CUSTOMER')")
    public ResponseEntity<org.springframework.core.io.Resource> downloadDocument(@PathVariable Long claimId) {
        Claim claim = claimService.getClaimById(claimId);
        if (claim.getDocumentPath() == null) {
            throw new com.aerosure.exception.ResourceNotFoundException("Document not found for this claim");
        }

        try {
            // Robust path resolution:
            // 1. Try the stored path directly
            java.nio.file.Path path = java.nio.file.Paths.get(claim.getDocumentPath());
            
            // 2. If it's relative and doesn't exist, try resolving it from the project root or uploadDir
            if (!java.nio.file.Files.exists(path)) {
                // Try to find it just by filename in the configured uploadDir
                java.nio.file.Path fileName = path.getFileName();
                path = java.nio.file.Paths.get(uploadDir).resolve(fileName);
            }

            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(path.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                // If still not found, throw 404 instead of 500 to be cleaner, 
                // but include detail for debugging.
                throw new com.aerosure.exception.ResourceNotFoundException(
                    "Could not read file: " + claim.getDocumentOriginalName() + " (at path: " + path.toAbsolutePath() + ")");
            }

            String contentType = "application/octet-stream";
            try {
                contentType = org.springframework.http.MediaTypeFactory.getMediaType(resource)
                        .orElse(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
                        .toString();
            } catch (Exception e) {
                // Ignore
            }

            return ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.parseMediaType(contentType))
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + claim.getDocumentOriginalName() + "\"")
                    .body(resource);

        } catch (java.net.MalformedURLException e) {
            throw new RuntimeException("Error resolving file URL: " + e.getMessage());
        }
    }
}

