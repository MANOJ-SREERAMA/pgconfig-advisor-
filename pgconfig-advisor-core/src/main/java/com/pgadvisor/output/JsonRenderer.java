package com.pgadvisor.output;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pgadvisor.model.RecommendationReport;

public class JsonRenderer implements ReportRenderer {
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Override
    public String render(RecommendationReport report) throws Exception {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(report);
    }
}
