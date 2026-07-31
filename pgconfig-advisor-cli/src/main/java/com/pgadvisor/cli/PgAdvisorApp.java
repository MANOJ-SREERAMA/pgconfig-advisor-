package com.pgadvisor.cli;

import picocli.CommandLine;

public final class PgAdvisorApp {
    private PgAdvisorApp() {
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new RootCommand()).execute(args);
        System.exit(exitCode);
    }
}
