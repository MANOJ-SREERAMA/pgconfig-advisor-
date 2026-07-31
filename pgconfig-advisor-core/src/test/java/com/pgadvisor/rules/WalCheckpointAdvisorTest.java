package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.StorageType;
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

    @Test
    void synchronousCommitOffIncludesRiskWarningInReason() {
        ServerProfile profile = TestSupport.profile();
        profile.setDurabilityPreference(DurabilityPreference.MAX_PERFORMANCE);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        String reason = map.get("synchronous_commit").getReason();
        assertNotEquals("", reason);
        assertEquals(true, reason.toLowerCase().contains("durability") || reason.toLowerCase().contains("data loss") || reason.toLowerCase().contains("latency"));
    }

    @Test
    void setsCheckpointCompletionTargetToPointNine() {
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("0.9", map.get("checkpoint_completion_target").getValue());
    }

    @Test
    void usesLz4WalCompressionOnPg15Plus() {
        ServerProfile profile = TestSupport.profile();
        profile.setPostgresVersion("15");
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, new CurrentPgConfig("15", Map.of())));
        assertEquals("lz4", map.get("wal_compression").getValue());
    }

    @Test
    void usesOnWalCompressionOnPrePg15() {
        ServerProfile profile = TestSupport.profile();
        profile.setPostgresVersion("14");
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, new CurrentPgConfig("14", Map.of())));
        assertEquals("on", map.get("wal_compression").getValue());
    }

    @Test
    void disablesWalCompressionForHdd() {
        ServerProfile profile = TestSupport.profile();
        profile.setStorageType(StorageType.HDD);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("off", map.get("wal_compression").getValue());
    }
}
