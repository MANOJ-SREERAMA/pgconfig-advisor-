package com.pgadvisor.jdbc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.List;

final class JdbcTestSupport {
    private JdbcTestSupport() {
    }

    static Connection connectionForRows(List<String> columns, List<List<Object>> rows) throws Exception {
        Connection connection = mock(Connection.class);
        Statement statement = mock(Statement.class);
        ResultSet resultSet = mock(ResultSet.class);
        ResultSetMetaData metaData = mock(ResultSetMetaData.class);
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery(org.mockito.ArgumentMatchers.anyString())).thenReturn(resultSet);
        when(resultSet.getMetaData()).thenReturn(metaData);
        when(metaData.getColumnCount()).thenReturn(columns.size());
        for (int i = 0; i < columns.size(); i++) {
            when(metaData.getColumnLabel(i + 1)).thenReturn(columns.get(i));
        }
        org.mockito.stubbing.OngoingStubbing<Boolean> next = when(resultSet.next());
        for (int i = 0; i < rows.size(); i++) {
            next = next.thenReturn(true);
        }
        next.thenReturn(false);
        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            List<Object> row = rows.get(rowIndex);
            for (int col = 0; col < row.size(); col++) {
                when(resultSet.getObject(col + 1)).thenReturn(row.get(col));
            }
        }
        return connection;
    }
}
