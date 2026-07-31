package com.pgadvisor.util;

import com.pgadvisor.model.ConfigProfile;
import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.StorageType;
import com.pgadvisor.model.WorkloadType;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ConfigurationPresets {
    private static final Map<String, ConfigProfile> PRESETS = new LinkedHashMap<>();

    static {
        PRESETS.put("saas-example", profile("saas-example", "General purpose SaaS workload", server("saas", 16384, 8, StorageType.SSD, WorkloadType.OLTP, 300, 200, true, DurabilityPreference.BALANCED)));
        PRESETS.put("ecommerce-example", profile("ecommerce-example", "Write heavy transactional workload", server("ecommerce", 32768, 16, StorageType.SSD, WorkloadType.WRITE_HEAVY, 500, 500, true, DurabilityPreference.MAX_SAFETY)));
        PRESETS.put("analytics-example", profile("analytics-example", "Large analytical queries", server("analytics", 65536, 24, StorageType.NETWORK_ATTACHED, WorkloadType.OLAP, 120, 1500, true, DurabilityPreference.BALANCED)));
        PRESETS.put("startup-example", profile("startup-example", "Small startup deployment", server("startup", 4096, 4, StorageType.SSD, WorkloadType.MIXED, 100, 50, false, DurabilityPreference.BALANCED)));
        PRESETS.put("minimal-example", profile("minimal-example", "Minimal footprint installation", server("minimal", 2048, 2, StorageType.HDD, WorkloadType.READ_HEAVY, 30, 20, false, DurabilityPreference.MAX_PERFORMANCE)));
    }

    private ConfigurationPresets() {
    }

    public static Map<String, ConfigProfile> presets() {
        return PRESETS;
    }

    public static ConfigProfile get(String name) {
        return PRESETS.get(name);
    }

    private static ConfigProfile profile(String name, String description, ServerProfile serverProfile) {
        return new ConfigProfile(name, description, serverProfile, CurrentPgConfig.empty(serverProfile.getPostgresVersion()));
    }

    private static ServerProfile server(String name, int memoryMb, int cpu, StorageType storageType, WorkloadType workloadType, int connections, int dbSizeGb, boolean dedicated, DurabilityPreference durabilityPreference) {
        ServerProfile profile = new ServerProfile();
        profile.setName(name);
        profile.setTotalMemoryMb(memoryMb);
        profile.setCpuCores(cpu);
        profile.setStorageType(storageType);
        profile.setWorkloadType(workloadType);
        profile.setExpectedConnections(connections);
        profile.setDatabaseSizeGb(dbSizeGb);
        profile.setDedicatedDbHost(dedicated);
        profile.setDurabilityPreference(durabilityPreference);
        return profile;
    }
}
