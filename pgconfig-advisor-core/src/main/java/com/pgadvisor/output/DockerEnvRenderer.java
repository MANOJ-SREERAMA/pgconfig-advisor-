package com.pgadvisor.output;

import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.util.FormatUtils;

public class DockerEnvRenderer implements ReportRenderer {
    @Override
    public String render(RecommendationReport report) {
        StringBuilder builder = new StringBuilder();
        for (Recommendation recommendation : report.getRecommendations()) {
            builder.append("ENV PG_")
                    .append(FormatUtils.envName(recommendation.getParameter()))
                    .append('=')
                    .append(recommendation.getValue())
                    .append(System.lineSeparator());
        }
        return builder.toString();
    }
}
