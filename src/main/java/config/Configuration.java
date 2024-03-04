package config;

import java.util.List;
import java.util.Map;

public class Configuration {
    private String multicastAddress;
    private int multicastPort;
    private String multicastInterface;
    private int clientPort;
    private boolean tls;
    private String aesKey;
    private Map<String, Integer> protocolsDelay;
    private Map<String, List<String>> probes;
}
