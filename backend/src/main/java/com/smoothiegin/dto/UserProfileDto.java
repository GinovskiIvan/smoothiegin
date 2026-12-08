package com.smoothiegin.dto;

public record UserProfileDto(
        String email,
        String displayName,
        Integer dailyProteinGoal,
        Integer dailyCalorieGoal
) {
}
