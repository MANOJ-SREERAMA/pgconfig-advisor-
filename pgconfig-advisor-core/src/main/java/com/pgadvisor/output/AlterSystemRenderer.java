package com.pgadvisor.output;

import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.util.FormatUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AlterSystemRenderer implements ReportRenderer {

    /**
     * Parameters that require a full PostgreSQL server restart to take effect.
     */
    private static final Set<String> RESTART_REQUIRED = Set.of(
            "shared_buffers",
            "max_connections",
            "wal_level",
            "max_wal_senders",
            "max_replication_slots",
            "max_worker_processes",
            "shared_preload_libraries",
            "huge_pages",
            "max_prepared_transactions"
    );

    @Override
    public String render(RecommendationReport report) {
        List<Recommendation> restartRequired = new ArrayList<>();
        List<Recommendation> reloadOnly = new ArrayList<>();
        for (Recommendation recommendation : report.getRecommendations()) {
            if (RESTART_REQUIRED.contains(recommendation.getParameter())) {
                restartRequired.add(recommendation);
            } else {
                reloadOnly.add(recommendation);
            }
        }
        StringBuilder builder = new StringBuilder();
        if (!reloadOnly.isEmpty()) {
            builder.append("-- Reload-only parameters (SELECT pg_reload_conf(); to apply)").append(System.lineSeparator());
            for (Recommendation recommendation : reloadOnly) {
                appendAlterSystem(builder, recommendation);
            }
            builder.append("SELECT pg_reload_conf();").append(System.lineSeparator());
        }
        if (!restartRequired.isEmpty()) {
            if (!reloadOnly.isEmpty()) {
                builder.append(System.lineSeparator());
            }
            builder.append("-- Restart-required parameters (PostgreSQL must be restarted to apply)").append(System.lineSeparator());
            for (Recommendation recommendation : restartRequired) {
                appendAlterSystem(builder, recommendation);
            }
            builder.append("-- Run: pg_ctl restart  (or use your service manager)").append(System.lineSeparator());
        }
        return builder.toString();
    }

    private void appendAlterSystem(StringBuilder builder, Recommendation recommendation) {
        builder.append("ALTER SYSTEM SET ")
                .append(recommendation.getParameter())
                .append(" = ")
                .append(FormatUtils.quoteIfNeeded(recommendation.getValue()))
                .append(';')
                .append(System.lineSeparator());
    }
}
