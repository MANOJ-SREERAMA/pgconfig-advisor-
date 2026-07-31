package com.pgadvisor.output;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.Severity;
import org.junit.jupiter.api.Test;

class AlterSystemRendererTest {
    private final AlterSystemRenderer renderer = new AlterSystemRenderer();

    @Test
    void rendersAlterSystemStatements() {
        assertTrue(renderer.render(TestSupport.sampleReport()).contains("ALTER SYSTEM SET"));
    }

    @Test
    void appendsReloadCommandWhenReloadOnlyParamsPresent() {
        // work_mem is reload-only; verify pg_reload_conf is emitted
        var report = TestSupport.sampleReport();
        report.addRecommendation(Recommendation.of("work_mem", "64MB", "reason", Severity.WARNING, RiskLevel.MEDIUM, "MemoryAdvisor"));
        assertTrue(renderer.render(report).contains("SELECT pg_reload_conf();"));
    }

    @Test
    void separatesRestartRequiredParameters() {
        RecommendationReport report = TestSupport.sampleReport();
        report.addRecommendation(Recommendation.of("shared_buffers", "4096MB", "reason", Severity.INFO, RiskLevel.LOW, "MemoryAdvisor"));
        report.addRecommendation(Recommendation.of("work_mem", "64MB", "reason", Severity.WARNING, RiskLevel.MEDIUM, "MemoryAdvisor"));
        String output = renderer.render(report);
        assertTrue(output.contains("Restart-required"));
        assertTrue(output.contains("Reload-only") || output.contains("pg_reload_conf"));
    }

    @Test
    void reloadOnlySectionAppearsBeforeRestartSection() {
        RecommendationReport report = new RecommendationReport(TestSupport.profile());
        report.addRecommendation(Recommendation.of("shared_buffers", "4096MB", "r", Severity.INFO, RiskLevel.LOW, "a"));
        report.addRecommendation(Recommendation.of("work_mem", "64MB", "r", Severity.INFO, RiskLevel.LOW, "a"));
        String output = renderer.render(report);
        int reloadPos = output.indexOf("Reload-only");
        int restartPos = output.indexOf("Restart-required");
        assertTrue(reloadPos >= 0 && restartPos >= 0);
        assertTrue(reloadPos < restartPos);
    }

    @Test
    void restartRequiredSectionNotPresentWhenAllReloadOnly() {
        RecommendationReport report = new RecommendationReport(TestSupport.profile());
        report.addRecommendation(Recommendation.of("work_mem", "64MB", "r", Severity.INFO, RiskLevel.LOW, "a"));
        String output = renderer.render(report);
        assertFalse(output.contains("Restart-required"));
    }
}
