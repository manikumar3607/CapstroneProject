package com.aerosure.controller;

import com.aerosure.dto.ApplyPolicyRequest;
import com.aerosure.dto.PolicyDTO;
import com.aerosure.entity.Policy;
import com.aerosure.service.PolicyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    @Autowired
    private PolicyService policyService;

    @PostMapping("/apply")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PolicyDTO> applyPolicy(@RequestBody ApplyPolicyRequest request) {
        Policy saved = policyService.applyPolicy(request);
        return ResponseEntity.ok(policyService.toDTO(saved));
    }

    @PostMapping("/{policyId}/approve")
    @PreAuthorize("hasRole('UNDERWRITER') or hasRole('ADMIN')")
    public ResponseEntity<PolicyDTO> approvePolicy(
            @PathVariable("policyId") Long policyId,
            Authentication authentication) {
        String underwriterUsername = authentication.getName();
        return ResponseEntity.ok(policyService.toDTO(policyService.approvePolicy(policyId, underwriterUsername)));
    }

    @PostMapping("/{policyId}/reject")
    @PreAuthorize("hasRole('UNDERWRITER') or hasRole('ADMIN')")
    public ResponseEntity<PolicyDTO> rejectPolicy(
            @PathVariable("policyId") Long policyId,
            Authentication authentication) {
        String underwriterUsername = authentication.getName();
        return ResponseEntity.ok(policyService.toDTO(policyService.rejectPolicy(policyId, underwriterUsername)));
    }

    @PostMapping("/{policyId}/assign/{underwriterId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PolicyDTO> assignUnderwriter(
            @PathVariable("policyId") Long policyId,
            @PathVariable("underwriterId") Long underwriterId) {
        return ResponseEntity.ok(policyService.toDTO(policyService.assignUnderwriter(policyId, underwriterId)));
    }

    @PostMapping("/{policyId}/pay")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PolicyDTO> payPolicy(@PathVariable("policyId") Long policyId) {
        return ResponseEntity.ok(policyService.toDTO(policyService.payPolicy(policyId)));
    }

    @PutMapping("/{policyId}/risk")
    @PreAuthorize("hasRole('UNDERWRITER') or hasRole('ADMIN')")
    public ResponseEntity<PolicyDTO> updateRisk(
            @PathVariable("policyId") Long policyId,
            @RequestBody java.util.Map<String, Object> body) {
        Double riskScore = body.get("riskScore") != null ? Double.valueOf(body.get("riskScore").toString()) : null;
        Double premium = body.get("premium") != null ? Double.valueOf(body.get("premium").toString()) : null;
        return ResponseEntity.ok(policyService.toDTO(policyService.updateRiskAndPremium(policyId, riskScore, premium)));
    }

    @PostMapping("/{policyId}/renew")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PolicyDTO> renewPolicy(@PathVariable("policyId") Long policyId) {
        return ResponseEntity.ok(policyService.toDTO(policyService.renewPolicy(policyId)));
    }

    @GetMapping
    public ResponseEntity<List<PolicyDTO>> getAllPolicies(Authentication authentication) {
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isUnderwriter = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_UNDERWRITER"));
        boolean isCustomer = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));

        if (isAdmin) {
            return ResponseEntity.ok(policyService.getAllPoliciesAsDTO());
        } else if (isUnderwriter) {
            return ResponseEntity.ok(policyService.getPoliciesByUnderwriterAsDTO(username));
        } else if (isCustomer) {
            return ResponseEntity.ok(policyService.getPoliciesByCustomerAsDTO(username));
        } else {
            return ResponseEntity.ok(Collections.emptyList());
        }
    }
}
