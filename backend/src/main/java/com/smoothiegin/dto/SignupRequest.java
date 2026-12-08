package com.smoothiegin.dto;

public record SignupRequest(
        String email,
        String password,
        String displayName
) {
}
