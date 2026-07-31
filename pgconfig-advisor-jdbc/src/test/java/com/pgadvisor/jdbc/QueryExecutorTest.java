package com.pgadvisor.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.util.List;
import org.junit.jupiter.api.Test;

class QueryExecutorTest {
    @Test
    void readsRowsIntoMaps() throws Exception {
        Connection connection = JdbcTestSupport.connectionForRows(List.of("name", "setting"), List.of(List.of("shared_buffers", "1024MB")));
        var rows = new QueryExecutor(connection).query("select 1");
        assertEquals("shared_buffers", rows.get(0).get("name"));
    }

    @Test
    void readsSingleValueFromFirstColumn() throws Exception {
        Connection connection = JdbcTestSupport.connectionForRows(List.of("server_version_num"), List.of(List.of("150000")));
        assertEquals("150000", new QueryExecutor(connection).querySingleValue("show server_version_num").orElseThrow());
    }
}
