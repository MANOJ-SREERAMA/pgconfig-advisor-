package com.pgadvisor.jdbc;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PgDiagnosticsTest {
    @Test
    void addsCacheHitWarningWhenRatioIsLow() {
        RecommendationReport report = sampleReport();
        new PgDiagnostics().addHealthInsights(report, Map.of("blks_hit", 90L, "blks_read", 10L));
        assertTrue(report.getValidations().stream().anyMatch(v -> v.getParameter().equals("effective_cache_size")));
    }

    @Test
    void addsWalWarningWhenRequestedCheckpointsDominate() {
        RecommendationReport report = sampleReport();
        new PgDiagnostics().addHealthInsights(report, Map.of("checkpoints_req", 20L, "checkpoints_timed", 1L));
        assertTrue(report.getValidations().stream().anyMatch(v -> v.getParameter().equals("max_wal_size")));
    }

    private RecommendationReport sampleReport() {
        RecommendationReport report = new RecommendationReport(new ServerProfile());
        report.addRecommendation(Recommendation.of("shared_buffers", "1024MB", "", Severity.INFO, RiskLevel.LOW, "MemoryAdvisor"));
        return report;
    }
}
