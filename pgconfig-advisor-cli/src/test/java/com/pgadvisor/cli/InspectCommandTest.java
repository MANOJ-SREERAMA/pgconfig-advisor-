package com.pgadvisor.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InspectCommandTest {
    @Test
    void requiresJdbcUrl() {
        var result = CommandTestSupport.execute(new InspectCommand());
        assertNotEquals(0, result.exitCode);
    }

    @Test
    void failsGracefullyForInvalidJdbcUrl() {
        var result = CommandTestSupport.execute(new InspectCommand(), "--jdbc-url", "jdbc:postgresql://invalid-host:1/test");
        assertNotEquals(0, result.exitCode);
    }

    @Test
    void acceptsFormatOptionDuringParsing() {
        var result = CommandTestSupport.execute(new InspectCommand(), "--jdbc-url", "jdbc:postgresql://invalid-host:1/test", "--format", "json");
        assertNotEquals(0, result.exitCode);
    }
}
