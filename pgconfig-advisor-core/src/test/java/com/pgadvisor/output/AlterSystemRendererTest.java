package com.pgadvisor.output;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import org.junit.jupiter.api.Test;

class AlterSystemRendererTest {
    private final AlterSystemRenderer renderer = new AlterSystemRenderer();

    @Test
    void rendersAlterSystemStatements() {
        assertTrue(renderer.render(TestSupport.sampleReport()).contains("ALTER SYSTEM SET shared_buffers"));
    }

    @Test
    void appendsReloadCommand() {
        assertTrue(renderer.render(TestSupport.sampleReport()).contains("SELECT pg_reload_conf();"));
    }
}
