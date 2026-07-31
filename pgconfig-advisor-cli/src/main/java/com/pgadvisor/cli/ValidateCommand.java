package com.pgadvisor.cli;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.StorageType;
import com.pgadvisor.model.ValidationResult;
import com.pgadvisor.model.WorkloadType;
import com.pgadvisor.validation.DurabilityValidator;
import com.pgadvisor.validation.ParameterValidator;
import com.pgadvisor.validation.RiskValidator;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "validate", description = "Validate a configuration or generated profile")
public class ValidateCommand implements Callable<Integer> {
    @Option(names = "--preset") String preset;
    @Option(names = "--profile") Path profile;
    @Option(names = "--memory-mb") Integer memoryMb;
    @Option(names = "--cpu") Integer cpu;
    @Option(names = "--storage") StorageType storage;
    @Option(names = "--workload") WorkloadType workload;
    @Option(names = "--connections") Integer connections;
    @Option(names = "--version") String version;
    @Option(names = "--dedicated") Boolean dedicated;
    @Option(names = "--database-size-gb") Integer databaseSizeGb;
    @Option(names = "--durability") DurabilityPreference durability;
    @Option(names = "-D", arity = "1", description = "Setting in key=value form") Map<String, String> settings = new LinkedHashMap<>();
    @Option(names = "--strict", defaultValue = "false", description = "Fail on MEDIUM risk findings in addition to ERROR severity") boolean strict;

    @Override
    public Integer call() throws Exception {
        ServerProfile serverProfile = CliSupport.buildProfile(preset, profile, memoryMb, cpu, storage, workload, connections, version, dedicated, databaseSizeGb, durability);
        CurrentPgConfig config = new CurrentPgConfig(serverProfile.getPostgresVersion(), settings);
        List<ValidationResult> findings = new ArrayList<>();
        findings.addAll(new ParameterValidator().validate(config));
        findings.addAll(new RiskValidator().validate(serverProfile, CliSupport.generateReport(serverProfile, settings).getRecommendations()));
        findings.addAll(new DurabilityValidator().validate(serverProfile, CliSupport.generateReport(serverProfile, settings).getRecommendations()));
        if (findings.isEmpty()) {
            System.out.println("Configuration is valid.");
        } else {
            findings.forEach(finding -> System.out.println(finding.getSeverity() + " " + finding.getParameter() + ": " + finding.getMessage()));
        }
        if (strict) {
            return findings.stream().anyMatch(f -> f.getSeverity() == com.pgadvisor.model.Severity.ERROR
                    || f.getRiskLevel() == com.pgadvisor.model.RiskLevel.MEDIUM
                    || f.getRiskLevel() == com.pgadvisor.model.RiskLevel.HIGH
                    || f.getRiskLevel() == com.pgadvisor.model.RiskLevel.CRITICAL) ? 1 : 0;
        }
        return findings.stream().anyMatch(finding -> finding.getSeverity() == com.pgadvisor.model.Severity.ERROR) ? 1 : 0;
    }
}
