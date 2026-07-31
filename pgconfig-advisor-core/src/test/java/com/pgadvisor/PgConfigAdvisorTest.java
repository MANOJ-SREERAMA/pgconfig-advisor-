package com.pgadvisor;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PgConfigAdvisorTest {
    @Test
    void generatesComprehensiveReport() {
        var report = new PgConfigAdvisor().generateReport(TestSupport.profile(), TestSupport.currentConfig(java.util.Map.of()));
        assertFalse(report.getRecommendations().isEmpty());
    }

    @Test
    void includesMemoryRecommendation() {
        var report = new PgConfigAdvisor().generateReport(TestSupport.profile(), TestSupport.currentConfig(java.util.Map.of()));
        assertTrue(report.recommendationMap().containsKey("shared_buffers"));
    }

    @Test
    void includesValidationCollection() {
        var report = new PgConfigAdvisor().generateReport(TestSupport.profile(), TestSupport.currentConfig(java.util.Map.of()));
        assertTrue(report.getValidations() != null);
    }
}
