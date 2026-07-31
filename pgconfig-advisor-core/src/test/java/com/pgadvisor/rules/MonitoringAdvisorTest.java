package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    @Test
    void addsTrackPlanningForPg13Plus() {
        ServerProfile profile = TestSupport.profile();
        profile.setPostgresVersion("13");
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, new CurrentPgConfig("13", Map.of())));
        assertTrue(map.containsKey("pg_stat_statements.track_planning"));
        assertEquals("on", map.get("pg_stat_statements.track_planning").getValue());
    }

    @Test
    void doesNotAddTrackPlanningForPrePg13() {
        ServerProfile profile = TestSupport.profile();
        profile.setPostgresVersion("12");
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, new CurrentPgConfig("12", Map.of())));
        assertFalse(map.containsKey("pg_stat_statements.track_planning"));
    }
}
