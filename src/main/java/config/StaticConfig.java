package config;

public record StaticConfig (
        String multicastAddress,
        int multicastPort,
        String multicastInterface,
        int clientPort,
        boolean tls,
        String aesKey
) {
}

