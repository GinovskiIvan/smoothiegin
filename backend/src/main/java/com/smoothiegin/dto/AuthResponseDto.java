package com.smoothiegin.dto;

public record AuthResponseDto(
        String token,
        UserProfileDto user
) {
}
