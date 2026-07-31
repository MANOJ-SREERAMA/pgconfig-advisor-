package com.pgadvisor.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.model.CurrentPgConfig;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ParameterValidatorTest {
    private final ParameterValidator validator = new ParameterValidator();

    @Test
    void acceptsValidConfiguration() {
        assertTrue(validator.validate(new CurrentPgConfig("15", Map.of("shared_buffers", "1024MB", "fsync", "on"))).isEmpty());
    }

    @Test
    void rejectsTooSmallSharedBuffers() {
        assertEquals("shared_buffers", validator.validate(new CurrentPgConfig("15", Map.of("shared_buffers", "64MB"))).get(0).getParameter());
    }

    @Test
    void rejectsUnsupportedBooleanValue() {
        assertEquals("fsync", validator.validate(new CurrentPgConfig("15", Map.of("fsync", "maybe"))).get(0).getParameter());
    }

    @Test
    void rejectsParallelWorkersBeforeSupportedVersion() {
        assertEquals("max_parallel_workers_per_gather", validator.validate(new CurrentPgConfig("9.5", Map.of("max_parallel_workers_per_gather", "2"))).get(0).getParameter());
    }
}
