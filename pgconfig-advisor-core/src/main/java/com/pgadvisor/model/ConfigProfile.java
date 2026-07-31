package com.pgadvisor.model;

public class ConfigProfile {
    private String name;
    private String description;
    private ServerProfile serverProfile = ServerProfile.defaultProfile();
    private CurrentPgConfig currentConfig = CurrentPgConfig.empty("15");

    public ConfigProfile() {
    }

    public ConfigProfile(String name, String description, ServerProfile serverProfile, CurrentPgConfig currentConfig) {
        this.name = name;
        this.description = description;
        this.serverProfile = serverProfile;
        this.currentConfig = currentConfig;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ServerProfile getServerProfile() { return serverProfile; }
    public void setServerProfile(ServerProfile serverProfile) { this.serverProfile = serverProfile; }
    public CurrentPgConfig getCurrentConfig() { return currentConfig; }
    public void setCurrentConfig(CurrentPgConfig currentConfig) { this.currentConfig = currentConfig; }
}
