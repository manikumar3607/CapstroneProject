package com.aerosure.dto;

import com.aerosure.entity.PolicyStatus;
import com.aerosure.entity.PaymentFrequency;

import java.time.LocalDateTime;

public record PolicyDTO(
        Long id,
        // Asset fields (flattened to avoid @JsonIgnore issues)
        Long assetId,
        String assetModel,
        String assetManufacturer,
        String assetSerialNumber,
        Integer assetManufacturingYear,
        Double assetEstimatedValue,
        // Policy Product fields
        Long productId,
        String productName,
        Double productBaseRate,
        Double maxCoverageAmount,
        Double aggregateLimit,
        Double deductibleAmount,
        Integer durationInMonths,
        // Policy fields
        Double riskScore,
        Double premium,
        PolicyStatus status,
        Boolean isPaid,
        PaymentFrequency paymentFrequency,
        Double totalPaidOut,
        Double totalPaidPremiums,
        LocalDateTime startDate,
        LocalDateTime expiryDate,
        LocalDateTime lastRenewalDate,
        // Assigned underwriter
        Long assignedUnderwriterId,
        String assignedUnderwriterUsername,
        // Approved by
        String approvedByUsername,
        // Customer
        Long customerId,
        String customerCompanyName
) {}
