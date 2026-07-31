package com.pgadvisor.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SuggestCommandTest {
    @Test
    void rendersMarkdownByDefault() {
        var result = CommandTestSupport.execute(new SuggestCommand(), "--memory-mb", "8192", "--cpu", "4", "--connections", "100");
        assertEquals(0, result.exitCode);
        assertTrue(result.stdout.contains("pgconfig-advisor report"));
    }

    @Test
    void supportsConfFormat() {
        var result = CommandTestSupport.execute(new SuggestCommand(), "--preset", "startup-example", "--format", "conf");
        assertTrue(result.stdout.contains("shared_buffers ="));
    }

    @Test
    void supportsBuiltinPreset() {
        var result = CommandTestSupport.execute(new SuggestCommand(), "--preset", "saas-example", "--format", "json");
        assertTrue(result.stdout.contains("\"recommendations\""));
    }
}
