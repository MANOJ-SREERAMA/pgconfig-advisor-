package com.pgadvisor.rules;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.WorkloadType;
import com.pgadvisor.util.VersionComparator;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class MonitoringAdvisor implements Advisor {

    private static final VersionComparator VERSION_COMPARATOR = new VersionComparator();

    @Override
    public List<Recommendation> advise(ServerProfile profile, CurrentPgConfig currentConfig) {
        List<Recommendation> recommendations = new ArrayList<>();
        recommendations.add(Recommendation.of("log_checkpoints", "on", "Capture checkpoint activity for troubleshooting.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("track_io_timing", "on", "Expose storage latency to pg_stat_statements and EXPLAIN.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("log_min_duration_statement", profile.getWorkloadType() == WorkloadType.OLAP ? "1000" : "500", "Log slow statements with a workload-appropriate threshold.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("pg_stat_statements.max", Integer.toString(Math.max(5000, profile.getExpectedConnections() * 20)), "Keep enough normalized query fingerprints for tuning.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("shared_preload_libraries", mergeLibraries(currentConfig.getSetting("shared_preload_libraries")), "Load pg_stat_statements during startup for statement-level monitoring.", Severity.WARNING, RiskLevel.MEDIUM, name()));
        if (VERSION_COMPARATOR.isAtLeast(profile.getPostgresVersion(), "13")) {
            recommendations.add(Recommendation.of("pg_stat_statements.track_planning", "on", "Track query planning time in pg_stat_statements for plan-regression analysis (PG 13+).", Severity.INFO, RiskLevel.LOW, name()));
        }
        return recommendations;
    }

    private String mergeLibraries(String current) {
        Set<String> libraries = new LinkedHashSet<>();
        if (current != null && !current.isBlank()) {
            for (String part : current.split(",")) {
                if (!part.isBlank()) {
                    libraries.add(part.trim());
                }
            }
        }
        libraries.add("pg_stat_statements");
        return String.join(", ", libraries);
    }
}
