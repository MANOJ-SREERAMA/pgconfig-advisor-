package com.pgadvisor.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.Severity;
import java.util.List;
import org.junit.jupiter.api.Test;

class RiskValidatorTest {
    private final RiskValidator validator = new RiskValidator();

    @Test
    void flagsOversubscribedMemory() {
        List<com.pgadvisor.model.ValidationResult> findings = validator.validate(TestSupport.profile(), List.of(
                Recommendation.of("shared_buffers", "12000MB", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a"),
                Recommendation.of("work_mem", "1024MB", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a"),
                Recommendation.of("max_connections", "200", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a")
        ));
        assertTrue(findings.stream().anyMatch(f -> f.getParameter().equals("work_mem")));
    }

    @Test
    void flagsReservedConnectionsHigherThanMax() {
        List<com.pgadvisor.model.ValidationResult> findings = validator.validate(TestSupport.profile(), List.of(
                Recommendation.of("max_connections", "10", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a"),
                Recommendation.of("superuser_reserved_connections", "10", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a")
        ));
        assertTrue(findings.stream().anyMatch(f -> f.getParameter().equals("superuser_reserved_connections")));
    }

    @Test
    void flagsSharedBuffersExceeding40PercentOfRam() {
        // 16384 MB total; 40% = 6553 MB; 8000MB > 40%
        List<com.pgadvisor.model.ValidationResult> findings = validator.validate(TestSupport.profile(), List.of(
                Recommendation.of("shared_buffers", "8000MB", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a")
        ));
        assertTrue(findings.stream().anyMatch(f -> f.getParameter().equals("shared_buffers")));
    }

    @Test
    void flagsFsyncAndSynchronousCommitBothOff() {
        List<com.pgadvisor.model.ValidationResult> findings = validator.validate(TestSupport.profile(), List.of(
                Recommendation.of("fsync", "off", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a"),
                Recommendation.of("synchronous_commit", "off", "", Severity.INFO, com.pgadvisor.model.RiskLevel.LOW, "a")
        ));
        assertTrue(findings.stream().anyMatch(f -> f.getParameter().equals("fsync")));
    }
}
