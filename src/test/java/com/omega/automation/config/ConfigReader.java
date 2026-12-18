package com.omega.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Resolves configuration in this order: -Dkey=value, environment variable
 * (key upper-cased, '.' replaced by '_'), config.properties.
 */
public final class ConfigReader {

    private static final Properties FILE = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                FILE.load(in);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        // Optional, git-ignored overrides (e.g. local credentials) in the project root.
        java.nio.file.Path local = java.nio.file.Paths.get("config.local.properties");
        if (java.nio.file.Files.isRegularFile(local)) {
            try (InputStream in = java.nio.file.Files.newInputStream(local)) {
                FILE.load(in);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        String v = System.getProperty(key);
        if (v == null || v.isBlank()) {
            v = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if (v == null || v.isBlank()) {
            v = FILE.getProperty(key);
        }
        return v == null ? "" : v.trim();
    }

    public static int getInt(String key, int def) {
        try {
            return Integer.parseInt(get(key));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static boolean getBool(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String baseUrl() {
        String u = get("base.url");
        return u.endsWith("/") ? u.substring(0, u.length() - 1) : u;
    }

    public static boolean hasCredentials() {
        return !get("omega.account").isEmpty() && !get("omega.password").isEmpty();
    }
}
