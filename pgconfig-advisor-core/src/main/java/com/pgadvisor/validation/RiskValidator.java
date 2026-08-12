package com.pgadvisor.validation;

import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.ValidationResult;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RiskValidator {
    public List<ValidationResult> validate(ServerProfile profile, List<Recommendation> recommendations) {
        Map<String, String> values = new LinkedHashMap<>();
        for (Recommendation recommendation : recommendations) {
            values.put(recommendation.getParameter(), recommendation.getValue());
        }
        List<ValidationResult> results = new ArrayList<>();
        int sharedBuffers = toInt(values.get("shared_buffers"));
        int workMem = toInt(values.get("work_mem"));
        int maxConnections = toInt(values.get("max_connections"));
        if (sharedBuffers > 0 && profile.getTotalMemoryMb() > 0) {
            double sharedBufferRatio = sharedBuffers * 1.0 / profile.getTotalMemoryMb();
            if (sharedBufferRatio > 0.40) {
                results.add(ValidationResult.of("shared_buffers", "shared_buffers exceeds 40% of total RAM; may cause OOM or kernel paging issues", Severity.WARNING, RiskLevel.HIGH));
            }
        }
        if (sharedBuffers + (workMem * Math.max(1, maxConnections / 4)) > profile.getTotalMemoryMb()) {
            results.add(ValidationResult.of("work_mem", "shared_buffers and concurrent work_mem can exceed available RAM", Severity.ERROR, RiskLevel.HIGH));
        }
        int reserved = toInt(values.get("superuser_reserved_connections"));
        if (reserved >= maxConnections && maxConnections > 0) {
            results.add(ValidationResult.of("superuser_reserved_connections", "must be lower than max_connections", Severity.ERROR, RiskLevel.HIGH));
        }
        if ("off".equalsIgnoreCase(values.get("fsync")) && "off".equalsIgnoreCase(values.get("synchronous_commit"))) {
            results.add(ValidationResult.of("fsync", "fsync=off with synchronous_commit=off greatly increases data loss risk", Severity.ERROR, RiskLevel.CRITICAL));
        }
        return results;
    }

    private int toInt(String value) {
        if (value == null) {
            return 0;
        }
        String cleaned = value.replaceAll("[^0-9-]", "");
        return cleaned.isEmpty() ? 0 : Integer.parseInt(cleaned);
    }
}
