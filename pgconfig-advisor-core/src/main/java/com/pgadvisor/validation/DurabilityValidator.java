package com.pgadvisor.validation;

import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.ValidationResult;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DurabilityValidator {
    public List<ValidationResult> validate(ServerProfile profile, List<Recommendation> recommendations) {
        Map<String, String> values = new LinkedHashMap<>();
        for (Recommendation recommendation : recommendations) {
            values.put(recommendation.getParameter(), recommendation.getValue());
        }
        List<ValidationResult> results = new ArrayList<>();
        if (profile.getDurabilityPreference() == DurabilityPreference.MAX_SAFETY && !"on".equalsIgnoreCase(values.get("fsync"))) {
            results.add(ValidationResult.of("fsync", "MAX_SAFETY workloads should keep fsync enabled", Severity.ERROR, RiskLevel.HIGH));
        }
        if (profile.getDurabilityPreference() != DurabilityPreference.MAX_PERFORMANCE && !"on".equalsIgnoreCase(values.get("full_page_writes"))) {
            results.add(ValidationResult.of("full_page_writes", "Disabling full_page_writes increases crash recovery risk", Severity.WARNING, RiskLevel.MEDIUM));
        }
        if (profile.getDurabilityPreference() == DurabilityPreference.MAX_PERFORMANCE && "remote_apply".equalsIgnoreCase(values.get("synchronous_commit"))) {
            results.add(ValidationResult.of("synchronous_commit", "MAX_PERFORMANCE should not use the slowest durability mode", Severity.WARNING, RiskLevel.LOW));
        }
        return results;
    }
}
