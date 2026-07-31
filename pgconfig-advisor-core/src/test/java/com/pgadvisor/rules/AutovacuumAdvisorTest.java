package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.WorkloadType;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AutovacuumAdvisorTest {
    private final AutovacuumAdvisor advisor = new AutovacuumAdvisor();

    @Test
    void enablesAutovacuum() {
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("on", map.get("autovacuum").getValue());
    }

    @Test
    void reducesNaptimeForWriteHeavyWorkload() {
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("15s", map.get("autovacuum_naptime").getValue());
    }

    @Test
    void usesLongerNaptimeForReadHeavyWorkload() {
        ServerProfile profile = TestSupport.profile();
        profile.setWorkloadType(WorkloadType.READ_HEAVY);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("30s", map.get("autovacuum_naptime").getValue());
    }

    @Test
    void usesRelaxedScaleFactorsForAnalyticsWorkload() {
        ServerProfile profile = TestSupport.profile();
        profile.setWorkloadType(WorkloadType.OLAP);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("0.10", map.get("autovacuum_vacuum_scale_factor").getValue());
        assertEquals("30s", map.get("autovacuum_naptime").getValue());
    }

    @Test
    void addsTableSuggestionsForWriteHeavyWorkload() {
        RecommendationReport report = new RecommendationReport(TestSupport.profile());
        advisor.addTableSuggestions(TestSupport.profile(), report);
        assertFalse(report.getNotes().isEmpty());
        assertTrue(report.getNotes().stream().anyMatch(n -> n.contains("ALTER TABLE")));
    }

    @Test
    void doesNotAddTableSuggestionsForReadHeavyWorkload() {
        ServerProfile profile = TestSupport.profile();
        profile.setWorkloadType(WorkloadType.READ_HEAVY);
        RecommendationReport report = new RecommendationReport(profile);
        advisor.addTableSuggestions(profile, report);
        assertTrue(report.getNotes().isEmpty());
    }
}
