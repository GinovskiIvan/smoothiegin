package com.smoothiegin.controller;

import com.smoothiegin.dto.RecipeSummaryDto;
import com.smoothiegin.dto.UpdateProfileRequest;
import com.smoothiegin.dto.UserProfileDto;
import com.smoothiegin.security.CurrentUser;
import com.smoothiegin.service.FavoriteService;
import com.smoothiegin.service.UserProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private final UserProfileService userProfileService;
    private final FavoriteService favoriteService;

    public MeController(UserProfileService userProfileService, FavoriteService favoriteService) {
        this.userProfileService = userProfileService;
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public UserProfileDto me() {
        return userProfileService.getProfile(CurrentUser.requireId());
    }

    @PutMapping
    public UserProfileDto update(@RequestBody UpdateProfileRequest request) {
        return userProfileService.updateProfile(CurrentUser.requireId(), request);
    }

    @GetMapping("/favorites")
    public List<RecipeSummaryDto> favorites() {
        return favoriteService.list(CurrentUser.requireId());
    }

    @PostMapping("/favorites/{slug}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addFavorite(@PathVariable String slug) {
        favoriteService.add(CurrentUser.requireId(), requireSlug(slug));
    }

    @DeleteMapping("/favorites/{slug}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@PathVariable String slug) {
        favoriteService.remove(CurrentUser.requireId(), requireSlug(slug));
    }

    private static String requireSlug(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "slug is required");
        }
        return slug.trim();
    }
}
