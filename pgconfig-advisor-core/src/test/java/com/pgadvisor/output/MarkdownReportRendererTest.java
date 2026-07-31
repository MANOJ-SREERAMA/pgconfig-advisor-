package com.pgadvisor.output;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.ValidationResult;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.RiskLevel;
import org.junit.jupiter.api.Test;

class MarkdownReportRendererTest {
    private final MarkdownReportRenderer renderer = new MarkdownReportRenderer();

    @Test
    void rendersTableHeader() {
        assertTrue(renderer.render(TestSupport.sampleReport()).contains("| Parameter | Value | Severity | Risk | Advisor |"));
    }

    @Test
    void rendersValidationSectionWhenFindingsExist() {
        var report = TestSupport.sampleReport();
        report.addValidation(ValidationResult.of("fsync", "warning", Severity.WARNING, RiskLevel.MEDIUM));
        assertTrue(renderer.render(report).contains("## Validation findings"));
    }
}
