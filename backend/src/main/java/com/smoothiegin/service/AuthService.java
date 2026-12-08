package com.smoothiegin.service;

import com.smoothiegin.dto.AuthResponseDto;
import com.smoothiegin.dto.LoginRequest;
import com.smoothiegin.dto.SignupRequest;
import com.smoothiegin.dto.UserProfileDto;
import com.smoothiegin.model.UserAccount;
import com.smoothiegin.repository.UserAccountRepository;
import com.smoothiegin.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 72;
    private static final int MAX_DISPLAY_NAME = 80;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponseDto signup(SignupRequest request) {
        String email = normalizeEmail(requireText(request == null ? null : request.email(), "email"));
        String password = requireText(request.password(), "password");
        String displayName = requireText(request.displayName(), "displayName");

        if (!EMAIL_PATTERN.matcher(email).matches() || email.length() > 320) {
            throw badRequest("email must be a valid address at most 320 characters");
        }
        if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            throw badRequest("password must be between " + MIN_PASSWORD_LENGTH + " and "
                    + MAX_PASSWORD_LENGTH + " characters");
        }
        if (displayName.length() > MAX_DISPLAY_NAME) {
            throw badRequest("displayName must be at most " + MAX_DISPLAY_NAME + " characters");
        }
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw badRequest("email is already registered");
        }

        Instant now = Instant.now();
        UserAccount user = new UserAccount();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setDisplayName(displayName.trim());
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userAccountRepository.save(user);

        return toAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequest request) {
        String email = normalizeEmail(requireText(request == null ? null : request.email(), "email"));
        String password = requireText(request.password(), "password");

        UserAccount user = userAccountRepository.findByEmailIgnoreCase(email)
                .filter(u -> passwordEncoder.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        return toAuthResponse(user);
    }

    public static UserProfileDto toProfile(UserAccount user) {
        return new UserProfileDto(user.getEmail(), user.getDisplayName(),
                user.getDailyProteinGoal(), user.getDailyCalorieGoal());
    }

    private AuthResponseDto toAuthResponse(UserAccount user) {
        String token = jwtService.createToken(user.getId(), user.getEmail());
        return new AuthResponseDto(token, toProfile(user));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw badRequest(field + " is required");
        }
        return value;
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
