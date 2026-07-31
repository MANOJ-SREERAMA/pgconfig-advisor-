package com.pgadvisor.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RootCommandTest {
    @Test
    void rootCommandPrintsGuidance() {
        var result = CommandTestSupport.execute(new RootCommand());
        assertEquals(0, result.exitCode);
        assertTrue(result.stdout.contains("Use a subcommand"));
    }

    @Test
    void rootCommandProvidesHelp() {
        var result = CommandTestSupport.execute(new RootCommand(), "--help");
        assertEquals(0, result.exitCode);
        assertTrue(result.stdout.contains("PostgreSQL configuration recommendation utility"));
    }
}
