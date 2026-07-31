package com.pgadvisor.output;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import org.junit.jupiter.api.Test;

class ConfFileRendererTest {
    private final ConfFileRenderer renderer = new ConfFileRenderer();

    @Test
    void rendersParameterAssignment() {
        assertTrue(renderer.render(TestSupport.sampleReport()).contains("shared_buffers = 4096MB"));
    }

    @Test
    void includesRecommendationReasonInComment() {
        assertTrue(renderer.render(TestSupport.sampleReport()).contains("# Reason"));
    }
}
