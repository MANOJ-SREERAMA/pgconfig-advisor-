package com.pgadvisor.rules;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.WorkloadType;
import com.pgadvisor.util.FormatUtils;
import com.pgadvisor.util.MemoryCalculator;
import java.util.List;

public class AutovacuumAdvisor implements Advisor {
    @Override
    public List<Recommendation> advise(ServerProfile profile, CurrentPgConfig currentConfig) {
        boolean writeHeavy = profile.getWorkloadType() == WorkloadType.WRITE_HEAVY || profile.getWorkloadType() == WorkloadType.OLTP;
        return List.of(
                Recommendation.of("autovacuum", FormatUtils.bool(true), "Autovacuum should remain enabled for healthy heap maintenance.", Severity.ERROR, RiskLevel.HIGH, name()),
                Recommendation.of("autovacuum_max_workers", Integer.toString(Math.max(3, Math.min(10, profile.getCpuCores() / 2))), "Scale vacuum worker count with CPU availability.", Severity.INFO, RiskLevel.LOW, name()),
                Recommendation.of("autovacuum_naptime", writeHeavy ? "15s" : "30s", "Reduce vacuum lag for write-intensive workloads.", Severity.WARNING, RiskLevel.MEDIUM, name()),
                Recommendation.of("autovacuum_vacuum_scale_factor", writeHeavy ? "0.05" : "0.10", "Trigger vacuum sooner on busy tables.", Severity.WARNING, RiskLevel.MEDIUM, name()),
                Recommendation.of("autovacuum_analyze_scale_factor", writeHeavy ? "0.02" : "0.05", "Refresh statistics often enough for accurate plans.", Severity.INFO, RiskLevel.LOW, name()),
                Recommendation.of("autovacuum_work_mem", FormatUtils.mb(MemoryCalculator.clamp(profile.getTotalMemoryMb() / 32, 64, 1024)), "Give each autovacuum worker memory to avoid disk spill.", Severity.INFO, RiskLevel.LOW, name())
        );
    }
}
