package config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties({"protocolsDelay", "probes"})
public record Configuration(
        String multicastAddress,
        int multicastPort,
        String multicastInterface,
        int clientPort,
        boolean tls,
        String aesKey) {
}
