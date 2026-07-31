package com.pgadvisor.cli;

import com.pgadvisor.PgConfigAdvisor;
import com.pgadvisor.model.ConfigProfile;
import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.StorageType;
import com.pgadvisor.model.WorkloadType;
import com.pgadvisor.output.AlterSystemRenderer;
import com.pgadvisor.output.AnsibleRenderer;
import com.pgadvisor.output.ConfFileRenderer;
import com.pgadvisor.output.DockerEnvRenderer;
import com.pgadvisor.output.JsonRenderer;
import com.pgadvisor.output.MarkdownReportRenderer;
import com.pgadvisor.output.ReportRenderer;
import com.pgadvisor.util.ConfigurationPresets;
import com.pgadvisor.util.YamlProfileLoader;
import java.nio.file.Path;
import java.util.Map;

final class CliSupport {
    private CliSupport() {
    }

    static ConfigProfile loadProfile(Path path) throws Exception {
        return new YamlProfileLoader().load(path);
    }

    static ServerProfile buildProfile(String preset, Path profilePath, Integer memoryMb, Integer cpu, StorageType storage,
            WorkloadType workload, Integer connections, String version, Boolean dedicated,
            Integer databaseSizeGb, DurabilityPreference durabilityPreference) throws Exception {
        ConfigProfile loaded;
        if (profilePath != null) {
            loaded = loadProfile(profilePath);
        } else if (preset != null) {
            loaded = ConfigurationPresets.get(preset);
            if (loaded == null) {
                throw new IllegalArgumentException("Unknown preset: " + preset);
            }
        } else {
            loaded = new ConfigProfile();
        }

        ServerProfile profile = loaded.getServerProfile();
        if (memoryMb != null) profile.setTotalMemoryMb(memoryMb);
        if (cpu != null) profile.setCpuCores(cpu);
        if (storage != null) profile.setStorageType(storage);
        if (workload != null) profile.setWorkloadType(workload);
        if (connections != null) profile.setExpectedConnections(connections);
        if (version != null) profile.setPostgresVersion(version);
        if (dedicated != null) profile.setDedicatedDbHost(dedicated);
        if (databaseSizeGb != null) profile.setDatabaseSizeGb(databaseSizeGb);
        if (durabilityPreference != null) profile.setDurabilityPreference(durabilityPreference);
        return profile;
    }

    static RecommendationReport generateReport(ServerProfile profile, Map<String, String> currentSettings) {
        return new PgConfigAdvisor().generateReport(profile, new CurrentPgConfig(profile.getPostgresVersion(), currentSettings));
    }

    static ReportRenderer renderer(String format) {
        switch (format.toLowerCase()) {
            case "conf":
                return new ConfFileRenderer();
            case "json":
                return new JsonRenderer();
            case "alter-system":
                return new AlterSystemRenderer();
            case "ansible":
                return new AnsibleRenderer();
            case "docker":
                return new DockerEnvRenderer();
            default:
                return new MarkdownReportRenderer();
        }
    }
}
