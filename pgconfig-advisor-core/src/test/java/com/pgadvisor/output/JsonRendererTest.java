package com.pgadvisor.output;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import org.junit.jupiter.api.Test;

class JsonRendererTest {
    private final JsonRenderer renderer = new JsonRenderer();

    @Test
    void rendersRecommendationsAsJson() throws Exception {
        assertTrue(renderer.render(TestSupport.sampleReport()).contains("\"recommendations\""));
    }

    @Test
    void rendersProfileDataAsJson() throws Exception {
        assertTrue(renderer.render(TestSupport.sampleReport()).contains("\"totalMemoryMb\""));
    }
}
