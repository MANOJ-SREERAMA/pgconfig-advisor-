package com.pgadvisor.rules;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.StorageType;
import com.pgadvisor.util.FormatUtils;
import java.util.ArrayList;
import java.util.List;

public class WalCheckpointAdvisor implements Advisor {
    @Override
    public List<Recommendation> advise(ServerProfile profile, CurrentPgConfig currentConfig) {
        List<Recommendation> recommendations = new ArrayList<>();
        int walSizeGb = Math.max(2, Math.min(64, Math.max(2, profile.getDatabaseSizeGb() / 20)));
        recommendations.add(Recommendation.of("checkpoint_timeout", "15min", "Longer checkpoint intervals reduce write amplification.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("checkpoint_completion_target", "0.9", "Spread checkpoints smoothly over the interval.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("max_wal_size", walSizeGb + "GB", "Allow WAL to absorb bursts between checkpoints.", Severity.WARNING, RiskLevel.MEDIUM, name()));
        recommendations.add(Recommendation.of("min_wal_size", Math.max(1, walSizeGb / 2) + "GB", "Keep WAL segments preallocated for consistent throughput.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("wal_compression", FormatUtils.bool(profile.getStorageType() != StorageType.HDD), "Compression can trade CPU for reduced WAL write volume.", Severity.INFO, RiskLevel.LOW, name()));
        recommendations.add(Recommendation.of("synchronous_commit", synchronousCommit(profile.getDurabilityPreference()), "Align commit durability with the requested safety preference.", Severity.WARNING, risk(profile.getDurabilityPreference()), name()));
        recommendations.add(Recommendation.of("fsync", FormatUtils.bool(profile.getDurabilityPreference() != DurabilityPreference.MAX_PERFORMANCE), "Fsync protects committed transactions during crashes.", Severity.ERROR, risk(profile.getDurabilityPreference()), name()));
        recommendations.add(Recommendation.of("full_page_writes", FormatUtils.bool(profile.getDurabilityPreference() != DurabilityPreference.MAX_PERFORMANCE), "Full page writes reduce torn-page risk during crash recovery.", Severity.WARNING, risk(profile.getDurabilityPreference()), name()));
        return recommendations;
    }

    private String synchronousCommit(DurabilityPreference preference) {
        switch (preference) {
            case MAX_SAFETY:
                return "remote_apply";
            case BALANCED:
                return "on";
            default:
                return "off";
        }
    }

    private RiskLevel risk(DurabilityPreference preference) {
        return preference == DurabilityPreference.MAX_PERFORMANCE ? RiskLevel.CRITICAL : preference == DurabilityPreference.BALANCED ? RiskLevel.MEDIUM : RiskLevel.LOW;
    }
}
