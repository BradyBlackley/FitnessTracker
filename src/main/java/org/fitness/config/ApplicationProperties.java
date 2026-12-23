package org.fitness.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Properties;

public final class ApplicationProperties {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input =
                     ApplicationProperties.class
                             .getClassLoader()
                             .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "application.properties was not found."
                );
            }

            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Failed to load application.properties",
                    e
            );
        }
    }

    private ApplicationProperties() {
    }

    public static Path getBackupDirectory() {

        String directory = PROPERTIES.getProperty(
                "fitness.backup.directory"
        );

        if (directory == null || directory.isBlank()) {
            throw new IllegalStateException(
                    "fitness.backup.directory is not configured."
            );
        }

        return Path.of(directory.trim());
    }
}
