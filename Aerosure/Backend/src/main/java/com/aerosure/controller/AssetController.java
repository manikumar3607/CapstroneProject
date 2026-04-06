package com.aerosure.controller;

import com.aerosure.entity.AerospaceAsset;
import com.aerosure.service.AssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    @Autowired
    private AssetService assetService;

    @PostMapping("/{customerId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<AerospaceAsset> registerAsset(
            @PathVariable("customerId") Long customerId,
            @RequestBody AerospaceAsset asset) {

        return ResponseEntity.ok(assetService.registerAsset(customerId, asset));
    }

    @GetMapping
    public ResponseEntity<List<AerospaceAsset>> getAllAssets(org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isCustomer = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));

        if (isAdmin) {
            return ResponseEntity.ok(assetService.getAllAssets());
        } else if (isCustomer) {
            return ResponseEntity.ok(assetService.getAssetsByCustomer(username));
        } else {
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
    }
}
