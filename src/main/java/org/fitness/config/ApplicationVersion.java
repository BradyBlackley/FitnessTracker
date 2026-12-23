package org.fitness.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ApplicationVersion {

    private static final String VERSION = loadVersion();

    private ApplicationVersion() {
    }

    private static String loadVersion() {

        Properties properties = new Properties();

        try (InputStream input = ApplicationVersion.class
                .getClassLoader()
                .getResourceAsStream("version.properties")) {

            if (input == null) {
                return "DEV";
            }

            properties.load(input);

            return properties.getProperty(
                    "app.version",
                    "DEV"
            );

        } catch (IOException e) {
            return "DEV";
        }
    }

    public static String getVersion() {
        return VERSION;
    }
}