package com.aerosure.dto;

public record ReinsuranceRequest(Long policyId, String reinsurerName, Double sharePercentage) {
}
