package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.WorkloadType;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MonitoringAdvisorTest {
    private final MonitoringAdvisor advisor = new MonitoringAdvisor();

    @Test
    void addsPgStatStatementsToPreloadLibraries() {
        CurrentPgConfig current = TestSupport.currentConfig(Map.of("shared_preload_libraries", "auto_explain"));
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), current));
        assertTrue(map.get("shared_preload_libraries").getValue().contains("pg_stat_statements"));
    }

    @Test
    void keepsExistingLibrariesWhenAddingMonitoring() {
        CurrentPgConfig current = TestSupport.currentConfig(Map.of("shared_preload_libraries", "auto_explain"));
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), current));
        assertTrue(map.get("shared_preload_libraries").getValue().contains("auto_explain"));
    }

    @Test
    void usesHigherSlowQueryThresholdForOlap() {
        ServerProfile profile = TestSupport.profile();
        profile.setWorkloadType(WorkloadType.OLAP);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("1000", map.get("log_min_duration_statement").getValue());
    }
}
