package com.ui.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Reads config.properties once and gives every class the same values.
 * PATTERN: Singleton (classic, eager) - one shared, read-only instance.
 * A -D system property always wins over the file, so CI can change settings without editing it.
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final ConfigReader INSTANCE = new ConfigReader();

    private final Properties properties = new Properties();

    private ConfigReader() {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (stream == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found in src/test/resources");
            }
            properties.load(stream);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + CONFIG_FILE, e);
        }
    }

    public static ConfigReader getInstance() {
        return INSTANCE;
    }

    /** Fails fast if the key is missing or blank. */
    public String getString(String key) {
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing key '" + key + "' in " + CONFIG_FILE);
        }
        return value.trim();
    }

    /** Strict true/false: a typo like "ture" fails fast instead of silently meaning false. */
    public boolean getBoolean(String key) {
        String value = getString(key);
        if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
            return Boolean.parseBoolean(value);
        }
        throw new IllegalStateException(
                "Key '" + key + "' in " + CONFIG_FILE + " must be true or false, but was '" + value + "'");
    }

    public Duration getTimeout(String key) {
        String value = getString(key);
        try {
            return Duration.ofSeconds(Long.parseLong(value));
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "Key '" + key + "' in " + CONFIG_FILE + " must be a whole number of seconds, but was '" + value + "'", e);
        }
    }
}
