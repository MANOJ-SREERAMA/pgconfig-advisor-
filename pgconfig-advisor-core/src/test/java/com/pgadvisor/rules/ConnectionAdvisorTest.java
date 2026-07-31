package com.pgadvisor.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.ServerProfile;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ConnectionAdvisorTest {
    private final ConnectionAdvisor advisor = new ConnectionAdvisor();

    @Test
    void addsHeadroomToMaxConnections() {
        Map<String, Recommendation> map = TestSupport.recommendationMap(advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())));
        assertEquals("220", map.get("max_connections").getValue());
    }

    @Test
    void reservesAtLeastThreeConnectionsForAdmins() {
        ServerProfile profile = TestSupport.profile();
        profile.setExpectedConnections(20);
        Map<String, Recommendation> map = TestSupport.recommendationMap(advisor.advise(profile, TestSupport.currentConfig(Map.of())));
        assertEquals("3", map.get("superuser_reserved_connections").getValue());
    }

    @Test
    void returnsTwoConnectionRecommendations() {
        assertEquals(2, advisor.advise(TestSupport.profile(), TestSupport.currentConfig(Map.of())).size());
    }
}
