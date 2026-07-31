package com.pgadvisor.cli;

import picocli.CommandLine.Command;

@Command(
        name = "pgconfig-advisor",
        mixinStandardHelpOptions = true,
        version = "pgconfig-advisor 1.0.0",
        description = "PostgreSQL configuration recommendation utility",
        subcommands = {
                SuggestCommand.class,
                InspectCommand.class,
                ValidateCommand.class,
                ExportCommand.class,
                ProfileCommand.class
        }
)
public class RootCommand implements Runnable {
    @Override
    public void run() {
        System.out.println("Use a subcommand such as suggest, inspect, validate, export, or profile.");
    }
}
