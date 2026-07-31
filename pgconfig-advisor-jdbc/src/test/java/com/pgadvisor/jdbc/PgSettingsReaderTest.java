package com.pgadvisor.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

class PgSettingsReaderTest {
    @Test
    void loadsSettingsIntoCurrentConfig() throws Exception {
        Connection connection = mock(Connection.class);
        Statement statement = mock(Statement.class);
        ResultSet settingsRs = mock(ResultSet.class);
        ResultSet versionRs = mock(ResultSet.class);
        ResultSetMetaData settingsMeta = mock(ResultSetMetaData.class);
        ResultSetMetaData versionMeta = mock(ResultSetMetaData.class);
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery("select name, setting from pg_settings order by name")).thenReturn(settingsRs);
        when(statement.executeQuery("show server_version_num")).thenReturn(versionRs);
        when(settingsRs.getMetaData()).thenReturn(settingsMeta);
        when(settingsMeta.getColumnCount()).thenReturn(2);
        when(settingsMeta.getColumnLabel(1)).thenReturn("name");
        when(settingsMeta.getColumnLabel(2)).thenReturn("setting");
        when(settingsRs.next()).thenReturn(true, false);
        when(settingsRs.getObject(1)).thenReturn("shared_buffers");
        when(settingsRs.getObject(2)).thenReturn("1024MB");
        when(versionRs.getMetaData()).thenReturn(versionMeta);
        when(versionMeta.getColumnCount()).thenReturn(1);
        when(versionMeta.getColumnLabel(1)).thenReturn("server_version_num");
        when(versionRs.next()).thenReturn(true, false);
        when(versionRs.getObject(1)).thenReturn("150000");

        var config = new PgSettingsReader().read(connection);
        assertEquals("1024MB", config.getSetting("shared_buffers"));
    }

    @Test
    void normalizesNumericVersion() throws Exception {
        Connection connection = mock(Connection.class);
        Statement statement = mock(Statement.class);
        ResultSet settingsRs = mock(ResultSet.class);
        ResultSet versionRs = mock(ResultSet.class);
        ResultSetMetaData settingsMeta = mock(ResultSetMetaData.class);
        ResultSetMetaData versionMeta = mock(ResultSetMetaData.class);
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery("select name, setting from pg_settings order by name")).thenReturn(settingsRs);
        when(statement.executeQuery("show server_version_num")).thenReturn(versionRs);
        when(settingsRs.getMetaData()).thenReturn(settingsMeta);
        when(settingsMeta.getColumnCount()).thenReturn(2);
        when(settingsMeta.getColumnLabel(1)).thenReturn("name");
        when(settingsMeta.getColumnLabel(2)).thenReturn("setting");
        when(settingsRs.next()).thenReturn(false);
        when(versionRs.getMetaData()).thenReturn(versionMeta);
        when(versionMeta.getColumnCount()).thenReturn(1);
        when(versionMeta.getColumnLabel(1)).thenReturn("server_version_num");
        when(versionRs.next()).thenReturn(true, false);
        when(versionRs.getObject(1)).thenReturn("150000");

        var config = new PgSettingsReader().read(connection);
        assertEquals("15", config.getPostgresVersion());
    }
}
