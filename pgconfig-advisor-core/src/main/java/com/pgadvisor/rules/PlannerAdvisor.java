package com.pgadvisor.rules;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.StorageType;
import java.util.List;

public class PlannerAdvisor implements Advisor {
    @Override
    public List<Recommendation> advise(ServerProfile profile, CurrentPgConfig currentConfig) {
        String randomPageCost = profile.getStorageType() == StorageType.HDD ? "3.0" : profile.getStorageType() == StorageType.NETWORK_ATTACHED ? "2.0" : "1.1";
        String ioConcurrency = profile.getStorageType() == StorageType.HDD ? "2" : profile.getStorageType() == StorageType.NETWORK_ATTACHED ? "64" : "200";
        return List.of(
                Recommendation.of("random_page_cost", randomPageCost, "Reflect random I/O costs for the configured storage type.", Severity.INFO, RiskLevel.LOW, name()),
                Recommendation.of("effective_io_concurrency", ioConcurrency, "Expose available I/O queue depth to the planner.", Severity.INFO, RiskLevel.LOW, name())
        );
    }
}
