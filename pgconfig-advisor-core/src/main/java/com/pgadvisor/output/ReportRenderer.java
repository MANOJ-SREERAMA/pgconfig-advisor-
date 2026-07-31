package com.pgadvisor.output;

import com.pgadvisor.model.RecommendationReport;

public interface ReportRenderer {
    String render(RecommendationReport report) throws Exception;
}
