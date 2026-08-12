package com.pgadvisor.rules;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import com.pgadvisor.util.FormatUtils;
import com.pgadvisor.util.MemoryCalculator;
import java.util.ArrayList;
import java.util.List;

public class MemoryAdvisor implements Advisor {

    private static final int HUGE_PAGES_THRESHOLD_MB = 65536; // 64 GB

    @Override
    public List<Recommendation> advise(ServerProfile profile, CurrentPgConfig currentConfig) {
        int sharedBuffers = MemoryCalculator.recommendedSharedBuffersMb(profile.getTotalMemoryMb(), profile.isDedicatedDbHost());
        int effectiveCache = MemoryCalculator.recommendedEffectiveCacheSizeMb(profile.getTotalMemoryMb(), profile.isDedicatedDbHost());
        int workMem = MemoryCalculator.recommendedWorkMemMb(profile.getTotalMemoryMb(), profile.getExpectedConnections());
        int maintenance = MemoryCalculator.recommendedMaintenanceWorkMemMb(profile.getTotalMemoryMb());
        List<Recommendation> recommendations = new ArrayList<>();
        recommendations.add(Recommendation.of("shared_buffers", FormatUtils.mb(sharedBuffers), "Reserve memory for PostgreSQL shared buffers.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("effective_cache_size", FormatUtils.mb(effectiveCache), "Reflect likely operating system cache available to the planner.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("work_mem", FormatUtils.mb(workMem), "Balance per-query memory with concurrency based on expected active connections.", Severity.WARNING, RiskLevel.MEDIUM, name()));
        recommendations.add(Recommendation.of("maintenance_work_mem", FormatUtils.mb(maintenance), "Accelerate VACUUM and index maintenance tasks.", Severity.INFO, RiskLevel.LOW, name()));
        if (profile.getTotalMemoryMb() > HUGE_PAGES_THRESHOLD_MB) {
            recommendations.add(Recommendation.of("huge_pages", "try", "Enable huge pages on Linux to reduce TLB pressure on large-memory servers.", Severity.INFO, RiskLevel.LOW, name()));
        }
        return recommendations;
    }
}
