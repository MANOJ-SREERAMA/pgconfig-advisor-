package com.pgadvisor;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.StorageType;
import com.pgadvisor.model.WorkloadType;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TestSupport {
    private TestSupport() {
    }

    public static ServerProfile profile() {
        ServerProfile profile = new ServerProfile();
        profile.setTotalMemoryMb(16384);
        profile.setCpuCores(8);
        profile.setStorageType(StorageType.SSD);
        profile.setWorkloadType(WorkloadType.OLTP);
        profile.setExpectedConnections(200);
        profile.setDatabaseSizeGb(500);
        profile.setDurabilityPreference(DurabilityPreference.BALANCED);
        return profile;
    }

    public static CurrentPgConfig currentConfig(Map<String, String> settings) {
        return new CurrentPgConfig("15", settings);
    }

    public static Map<String, Recommendation> recommendationMap(List<Recommendation> recommendations) {
        Map<String, Recommendation> map = new LinkedHashMap<>();
        for (Recommendation recommendation : recommendations) {
            map.put(recommendation.getParameter(), recommendation);
        }
        return map;
    }

    public static RecommendationReport sampleReport() {
        RecommendationReport report = new RecommendationReport(profile());
        report.addRecommendation(Recommendation.of("shared_buffers", "4096MB", "Reason", com.pgadvisor.model.Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "MemoryAdvisor"));
        report.addRecommendation(Recommendation.of("max_connections", "220", "Reason", com.pgadvisor.model.Severity.WARNING, com.pgadvisor.model.RiskLevel.MEDIUM, "ConnectionAdvisor"));
        return report;
    }
}
