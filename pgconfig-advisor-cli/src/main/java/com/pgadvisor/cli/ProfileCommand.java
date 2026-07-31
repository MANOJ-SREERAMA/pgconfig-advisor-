package com.pgadvisor.cli;

import com.pgadvisor.model.ConfigProfile;
import com.pgadvisor.util.ConfigurationPresets;
import java.util.Map;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(name = "profile", description = "List built-in sample profiles or print one preset")
public class ProfileCommand implements Callable<Integer> {
    @Parameters(index = "0", arity = "0..1", description = "Optional preset name")
    String presetName;

    @Override
    public Integer call() {
        if (presetName == null) {
            for (Map.Entry<String, ConfigProfile> entry : ConfigurationPresets.presets().entrySet()) {
                System.out.println(entry.getKey() + " - " + entry.getValue().getDescription());
            }
            return 0;
        }
        ConfigProfile profile = ConfigurationPresets.get(presetName);
        if (profile == null) {
            throw new IllegalArgumentException("Unknown preset: " + presetName);
        }
        System.out.println(profile.getName() + ": " + profile.getDescription());
        return 0;
    }
}
