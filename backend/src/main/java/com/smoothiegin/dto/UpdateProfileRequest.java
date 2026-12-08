package com.smoothiegin.dto;

public record UpdateProfileRequest(
        String displayName,
        Integer dailyProteinGoal,
        Integer dailyCalorieGoal
) {
}
