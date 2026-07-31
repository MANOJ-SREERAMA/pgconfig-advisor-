package com.pgadvisor.model;

public class ServerProfile {
    private String name = "custom";
    private int totalMemoryMb = 4096;
    private int cpuCores = 4;
    private StorageType storageType = StorageType.SSD;
    private WorkloadType workloadType = WorkloadType.MIXED;
    private int expectedConnections = 100;
    private String postgresVersion = "15";
    private boolean dedicatedDbHost = true;
    private int databaseSizeGb = 100;
    private boolean highAvailability;
    private DurabilityPreference durabilityPreference = DurabilityPreference.BALANCED;

    public ServerProfile() {
    }

    public static ServerProfile defaultProfile() {
        return new ServerProfile();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getTotalMemoryMb() { return totalMemoryMb; }
    public void setTotalMemoryMb(int totalMemoryMb) { this.totalMemoryMb = totalMemoryMb; }
    public int getCpuCores() { return cpuCores; }
    public void setCpuCores(int cpuCores) { this.cpuCores = cpuCores; }
    public StorageType getStorageType() { return storageType; }
    public void setStorageType(StorageType storageType) { this.storageType = storageType; }
    public WorkloadType getWorkloadType() { return workloadType; }
    public void setWorkloadType(WorkloadType workloadType) { this.workloadType = workloadType; }
    public int getExpectedConnections() { return expectedConnections; }
    public void setExpectedConnections(int expectedConnections) { this.expectedConnections = expectedConnections; }
    public String getPostgresVersion() { return postgresVersion; }
    public void setPostgresVersion(String postgresVersion) { this.postgresVersion = postgresVersion; }
    public boolean isDedicatedDbHost() { return dedicatedDbHost; }
    public void setDedicatedDbHost(boolean dedicatedDbHost) { this.dedicatedDbHost = dedicatedDbHost; }
    public int getDatabaseSizeGb() { return databaseSizeGb; }
    public void setDatabaseSizeGb(int databaseSizeGb) { this.databaseSizeGb = databaseSizeGb; }
    public boolean isHighAvailability() { return highAvailability; }
    public void setHighAvailability(boolean highAvailability) { this.highAvailability = highAvailability; }
    public DurabilityPreference getDurabilityPreference() { return durabilityPreference; }
    public void setDurabilityPreference(DurabilityPreference durabilityPreference) { this.durabilityPreference = durabilityPreference; }
}
