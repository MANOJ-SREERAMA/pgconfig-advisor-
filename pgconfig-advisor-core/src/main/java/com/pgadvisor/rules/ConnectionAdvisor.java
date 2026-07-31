package com.pgadvisor.rules;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.WorkloadType;
import java.util.ArrayList;
import java.util.List;

public class ConnectionAdvisor implements Advisor {
    @Override
    public List<Recommendation> advise(ServerProfile profile, CurrentPgConfig currentConfig) {
        int maxConnections = Math.max(20, profile.getExpectedConnections() + Math.max(10, profile.getExpectedConnections() / 10));
        int reserved = Math.max(3, Math.min(10, maxConnections / 20));
        int idleTimeoutMs = profile.getWorkloadType() == WorkloadType.OLTP || profile.getWorkloadType() == WorkloadType.WRITE_HEAVY ? 30000 : 60000;
        List<Recommendation> recommendations = new ArrayList<>();
        recommendations.add(Recommendation.of("max_connections", Integer.toString(maxConnections), "Leave headroom beyond expected application pool usage.", Severity.WARNING, RiskLevel.MEDIUM, name()));
        recommendations.add(Recommendation.of("superuser_reserved_connections", Integer.toString(reserved), "Keep administrative slots available during incidents.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("idle_in_transaction_session_timeout", idleTimeoutMs + "ms", "Terminate idle-in-transaction sessions to prevent lock accumulation.", Severity.INFO, RiskLevel.LOW, name()));
        return recommendations;
    }
}
