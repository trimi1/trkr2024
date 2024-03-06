package config;

import java.util.Map;

public class ConfigContainer {
    private final StaticConfig staticConfig;
    private DynamicConfig dynamicConfig;

    public ConfigContainer(StaticConfig staticConfig, DynamicConfig dynamicConfig) {
        this.staticConfig = staticConfig;
        this.dynamicConfig = dynamicConfig;
    }

    public StaticConfig getStaticConfig() {
        return this.staticConfig;
    }

    public DynamicConfig getDynamicConfig() {
        return this.dynamicConfig;
    }

    public void setDynamicConfig(DynamicConfig dynamicConfig) {
        this.dynamicConfig = dynamicConfig;
    }

    public record StaticConfig (
            String multicastAddress,
            int multicastPort,
            String multicastInterface,
            int clientPort,
            boolean tls,
            String aesKey
    ) {
    }

    public static class DynamicConfig {
        Map<String, Integer> protocolsDelay;
        Map<String, String> probes;

        public DynamicConfig(Map<String, Integer> protocolsDelay, Map<String, String> probes) {
            this.protocolsDelay = protocolsDelay;
            this.probes = probes;
        }
    }
}
