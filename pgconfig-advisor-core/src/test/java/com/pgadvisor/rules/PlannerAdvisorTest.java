package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.StorageType;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PlannerAdvisorTest {
    private final PlannerAdvisor advisor = new PlannerAdvisor();

    @Test
    void usesLowRandomPageCostForSsd() {
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("1.1", map.get("random_page_cost").getValue());
    }

    @Test
    void usesHigherRandomPageCostForHdd() {
        ServerProfile profile = TestSupport.profile();
        profile.setStorageType(StorageType.HDD);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("3.0", map.get("random_page_cost").getValue());
    }

    @Test
    void usesModerateConcurrencyForNetworkStorage() {
        ServerProfile profile = TestSupport.profile();
        profile.setStorageType(StorageType.NETWORK_ATTACHED);
        Map<String, com.pgadvisor.model.Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("64", map.get("effective_io_concurrency").getValue());
    }
}
