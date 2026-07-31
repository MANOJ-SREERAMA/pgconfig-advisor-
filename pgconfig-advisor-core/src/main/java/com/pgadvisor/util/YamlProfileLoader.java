package com.pgadvisor.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.pgadvisor.model.ConfigProfile;
import com.pgadvisor.model.CurrentPgConfig;
import java.io.IOException;
import java.nio.file.Path;

public class YamlProfileLoader {
    private final ObjectMapper mapper = new ObjectMapper(new YAMLFactory())
            .findAndRegisterModules()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ConfigProfile load(Path path) throws IOException {
        ConfigProfile profile = mapper.readValue(path.toFile(), ConfigProfile.class);
        if (profile.getCurrentConfig() == null) {
            profile.setCurrentConfig(CurrentPgConfig.empty(profile.getServerProfile().getPostgresVersion()));
        }
        return profile;
    }

    public String write(ConfigProfile profile) throws IOException {
        return mapper.writeValueAsString(profile);
    }
}
