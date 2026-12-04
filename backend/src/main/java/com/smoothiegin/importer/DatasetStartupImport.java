package com.smoothiegin.importer;

import com.smoothiegin.repository.RecipeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/** Seeds and syncs the recipe catalogue from the dataset file when the application starts. */
@Component
public class DatasetStartupImport implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatasetStartupImport.class);
    private static final int MAX_LOGGED_WARNINGS = 25;

    private final DatasetProperties properties;
    private final ResourceLoader resourceLoader;
    private final RecipeImporter importer;
    private final RecipeRepository recipes;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;
    private final ConfigurableApplicationContext context;

    public DatasetStartupImport(DatasetProperties properties, ResourceLoader resourceLoader, RecipeImporter importer,
                                RecipeRepository recipes, JdbcTemplate jdbc, TransactionTemplate transaction,
                                ConfigurableApplicationContext context) {
        this.properties = properties;
        this.resourceLoader = resourceLoader;
        this.importer = importer;
        this.recipes = recipes;
        this.jdbc = jdbc;
        this.transaction = transaction;
        this.context = context;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (properties.mode() != DatasetProperties.Mode.OFF) {
            importDataset();
        }
        if (properties.exitAfterImport()) {
            log.info("smoothiegin.dataset.exit-after-import is set; shutting down");
            System.exit(SpringApplication.exit(context, () -> 0));
        }
    }

    void importDataset() throws IOException {
        Resource resource = resourceLoader.getResource(properties.location());
        if (!resource.exists()) {
            log.warn("Recipe dataset {} not found; skipping import ({} recipes in the database)",
                    properties.location(), recipes.count());
            return;
        }
        String json;
        try (InputStream in = resource.getInputStream()) {
            json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        String checksum = sha256(json);

        String skipReason = switch (properties.mode()) {
            case IF_EMPTY -> recipes.count() > 0 ? "the database already has recipes" : null;
            case SYNC -> checksum.equals(lastChecksum()) ? "it is unchanged since the last import" : null;
            default -> null;
        };
        if (skipReason != null) {
            log.info("Skipping recipe dataset {}: {}", properties.location(), skipReason);
            return;
        }

        ImportSummary summary = transaction.execute(status -> {
            ImportSummary s = importer.importJson(json, properties.location());
            jdbc.update("INSERT INTO dataset_imports (source, checksum, recipe_count) VALUES (?, ?, ?)",
                    truncate(properties.location(), 500), checksum, s.recipesImported());
            return s;
        });
        log.info("Imported recipe dataset {}: {} created, {} updated, {} new ingredients, {} new tags, {} new sources",
                properties.location(), summary.recipesCreated(), summary.recipesUpdated(),
                summary.ingredientsCreated(), summary.tagsCreated(), summary.sourcesCreated());
        logWarnings(summary.warnings());
    }

    private String lastChecksum() {
        List<String> rows = jdbc.queryForList(
                "SELECT checksum FROM dataset_imports ORDER BY imported_at DESC, id DESC", String.class);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private static void logWarnings(List<String> warnings) {
        warnings.stream().limit(MAX_LOGGED_WARNINGS).forEach(w -> log.warn("Dataset warning: {}", w));
        if (warnings.size() > MAX_LOGGED_WARNINGS) {
            log.warn("... and {} more dataset warnings", warnings.size() - MAX_LOGGED_WARNINGS);
        }
    }

    static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }
}
