package com.smoothiegin.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smoothiegin.importer.RecipeImporter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "smoothiegin.dataset.mode=off")
@AutoConfigureMockMvc
abstract class AuthApiTestBase {

    static final String GREEN = "green-start-juice";
    static final String PEANUT = "peanut-power-smoothie";

    @Autowired
    MockMvc mvc;

    @Autowired
    RecipeImporter importer;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void resetData() throws IOException {
        jdbc.update("DELETE FROM user_favorites");
        jdbc.update("DELETE FROM users");
        jdbc.update("DELETE FROM recipes");
        importer.importJson(sample(), "sample-recipes.json");
    }

    static String sample() throws IOException {
        try (var in = Objects.requireNonNull(AuthApiTestBase.class.getResourceAsStream("/datasets/sample-recipes.json"))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void signupReturnsTokenAndProfile() throws Exception {
        mvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"lifter@example.com","password":"password1","displayName":"Lifter"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.user.email").value("lifter@example.com"))
                .andExpect(jsonPath("$.user.displayName").value("Lifter"))
                .andExpect(jsonPath("$.user.dailyProteinGoal").value(nullValue()));
    }

    @Test
    void signupRejectsShortPasswordAndDuplicateEmail() throws Exception {
        mvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"a@b.co","password":"short","displayName":"A"}
                                """))
                .andExpect(status().isBadRequest());

        signup("dup@example.com", "password1", "One");
        mvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"Dup@example.com","password":"password1","displayName":"Two"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginSucceedsAndFailsWithGenericUnauthorized() throws Exception {
        signup("login@example.com", "password1", "Login");

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"login@example.com","password":"password1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.user.displayName").value("Login"));

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"login@example.com","password":"wrong-password"}
                                """))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"missing@example.com","password":"password1"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meRequiresAuthAndUpdatesGoals() throws Exception {
        String token = signup("me@example.com", "password1", "Me");

        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());

        mvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("me@example.com"))
                .andExpect(jsonPath("$.displayName").value("Me"));

        mvc.perform(put("/api/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Strong Me","dailyProteinGoal":160,"dailyCalorieGoal":2800}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Strong Me"))
                .andExpect(jsonPath("$.dailyProteinGoal").value(160))
                .andExpect(jsonPath("$.dailyCalorieGoal").value(2800));

        mvc.perform(put("/api/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"","dailyProteinGoal":160,"dailyCalorieGoal":2800}
                                """))
                .andExpect(status().isBadRequest());

        mvc.perform(put("/api/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Ok","dailyProteinGoal":0,"dailyCalorieGoal":2800}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void favoritesRequireAuthAndPersist() throws Exception {
        String token = signup("fav@example.com", "password1", "Fav");

        mvc.perform(get("/api/me/favorites")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/me/favorites/" + PEANUT)).andExpect(status().isUnauthorized());

        mvc.perform(post("/api/me/favorites/" + PEANUT).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/me/favorites/" + GREEN).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        // Idempotent add
        mvc.perform(post("/api/me/favorites/" + GREEN).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/me/favorites").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].slug", contains(GREEN, PEANUT)))
                .andExpect(jsonPath("$[1].proteinG").value(35.0));

        mvc.perform(delete("/api/me/favorites/" + PEANUT).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/me/favorites").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].slug", contains(GREEN)));

        mvc.perform(delete("/api/me/favorites/" + PEANUT).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/me/favorites/missing-recipe").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void publicRecipeEndpointsStayOpen() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk());
        mvc.perform(get("/api/recipes")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(6));
        mvc.perform(get("/api/tags")).andExpect(status().isOk());
        mvc.perform(get("/api/ingredients")).andExpect(status().isOk());
    }

    private String signup(String email, String password, String displayName) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s","displayName":"%s"}
                                """.formatted(email, password, displayName)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("token").asText();
    }
}
