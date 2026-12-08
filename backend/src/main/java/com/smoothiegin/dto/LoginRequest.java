package com.smoothiegin.dto;

public record LoginRequest(
        String email,
        String password
) {
}
