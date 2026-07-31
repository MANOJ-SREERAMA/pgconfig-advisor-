package com.pgadvisor.rules;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import com.pgadvisor.util.FormatUtils;
import com.pgadvisor.util.MemoryCalculator;
import java.util.List;

public class MemoryAdvisor implements Advisor {
    @Override
    public List<Recommendation> advise(ServerProfile profile, CurrentPgConfig currentConfig) {
        int sharedBuffers = MemoryCalculator.recommendedSharedBuffersMb(profile.getTotalMemoryMb(), profile.isDedicatedDbHost());
        int effectiveCache = MemoryCalculator.recommendedEffectiveCacheSizeMb(profile.getTotalMemoryMb(), profile.isDedicatedDbHost());
        int workMem = MemoryCalculator.recommendedWorkMemMb(profile.getTotalMemoryMb(), profile.getExpectedConnections());
        int maintenance = MemoryCalculator.recommendedMaintenanceWorkMemMb(profile.getTotalMemoryMb());
        return List.of(
                Recommendation.of("shared_buffers", FormatUtils.mb(sharedBuffers), "Reserve memory for PostgreSQL shared buffers.", Severity.INFO, RiskLevel.LOW, name()),
                Recommendation.of("effective_cache_size", FormatUtils.mb(effectiveCache), "Reflect likely operating system cache available to the planner.", Severity.INFO, RiskLevel.LOW, name()),
                Recommendation.of("work_mem", FormatUtils.mb(workMem), "Balance per-query memory with concurrency.", Severity.WARNING, RiskLevel.MEDIUM, name()),
                Recommendation.of("maintenance_work_mem", FormatUtils.mb(maintenance), "Accelerate VACUUM and index maintenance tasks.", Severity.INFO, RiskLevel.LOW, name())
        );
    }
}
