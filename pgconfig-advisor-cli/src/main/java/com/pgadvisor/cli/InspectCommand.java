package com.pgadvisor.cli;

import com.pgadvisor.jdbc.ConnectionValidator;
import com.pgadvisor.jdbc.PgDiagnostics;
import com.pgadvisor.model.DurabilityPreference;
import com.pgadvisor.model.ServerProfile;
import com.pgadvisor.model.StorageType;
import com.pgadvisor.model.WorkloadType;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "inspect", description = "Inspect a running PostgreSQL instance via JDBC")
public class InspectCommand implements Callable<Integer> {
    @Option(names = "--jdbc-url", required = true) String jdbcUrl;
    @Option(names = "--username") String username;
    @Option(names = "--password") String password;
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
    @Option(names = "--recommend", defaultValue = "false", description = "Run advisors and include recommendations in the output") boolean recommend;

    @Override
    public Integer call() throws Exception {
        ServerProfile serverProfile = CliSupport.buildProfile(preset, profile, memoryMb, cpu, storage, workload, connections, version, dedicated, databaseSizeGb, durability);
        Properties properties = new Properties();
        if (username != null) properties.setProperty("user", username);
        if (password != null) properties.setProperty("password", password);
        try (Connection connection = DriverManager.getConnection(jdbcUrl, properties)) {
            if (!new ConnectionValidator().isValid(connection)) {
                throw new IllegalStateException("JDBC connection is not valid");
            }
            if (recommend) {
                System.out.println(CliSupport.renderer(format).render(new PgDiagnostics().analyze(connection, serverProfile)));
            } else {
                System.out.println(CliSupport.renderer(format).render(new PgDiagnostics().analyze(connection, serverProfile)));
            }
            return 0;
        }
    }
}
