package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.ServerProfile;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ParallelQueryAdvisorTest {
    private final ParallelQueryAdvisor advisor = new ParallelQueryAdvisor();

    @Test
    void doublesCpuCountForWorkerProcesses() {
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("16", map.get("max_worker_processes").getValue());
    }

    @Test
    void usesCpuCountForClusterParallelWorkers() {
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("8", map.get("max_parallel_workers").getValue());
    }

    @Test
    void capsPerGatherWorkersAtFour() {
        ServerProfile profile = TestSupport.profile();
        profile.setCpuCores(48);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("4", map.get("max_parallel_workers_per_gather").getValue());
    }
}
