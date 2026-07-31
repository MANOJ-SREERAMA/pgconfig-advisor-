package com.pgadvisor.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pgadvisor.TestSupport;
import com.pgadvisor.model.ConfigProfile;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class YamlProfileLoaderTest {
    private final YamlProfileLoader loader = new YamlProfileLoader();

    @TempDir
    Path tempDir;

    @Test
    void loadsProfileFromYaml() throws Exception {
        Path path = tempDir.resolve("profile.yaml");
        Files.writeString(path, "name: demo\ndescription: Demo\nserverProfile:\n  totalMemoryMb: 8192\n  cpuCores: 4\n");
        ConfigProfile profile = loader.load(path);
        assertEquals("demo", profile.getName());
    }

    @Test
    void loadsNestedServerProfileValues() throws Exception {
        Path path = tempDir.resolve("profile.yaml");
        Files.writeString(path, "serverProfile:\n  expectedConnections: 42\n");
        ConfigProfile profile = loader.load(path);
        assertEquals(42, profile.getServerProfile().getExpectedConnections());
    }

    @Test
    void canSerializeProfileBackToYaml() throws Exception {
        String yaml = loader.write(new ConfigProfile("demo", "desc", TestSupport.profile(), TestSupport.currentConfig(java.util.Map.of())));
        assertTrue(yaml.contains("name: \"demo\""));
    }
}
