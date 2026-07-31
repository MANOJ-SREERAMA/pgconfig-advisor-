package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.pgadvisor.TestSupport;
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
}
