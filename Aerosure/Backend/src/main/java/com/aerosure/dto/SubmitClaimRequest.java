package com.aerosure.dto;

public record SubmitClaimRequest(Long policyId, Double claimAmount, String incidentDescription) {
}
