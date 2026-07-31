package com.pgadvisor.output;

import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.util.FormatUtils;

public class ConfFileRenderer implements ReportRenderer {
    @Override
    public String render(RecommendationReport report) {
        StringBuilder builder = new StringBuilder();
        for (Recommendation recommendation : report.getRecommendations()) {
            builder.append(recommendation.getParameter())
                    .append(" = ")
                    .append(FormatUtils.quoteIfNeeded(recommendation.getValue()))
                    .append("  # ")
                    .append(recommendation.getReason())
                    .append(System.lineSeparator());
        }
        return builder.toString();
    }
}
