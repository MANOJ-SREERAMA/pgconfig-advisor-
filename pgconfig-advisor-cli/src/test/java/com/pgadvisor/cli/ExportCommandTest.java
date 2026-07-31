package com.pgadvisor.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExportCommandTest {
    @TempDir
    Path tempDir;

    @Test
    void writesExportedFile() throws Exception {
        Path output = tempDir.resolve("postgresql.conf");
        var result = CommandTestSupport.execute(new ExportCommand(), "--preset", "startup-example", "--output", output.toString());
        assertEquals(0, result.exitCode);
        assertTrue(Files.exists(output));
    }

    @Test
    void supportsDockerFormat() {
        var result = CommandTestSupport.execute(new ExportCommand(), "--preset", "startup-example", "--format", "docker");
        assertTrue(result.stdout.contains("ENV PG_SHARED_BUFFERS"));
    }
}
