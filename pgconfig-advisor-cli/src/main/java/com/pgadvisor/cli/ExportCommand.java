package com.pgadvisor.cli;

import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.StorageType;
import com.pgadvisor.model.WorkloadType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "export", description = "Export recommendations to a specific format")
public class ExportCommand implements Callable<Integer> {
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
    @Option(names = "--format", defaultValue = "conf") String format;
    @Option(names = "--output") Path output;

    @Override
    public Integer call() throws Exception {
        ServerProfile serverProfile = CliSupport.buildProfile(preset, profile, memoryMb, cpu, storage, workload, connections, version, dedicated, databaseSizeGb, durability);
        String rendered = CliSupport.renderer(format).render(CliSupport.generateReport(serverProfile, Collections.emptyMap()));
        if (output == null) {
            System.out.println(rendered);
        } else {
            Files.writeString(output, rendered);
        }
        return 0;
    }
}
