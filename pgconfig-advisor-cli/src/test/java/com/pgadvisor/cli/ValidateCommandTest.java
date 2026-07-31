package com.pgadvisor.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidateCommandTest {
    @Test
    void reportsValidConfiguration() {
        var result = CommandTestSupport.execute(new ValidateCommand(), "-Dshared_buffers=1024MB", "-Dfsync=on");
        assertEquals(0, result.exitCode);
        assertTrue(result.stdout.contains("Configuration is valid."));
    }

    @Test
    void returnsNonZeroForInvalidSetting() {
        var result = CommandTestSupport.execute(new ValidateCommand(), "-Dshared_buffers=64MB");
        assertNotEquals(0, result.exitCode);
    }

    @Test
    void printsValidationMessageForInvalidSetting() {
        var result = CommandTestSupport.execute(new ValidateCommand(), "-Dfsync=maybe");
        assertTrue(result.stdout.contains("fsync"));
    }

    @Test
    void strictFlagFailsWhenHighRiskFindingPresent() {
        // 1024MB RAM with 1000 connections causes work_mem oversubscription (HIGH risk)
        var result = CommandTestSupport.execute(new ValidateCommand(),
                "--memory-mb", "1024", "--connections", "1000", "--strict");
        assertNotEquals(0, result.exitCode);
    }

    @Test
    void strictFlagDoesNotFailOnCleanConfig() {
        var result = CommandTestSupport.execute(new ValidateCommand(),
                "-Dshared_buffers=1024MB", "-Dfsync=on", "--strict");
        assertEquals(0, result.exitCode);
    }
}
