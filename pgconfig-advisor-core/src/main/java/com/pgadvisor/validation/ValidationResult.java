package com.pgadvisor.validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ValidationResult {
    private final List<com.pgadvisor.model.ValidationResult> findings = new ArrayList<>();

    public ValidationResult add(com.pgadvisor.model.ValidationResult finding) {
        if (finding != null) {
            findings.add(finding);
        }
        return this;
    }

    public ValidationResult addAll(List<com.pgadvisor.model.ValidationResult> values) {
        findings.addAll(values);
        return this;
    }

    public List<com.pgadvisor.model.ValidationResult> getFindings() {
        return Collections.unmodifiableList(findings);
    }

    public boolean hasErrors() {
        return findings.stream().anyMatch(finding -> finding.getSeverity() == com.pgadvisor.model.Severity.ERROR);
    }
}
