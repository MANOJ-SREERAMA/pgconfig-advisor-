package com.pgadvisor.output;

import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.model.RiskLevel;
import com.pgadvisor.model.Severity;
import com.pgadvisor.model.ValidationResult;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MarkdownReportRenderer implements ReportRenderer {

    private static final int EXECUTIVE_SUMMARY_COUNT = 3;

    @Override
    public String render(RecommendationReport report) {
        StringBuilder builder = new StringBuilder();
        builder.append("# pgconfig-advisor report\n\n");
        appendExecutiveSummary(builder, report.getRecommendations());
        builder.append("## All Recommendations\n\n");
        builder.append("| Parameter | Value | Severity | Risk | Advisor |\n");
        builder.append("| --- | --- | --- | --- | --- |\n");
        for (Recommendation recommendation : report.getRecommendations()) {
            builder.append("| ").append(recommendation.getParameter())
                    .append(" | ").append(recommendation.getValue())
                    .append(" | ").append(recommendation.getSeverity())
                    .append(" | ").append(recommendation.getRiskLevel())
                    .append(" | ").append(recommendation.getAdvisor())
                    .append(" |\n");
        }
        if (!report.getValidations().isEmpty()) {
            builder.append("\n## Validation findings\n\n");
            for (ValidationResult validation : report.getValidations()) {
                builder.append("- **").append(validation.getParameter()).append("**: ")
                        .append(validation.getMessage()).append(" (")
                        .append(validation.getSeverity()).append('/').append(validation.getRiskLevel())
                        .append(")\n");
            }
        }
        if (!report.getNotes().isEmpty()) {
            builder.append("\n## Per-table suggestions\n\n");
            builder.append("```sql\n");
            for (String note : report.getNotes()) {
                builder.append(note).append("\n");
            }
            builder.append("```\n");
        }
        return builder.toString();
    }

    private void appendExecutiveSummary(StringBuilder builder, List<Recommendation> recommendations) {
        if (recommendations.isEmpty()) {
            return;
        }
        builder.append("## Executive Summary\n\n");
        builder.append("Top ").append(EXECUTIVE_SUMMARY_COUNT).append(" most impactful changes:\n\n");
        List<Recommendation> top = recommendations.stream()
                .sorted(Comparator.comparingInt((Recommendation r) -> impactScore(r)).reversed())
                .limit(EXECUTIVE_SUMMARY_COUNT)
                .collect(Collectors.toList());
        for (int i = 0; i < top.size(); i++) {
            Recommendation r = top.get(i);
            builder.append(i + 1).append(". **`").append(r.getParameter()).append(" = ").append(r.getValue())
                    .append("`** — ").append(r.getReason()).append('\n');
        }
        builder.append('\n');
    }

    private int impactScore(Recommendation recommendation) {
        return severityScore(recommendation.getSeverity()) * 10 + riskScore(recommendation.getRiskLevel());
    }

    private int severityScore(Severity severity) {
        switch (severity) {
            case ERROR: return 3;
            case WARNING: return 2;
            default: return 1;
        }
    }

    private int riskScore(RiskLevel riskLevel) {
        switch (riskLevel) {
            case CRITICAL: return 4;
            case HIGH: return 3;
            case MEDIUM: return 2;
            default: return 1;
        }
    }
}
