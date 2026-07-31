package com.pgadvisor.jdbc;

import com.pgadvisor.PgConfigAdvisor;
import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.ValidationResult;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.RiskLevel;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

public class PgDiagnostics {
    private final PgSettingsReader settingsReader = new PgSettingsReader();
    private final PgStatsCollector statsCollector = new PgStatsCollector();
    private final PgConfigAdvisor advisor = new PgConfigAdvisor();

    public RecommendationReport analyze(Connection connection, ServerProfile profile) throws SQLException {
        CurrentPgConfig current = settingsReader.read(connection);
        Map<String, Object> stats = statsCollector.collect(connection);
        RecommendationReport report = advisor.generateReport(profile, current);
        addHealthInsights(report, stats);
        return report;
    }

    void addHealthInsights(RecommendationReport report, Map<String, Object> stats) {
        long hits = number(stats.get("blks_hit"));
        long reads = number(stats.get("blks_read"));
        if (hits + reads > 0) {
            double hitRatio = hits * 1.0d / (hits + reads);
            if (hitRatio < 0.95d) {
                report.addValidation(ValidationResult.of("effective_cache_size", "Observed cache hit ratio is below 95%; review memory and indexes", Severity.WARNING, RiskLevel.MEDIUM));
            }
        }
        long requested = number(stats.get("checkpoints_req"));
        long timed = number(stats.get("checkpoints_timed"));
        if (requested > timed) {
            report.addValidation(ValidationResult.of("max_wal_size", "Requested checkpoints exceed timed checkpoints; WAL may be undersized", Severity.WARNING, RiskLevel.MEDIUM));
        }
        report.sort();
    }

    private long number(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }
}
