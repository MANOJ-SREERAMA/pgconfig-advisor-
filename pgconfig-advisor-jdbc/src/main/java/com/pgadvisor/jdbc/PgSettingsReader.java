package com.pgadvisor.jdbc;

import com.pgadvisor.model.CurrentPgConfig;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PgSettingsReader {
    public CurrentPgConfig read(Connection connection) throws SQLException {
        QueryExecutor executor = new QueryExecutor(connection);
        List<Map<String, Object>> rows = executor.query("select name, setting from pg_settings order by name");
        Map<String, String> settings = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            settings.put(String.valueOf(row.get("name")), String.valueOf(row.get("setting")));
        }
        String version = executor.querySingleValue("show server_version_num").map(Object::toString).orElse("150000");
        return new CurrentPgConfig(normalizeVersion(version), settings);
    }

    private String normalizeVersion(String raw) {
        if (raw.length() >= 2 && raw.chars().allMatch(Character::isDigit)) {
            return Integer.parseInt(raw) / 10000 + "";
        }
        return raw;
    }
}
