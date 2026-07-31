package com.pgadvisor.output;

import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;

public class AnsibleRenderer implements ReportRenderer {
    @Override
    public String render(RecommendationReport report) {
        StringBuilder builder = new StringBuilder("postgresql_conf:\n");
        for (Recommendation recommendation : report.getRecommendations()) {
            builder.append("  ").append(recommendation.getParameter()).append(": ").append(recommendation.getValue()).append('\n');
        }
        return builder.toString();
    }
}
