package com.pgadvisor.rules;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import java.util.List;

public class ParallelQueryAdvisor implements Advisor {
    @Override
    public List<Recommendation> advise(ServerProfile profile, CurrentPgConfig currentConfig) {
        int maxWorkerProcesses = Math.max(8, profile.getCpuCores() * 2);
        int maxParallelWorkers = Math.max(2, profile.getCpuCores());
        int perGather = Math.max(1, Math.min(4, profile.getCpuCores() / 2));
        int maintenance = Math.max(1, Math.min(4, profile.getCpuCores() / 2));
        return List.of(
                Recommendation.of("max_worker_processes", Integer.toString(maxWorkerProcesses), "Size worker process capacity to available CPUs.", Severity.INFO, RiskLevel.LOW, name()),
                Recommendation.of("max_parallel_workers", Integer.toString(maxParallelWorkers), "Expose cluster-wide parallel worker slots.", Severity.INFO, RiskLevel.LOW, name()),
                Recommendation.of("max_parallel_workers_per_gather", Integer.toString(perGather), "Avoid overcommitting too many cores to a single query.", Severity.WARNING, RiskLevel.MEDIUM, name()),
                Recommendation.of("max_parallel_maintenance_workers", Integer.toString(maintenance), "Speed up VACUUM and CREATE INDEX where parallelism helps.", Severity.INFO, RiskLevel.LOW, name())
        );
    }
}
