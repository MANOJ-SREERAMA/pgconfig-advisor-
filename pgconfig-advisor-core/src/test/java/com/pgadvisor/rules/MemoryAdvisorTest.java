package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.ServerProfile;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MemoryAdvisorTest {
    private final MemoryAdvisor advisor = new MemoryAdvisor();

    @Test
    void recommendsSharedBuffersAsQuarterOfDedicatedMemory() {
        Map<String, Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("4096MB", map.get("shared_buffers").getValue());
    }

    @Test
    void recommendsEffectiveCacheSizeAsThreeQuartersOfMemory() {
        Map<String, Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("12288MB", map.get("effective_cache_size").getValue());
    }

    @Test
    void lowersSharedBuffersForSharedHost() {
        ServerProfile profile = TestSupport.profile();
        profile.setDedicatedDbHost(false);
        Map<String, Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("2458MB", map.get("shared_buffers").getValue());
    }

    @Test
    void alwaysReturnsFourMemoryRecommendations() {
        assertEquals(4, advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())).size());
    }
}
