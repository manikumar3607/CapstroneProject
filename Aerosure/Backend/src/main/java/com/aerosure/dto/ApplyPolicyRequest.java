package com.aerosure.dto;

import com.aerosure.entity.PaymentFrequency;

public record ApplyPolicyRequest(Long policyProductId, Long assetId,PaymentFrequency paymentFrequency) {
}
