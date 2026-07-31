package com.pgadvisor.validation;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.ServerProfile;
import java.util.List;
import org.junit.jupiter.api.Test;

class DurabilityValidatorTest {
    private final DurabilityValidator validator = new DurabilityValidator();

    @Test
    void maxSafetyRequiresFsync() {
        ServerProfile profile = TestSupport.profile();
        profile.setDurabilityPreference(DurabilityPreference.MAX_SAFETY);
        assertTrue(validator.validate(profile, List.of(Recommendation.of("fsync", "off", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a"))).stream().anyMatch(f -> f.getParameter().equals("fsync")));
    }

    @Test
    void balancedWarnsOnFullPageWritesOff() {
        assertTrue(validator.validate(TestSupport.profile(), List.of(Recommendation.of("full_page_writes", "off", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a"))).stream().anyMatch(f -> f.getParameter().equals("full_page_writes")));
    }

    @Test
    void maxPerformanceAllowsLowerDurability() {
        ServerProfile profile = TestSupport.profile();
        profile.setDurabilityPreference(DurabilityPreference.MAX_PERFORMANCE);
        assertTrue(validator.validate(profile, List.of(Recommendation.of("synchronous_commit", "remote_apply", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a"))).stream().anyMatch(f -> f.getParameter().equals("synchronous_commit")));
    }
}
