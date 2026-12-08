package com.smoothiegin.service;

import com.smoothiegin.dto.UpdateProfileRequest;
import com.smoothiegin.dto.UserProfileDto;
import com.smoothiegin.model.UserAccount;
import com.smoothiegin.repository.UserAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
public class UserProfileService {

    private static final int MAX_DISPLAY_NAME = 80;
    private static final int MIN_PROTEIN = 1;
    private static final int MAX_PROTEIN = 400;
    private static final int MIN_CALORIES = 1;
    private static final int MAX_CALORIES = 10000;

    private final UserAccountRepository userAccountRepository;

    public UserProfileService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(Long userId) {
        return AuthService.toProfile(requireUser(userId));
    }

    @Transactional
    public UserProfileDto updateProfile(Long userId, UpdateProfileRequest request) {
        if (request == null) {
            throw badRequest("body is required");
        }
        String displayName = request.displayName();
        if (displayName == null || displayName.isBlank()) {
            throw badRequest("displayName is required");
        }
        displayName = displayName.trim();
        if (displayName.length() > MAX_DISPLAY_NAME) {
            throw badRequest("displayName must be at most " + MAX_DISPLAY_NAME + " characters");
        }

        Integer protein = request.dailyProteinGoal();
        if (protein != null && (protein < MIN_PROTEIN || protein > MAX_PROTEIN)) {
            throw badRequest("dailyProteinGoal must be between " + MIN_PROTEIN + " and " + MAX_PROTEIN
                    + " or null");
        }
        Integer calories = request.dailyCalorieGoal();
        if (calories != null && (calories < MIN_CALORIES || calories > MAX_CALORIES)) {
            throw badRequest("dailyCalorieGoal must be between " + MIN_CALORIES + " and " + MAX_CALORIES
                    + " or null");
        }

        UserAccount user = requireUser(userId);
        user.setDisplayName(displayName);
        user.setDailyProteinGoal(protein);
        user.setDailyCalorieGoal(calories);
        user.setUpdatedAt(Instant.now());
        return AuthService.toProfile(user);
    }

    private UserAccount requireUser(Long userId) {
        return userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
