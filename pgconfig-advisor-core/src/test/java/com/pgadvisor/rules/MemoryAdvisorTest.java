package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.ServerProfile;
import java.util.List;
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
    void alwaysReturnsFourMemoryRecommendationsForSmallRam() {
        ServerProfile profile = TestSupport.profile();
        profile.setTotalMemoryMb(4096);
        assertEquals(4, advisor.advise(profile, TestSupport.currentConfig(Map.of())).size());
    }

    @Test
    void doesNotRecommendHugePagesForSmallRam() {
        ServerProfile profile = TestSupport.profile();
        profile.setTotalMemoryMb(16384); // 16 GB
        List<Recommendation> recs = advisor.advise(profile, TestSupport.currentConfig(Map.of()));
        assertFalse(recs.stream().anyMatch(r -> r.getParameter().equals("huge_pages")));
    }

    @Test
    void recommendsHugePagesForLargeRam() {
        ServerProfile profile = TestSupport.profile();
        profile.setTotalMemoryMb(131072); // 128 GB
        Map<String, Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertTrue(map.containsKey("huge_pages"));
        assertEquals("try", map.get("huge_pages").getValue());
    }

    @Test
    void workMemScalesWithConnectionCount() {
        ServerProfile highConn = TestSupport.profile();
        highConn.setExpectedConnections(500);
        ServerProfile lowConn = TestSupport.profile();
        lowConn.setExpectedConnections(10);
        int highConnWorkMem = Integer.parseInt(advisor.advise(highConn, TestSupport.currentConfig(Map.of()))
                .stream().filter(r -> r.getParameter().equals("work_mem")).findFirst().get().getValue().replace("MB", ""));
        int lowConnWorkMem = Integer.parseInt(advisor.advise(lowConn, TestSupport.currentConfig(Map.of()))
                .stream().filter(r -> r.getParameter().equals("work_mem")).findFirst().get().getValue().replace("MB", ""));
        assertTrue(lowConnWorkMem >= highConnWorkMem, "work_mem should be higher with fewer connections");
    }
}

