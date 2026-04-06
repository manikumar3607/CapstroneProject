package com.aerosure.controller;

import com.aerosure.entity.PolicyProduct;
import com.aerosure.service.PolicyProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policy-products")
public class PolicyProductController {

    @Autowired
    private PolicyProductService policyProductService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PolicyProduct> createPolicyProduct(@RequestBody PolicyProduct policyProduct) {
        return ResponseEntity.ok(policyProductService.createPolicyProduct(policyProduct));
    }

    @GetMapping
    public ResponseEntity<List<PolicyProduct>> getAllPolicyProducts() {
        return ResponseEntity.ok(policyProductService.getAllPolicyProducts());
    }

    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PolicyProduct> toggleStatus(@PathVariable("id") Long id) {
        return ResponseEntity.ok(policyProductService.toggleStatus(id));
    }
}
