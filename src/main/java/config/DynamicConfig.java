package config;

import java.util.Map;

public class DynamicConfig {
    Map<String, Integer> protocolsDelay;
    Map<String, String> probes;

    public DynamicConfig(Map<String, Integer> protocolsDelay, Map<String, String> probes) {
        this.protocolsDelay = protocolsDelay;
        this.probes = probes;
    }
}
