package com.pgadvisor.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ProfileCommandTest {
    @Test
    void listsBuiltInProfiles() {
        var result = CommandTestSupport.execute(new ProfileCommand());
        assertEquals(0, result.exitCode);
        assertTrue(result.stdout.contains("saas-example"));
    }

    @Test
    void printsSpecificProfile() {
        var result = CommandTestSupport.execute(new ProfileCommand(), "startup-example");
        assertEquals(0, result.exitCode);
        assertTrue(result.stdout.contains("startup-example"));
    }
}
