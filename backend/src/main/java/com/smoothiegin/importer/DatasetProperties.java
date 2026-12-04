package com.smoothiegin.importer;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param location        Spring resource with the dataset; the build copies data/recipes.json to
 *                        classpath:seed/recipes.json. Use file:... to import another file.
 * @param mode            when to import on startup
 * @param exitAfterImport stop the application once the startup import is done (one-off imports)
 */
@ConfigurationProperties("smoothiegin.dataset")
public record DatasetProperties(
        @DefaultValue("classpath:seed/recipes.json") String location,
        @DefaultValue("sync") Mode mode,
        boolean exitAfterImport
) {
    public enum Mode {
        /** Import when the file's checksum differs from the last import (default). */
        SYNC,
        /** Import only when there are no recipes yet. */
        IF_EMPTY,
        /** Import on every start. */
        ALWAYS,
        OFF
    }
}
