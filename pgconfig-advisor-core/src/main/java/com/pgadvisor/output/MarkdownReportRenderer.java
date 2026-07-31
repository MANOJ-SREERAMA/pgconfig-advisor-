package com.pgadvisor.output;

import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.model.ValidationResult;

public class MarkdownReportRenderer implements ReportRenderer {
    @Override
    public String render(RecommendationReport report) {
        StringBuilder builder = new StringBuilder();
        builder.append("# pgconfig-advisor report\n\n");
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
        return builder.toString();
    }
}
