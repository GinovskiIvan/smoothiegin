package com.smoothiegin.api;

import com.smoothiegin.importer.DatasetStartupImport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Startup seeding from the bundled data/recipes.json, with the default sync mode, on its own H2 database. */
@SpringBootTest(properties = "spring.datasource.url="
        + "jdbc:h2:mem:seedtest;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1")
@ActiveProfiles("h2")
@AutoConfigureMockMvc
class DatasetSeedTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    DatasetStartupImport startupImport;

    @BeforeEach
    void requireDataset() {
        assumeTrue(new ClassPathResource("seed/recipes.json").exists(), "data/recipes.json is not in this checkout");
    }

    @Test
    void seedsTheWholeDatasetIncludingTheOriginalTwelve() throws Exception {
        mvc.perform(get("/api/recipes")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems", greaterThanOrEqualTo(100)));
        for (String slug : new String[]{"green-machine-juice", "beet-reset", "berry-blast-smoothie",
                "strawberry-chia-breakfast-smoothie"}) {
            mvc.perform(get("/api/recipes/" + slug)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.nutrition.isEstimate").value(true))
                    .andExpect(jsonPath("$.sources[0].url").exists());
        }
    }

    @Test
    void secondStartupImportIsSkippedWhenTheFileIsUnchanged() throws Exception {
        Integer importsBefore = jdbc.queryForObject("SELECT COUNT(*) FROM dataset_imports", Integer.class);
        startupImport.run(null);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dataset_imports", Integer.class)).isEqualTo(importsBefore);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "dietary=vegan", "dietary=dairy-free", "dietary=gluten-free", "dietary=nut-free", "dietary=low-sugar",
            "dietary=no-added-sugar", "dietary=high-protein",
            "goal=energy", "goal=immunity", "goal=digestion", "goal=skin", "goal=heart-health", "goal=hydration",
            "goal=anti-inflammatory", "goal=pre-workout", "goal=post-workout", "goal=weight-management",
            "goal=muscle-gain", "goal=recovery", "goal=meal-replacement", "goal=cutting",
            "tag=green", "tag=fruit", "tag=antioxidant", "tag=protein", "tag=breakfast", "tag=seasonal",
            "type=juice", "type=smoothie", "include=banana", "exclude=banana", "maxPrepMinutes=5",
            "minCalories=100&maxCalories=200"})
    void everyFilterOptionFindsRecipesInTheRealDataset(String query) throws Exception {
        mvc.perform(get("/api/recipes?" + query)).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems", greaterThan(0)));
    }

    @Test
    void everyTagInTheDatasetIsAKnownTag() throws Exception {
        mvc.perform(get("/api/tags")).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tags", Integer.class))
                .as("V2 + V4 reference tags only; the importer created none")
                .isEqualTo(27);
    }
}
