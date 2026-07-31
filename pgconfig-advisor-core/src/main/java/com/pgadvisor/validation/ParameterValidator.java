package com.pgadvisor.validation;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.ValidationResult;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ParameterValidator {
    private final Map<String, ParameterConstraint> constraints = new LinkedHashMap<>();

    public ParameterValidator() {
        register("shared_buffers", new ParameterConstraint("shared_buffers", 128d, 1048576d, null, null));
        register("effective_cache_size", new ParameterConstraint("effective_cache_size", 128d, 4194304d, null, null));
        register("work_mem", new ParameterConstraint("work_mem", 1d, 1048576d, null, null));
        register("maintenance_work_mem", new ParameterConstraint("maintenance_work_mem", 16d, 2097152d, null, null));
        register("max_connections", new ParameterConstraint("max_connections", 10d, 100000d, null, null));
        register("superuser_reserved_connections", new ParameterConstraint("superuser_reserved_connections", 1d, 100d, null, null));
        register("random_page_cost", new ParameterConstraint("random_page_cost", 1d, 10d, null, null));
        register("effective_io_concurrency", new ParameterConstraint("effective_io_concurrency", 0d, 1000d, null, null));
        register("checkpoint_completion_target", new ParameterConstraint("checkpoint_completion_target", 0.5d, 1.0d, null, null));
        register("synchronous_commit", new ParameterConstraint("synchronous_commit", null, null, Set.of("remote_apply", "on", "off", "local"), null));
        register("fsync", new ParameterConstraint("fsync", null, null, Set.of("on", "off"), null));
        register("full_page_writes", new ParameterConstraint("full_page_writes", null, null, Set.of("on", "off"), null));
        register("autovacuum", new ParameterConstraint("autovacuum", null, null, Set.of("on", "off"), null));
        register("max_parallel_workers_per_gather", new ParameterConstraint("max_parallel_workers_per_gather", 0d, 1024d, null, "9.6"));
        register("huge_pages", new ParameterConstraint("huge_pages", null, null, Set.of("on", "off", "try"), null));
        register("idle_in_transaction_session_timeout", new ParameterConstraint("idle_in_transaction_session_timeout", 0d, 2147483647d, null, null));
    }

    public List<ValidationResult> validate(CurrentPgConfig config) {
        return validateMap(config.getSettings(), config.getPostgresVersion());
    }

    public List<ValidationResult> validateRecommendations(List<Recommendation> recommendations, String version) {
        Map<String, String> values = new LinkedHashMap<>();
        for (Recommendation recommendation : recommendations) {
            values.put(recommendation.getParameter(), recommendation.getValue());
        }
        return validateMap(values, version);
    }

    private List<ValidationResult> validateMap(Map<String, String> values, String version) {
        List<ValidationResult> results = new ArrayList<>();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            ParameterConstraint constraint = constraints.get(entry.getKey());
            if (constraint != null) {
                ValidationResult result = constraint.validate(entry.getValue(), version);
                if (result != null) {
                    results.add(result);
                }
            }
        }
        return results;
    }

    private void register(String name, ParameterConstraint constraint) {
        constraints.put(name, constraint);
    }
}
