package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.ServerProfile;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WalCheckpointAdvisorTest {
    private final WalCheckpointAdvisor advisor = new WalCheckpointAdvisor();

    @Test
    void usesOnForBalancedSynchronousCommit() {
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("on", map.get("synchronous_commit").getValue());
    }

    @Test
    void usesRemoteApplyForMaxSafety() {
        ServerProfile profile = TestSupport.profile();
        profile.setDurabilityPreference(DurabilityPreference.MAX_SAFETY);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("remote_apply", map.get("synchronous_commit").getValue());
    }

    @Test
    void disablesFsyncForMaximumPerformance() {
        ServerProfile profile = TestSupport.profile();
        profile.setDurabilityPreference(DurabilityPreference.MAX_PERFORMANCE);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("off", map.get("fsync").getValue());
    }
}
