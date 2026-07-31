package com.pgadvisor.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PgStatsCollector {
    public Map<String, Object> collect(Connection connection) throws SQLException {
        QueryExecutor executor = new QueryExecutor(connection);
        Map<String, Object> stats = new LinkedHashMap<>();
        collectInto(stats, executor.query("select numbackends, xact_commit, xact_rollback, blks_hit, blks_read from pg_stat_database where datname = current_database()"));
        collectInto(stats, executor.query("select checkpoints_timed, checkpoints_req from pg_stat_bgwriter"));
        return stats;
    }

    private void collectInto(Map<String, Object> target, List<Map<String, Object>> rows) {
        if (!rows.isEmpty()) {
            target.putAll(rows.get(0));
        }
    }
}
