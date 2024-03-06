package config;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class ConfigReader {
    public static Optional<ConfigContainer> Build(String path) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            DefaultConfiguration defaultConfiguration = objectMapper.readValue(new File(path), DefaultConfiguration.class);
            ConfigContainer configContainer = getInstanceFromDefaultConfig(defaultConfiguration);
            return Optional.of(configContainer);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static ConfigContainer getInstanceFromDefaultConfig(DefaultConfiguration defaultConfiguration) {
        return new ConfigContainer(
                new ConfigContainer.StaticConfig(
                        defaultConfiguration.multicastAddress(),
                        defaultConfiguration.multicastPort(),
                        defaultConfiguration.multicastInterface(),
                        defaultConfiguration.clientPort(),
                        defaultConfiguration.tls(),
                        defaultConfiguration.aesKey()),
                new ConfigContainer.DynamicConfig(
                        defaultConfiguration.protocolsDelay(),
                        defaultConfiguration.probes()));
    }

    private record DefaultConfiguration(
            String multicastAddress,
            int multicastPort,
            String multicastInterface,
            int clientPort,
            boolean tls,
            String aesKey,
            Map<String, Integer> protocolsDelay,
            Map<String, String> probes
    ) {
    }
}
