package com.pgadvisor.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class CurrentPgConfig {
    private String postgresVersion = "15";
    private Map<String, String> settings = new LinkedHashMap<>();

    public CurrentPgConfig() {
    }

    public CurrentPgConfig(String postgresVersion, Map<String, String> settings) {
        this.postgresVersion = postgresVersion;
        this.settings = new LinkedHashMap<>(settings);
    }

    public static CurrentPgConfig empty(String version) {
        return new CurrentPgConfig(version, Collections.emptyMap());
    }

    public String getPostgresVersion() { return postgresVersion; }
    public void setPostgresVersion(String postgresVersion) { this.postgresVersion = postgresVersion; }
    public Map<String, String> getSettings() { return Collections.unmodifiableMap(settings); }
    public void setSettings(Map<String, String> settings) { this.settings = new LinkedHashMap<>(settings); }

    public String getSetting(String name) { return settings.get(name); }

    public int getInt(String name, int defaultValue) {
        String value = settings.get(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        String cleaned = value.replaceAll("[^0-9-]", "");
        return cleaned.isEmpty() ? defaultValue : Integer.parseInt(cleaned);
    }

    public double getDouble(String name, double defaultValue) {
        String value = settings.get(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        String cleaned = value.replaceAll("[^0-9.-]", "");
        return cleaned.isEmpty() ? defaultValue : Double.parseDouble(cleaned);
    }

    public boolean getBoolean(String name, boolean defaultValue) {
        String value = settings.get(name);
        return value == null ? defaultValue : "on".equalsIgnoreCase(value) || Boolean.parseBoolean(value);
    }
}
