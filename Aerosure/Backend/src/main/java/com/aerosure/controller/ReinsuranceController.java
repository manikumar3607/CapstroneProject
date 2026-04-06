package com.aerosure.controller;

import com.aerosure.dto.ReinsuranceRequest;
import com.aerosure.entity.Reinsurance;
import com.aerosure.service.ReinsuranceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reinsurances")
public class ReinsuranceController {

    @Autowired
    private ReinsuranceService reinsuranceService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Reinsurance> addReinsurance(@RequestBody ReinsuranceRequest request) {
        return ResponseEntity.ok(reinsuranceService.addReinsurance(
                request.policyId(), request.reinsurerName(), request.sharePercentage()));
    }

    @GetMapping
    public ResponseEntity<List<Reinsurance>> getAllReinsurances() {
        return ResponseEntity.ok(reinsuranceService.getAllReinsurances());
    }
}
