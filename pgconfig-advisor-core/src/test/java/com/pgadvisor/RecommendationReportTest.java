package com.pgadvisor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import org.junit.jupiter.api.Test;

class RecommendationReportTest {
    @Test
    void convertsRecommendationsToCurrentConfig() {
        RecommendationReport report = TestSupport.sampleReport();
        CurrentPgConfig config = report.toCurrentConfig();
        assertEquals("4096MB", config.getSetting("shared_buffers"));
    }

    @Test
    void sortsRecommendationsAlphabetically() {
        RecommendationReport report = new RecommendationReport(TestSupport.profile());
        report.addRecommendation(Recommendation.of("z_param", "1", "", com.pgadvisor.model.Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a"));
        report.addRecommendation(Recommendation.of("a_param", "1", "", com.pgadvisor.model.Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a"));
        report.sort();
        assertEquals("a_param", report.getRecommendations().get(0).getParameter());
    }

    @Test
    void recommendationMapIndexesByParameter() {
        assertTrue(TestSupport.sampleReport().recommendationMap().containsKey("max_connections"));
    }
}
