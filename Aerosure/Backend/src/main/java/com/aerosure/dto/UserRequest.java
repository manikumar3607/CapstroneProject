package com.aerosure.dto;

import com.aerosure.entity.Role;

public record UserRequest(String username, String password, Role role) {
}
