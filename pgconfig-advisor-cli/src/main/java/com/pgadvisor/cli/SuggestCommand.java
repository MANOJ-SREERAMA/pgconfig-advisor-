package com.pgadvisor.cli;

import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.StorageType;
import com.pgadvisor.model.WorkloadType;
import java.nio.file.Path;
import java.util.Collections;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "suggest", description = "Generate PostgreSQL recommendations")
public class SuggestCommand implements Callable<Integer> {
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
    @Option(names = "--format", defaultValue = "markdown") String format;

    @Override
    public Integer call() throws Exception {
        ServerProfile serverProfile = CliSupport.buildProfile(preset, profile, memoryMb, cpu, storage, workload, connections, version, dedicated, databaseSizeGb, durability);
        System.out.println(CliSupport.renderer(format).render(CliSupport.generateReport(serverProfile, Collections.emptyMap())));
        return 0;
    }
}
