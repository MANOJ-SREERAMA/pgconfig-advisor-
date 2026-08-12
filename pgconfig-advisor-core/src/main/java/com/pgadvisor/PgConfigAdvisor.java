package com.pgadvisor;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.RecommendationReport;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.rules.Advisor;
import com.pgadvisor.rules.AutovacuumAdvisor;
import com.pgadvisor.rules.ConnectionAdvisor;
import com.pgadvisor.rules.MemoryAdvisor;
import com.pgadvisor.rules.MonitoringAdvisor;
import com.pgadvisor.rules.ParallelQueryAdvisor;
import com.pgadvisor.rules.PlannerAdvisor;
import com.pgadvisor.rules.WalCheckpointAdvisor;
import com.pgadvisor.validation.DurabilityValidator;
import com.pgadvisor.validation.ParameterValidator;
import com.pgadvisor.validation.RiskValidator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PgConfigAdvisor {
    private final List<Advisor> advisors;
    private final ParameterValidator parameterValidator = new ParameterValidator();
    private final RiskValidator riskValidator = new RiskValidator();
    private final DurabilityValidator durabilityValidator = new DurabilityValidator();

    public PgConfigAdvisor() {
        this(List.of(
                new MemoryAdvisor(),
                new ConnectionAdvisor(),
                new PlannerAdvisor(),
                new WalCheckpointAdvisor(),
                new AutovacuumAdvisor(),
                new MonitoringAdvisor(),
                new ParallelQueryAdvisor()
        ));
    }

    public PgConfigAdvisor(List<Advisor> advisors) {
        this.advisors = advisors;
    }

    public RecommendationReport generateReport(ServerProfile profile, CurrentPgConfig currentConfig) {
        RecommendationReport report = new RecommendationReport(profile);
        Map<String, Recommendation> merged = new LinkedHashMap<>();
        AutovacuumAdvisor autovacuumAdvisor = null;
        for (Advisor advisor : advisors) {
            for (Recommendation recommendation : advisor.advise(profile, currentConfig)) {
                merged.put(recommendation.getParameter(), recommendation);
            }
            if (advisor instanceof AutovacuumAdvisor) {
                autovacuumAdvisor = (AutovacuumAdvisor) advisor;
            }
        }
        report.setRecommendations(new ArrayList<>(merged.values()));
        if (autovacuumAdvisor != null) {
            autovacuumAdvisor.addTableSuggestions(profile, report);
        }
        report.getValidations().addAll(parameterValidator.validateRecommendations(report.getRecommendations(), profile.getPostgresVersion()));
        report.getValidations().addAll(riskValidator.validate(profile, report.getRecommendations()));
        report.getValidations().addAll(durabilityValidator.validate(profile, report.getRecommendations()));
        report.sort();
        return report;
    }
}
