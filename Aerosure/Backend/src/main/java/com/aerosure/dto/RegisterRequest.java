package com.aerosure.dto;

public record RegisterRequest(String username, String password, String companyName, String contactEmail) {
}
