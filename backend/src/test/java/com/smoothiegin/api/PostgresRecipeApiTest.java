package com.smoothiegin.api;

import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Runs the API suite on real PostgreSQL: a Testcontainers postgres:16-alpine when Docker is
 * available, or the database in SMOOTHIEGIN_TEST_POSTGRES_URL (with SMOOTHIEGIN_TEST_POSTGRES_USER
 * and SMOOTHIEGIN_TEST_POSTGRES_PASSWORD). That database is migrated and its recipes are deleted,
 * so never point it at data you want to keep. Skipped when neither is available.
 */
@EnabledIf("postgresAvailable")
class PostgresRecipeApiTest extends RecipeApiTestBase {

    private static final String URL_ENV = "SMOOTHIEGIN_TEST_POSTGRES_URL";
    private static PostgreSQLContainer<?> container;

    static boolean postgresAvailable() {
        return System.getenv(URL_ENV) != null || DockerClientFactory.instance().isDockerAvailable();
    }

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        String url = System.getenv(URL_ENV);
        if (url != null) {
            registry.add("spring.datasource.url", () -> url);
            registry.add("spring.datasource.username", () -> System.getenv().getOrDefault("SMOOTHIEGIN_TEST_POSTGRES_USER", "smoothiegin"));
            registry.add("spring.datasource.password", () -> System.getenv().getOrDefault("SMOOTHIEGIN_TEST_POSTGRES_PASSWORD", "smoothiegin"));
            return;
        }
        if (container == null) {
            container = new PostgreSQLContainer<>("postgres:16-alpine");
            container.start();
        }
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }
}
