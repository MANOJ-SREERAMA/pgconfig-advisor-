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

    @Test
    void rendersExecutiveSummarySection() {
        String output = renderer.render(TestSupport.sampleReport());
        assertTrue(output.contains("## Executive Summary"));
    }

    @Test
    void executiveSummaryContainsTopRecommendations() {
        String output = renderer.render(TestSupport.sampleReport());
        assertTrue(output.contains("## Executive Summary"));
        assertTrue(output.contains("1."));
    }

    @Test
    void rendersNotesWhenPresent() {
        var report = TestSupport.sampleReport();
        report.addNote("ALTER TABLE my_table SET (autovacuum_vacuum_scale_factor = 0.01);");
        String output = renderer.render(report);
        assertTrue(output.contains("## Per-table suggestions"));
        assertTrue(output.contains("ALTER TABLE"));
    }
}
