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
    private Map<String, String> probes;

    public Configuration() {
    }

    public String getMulticastAddress() {
        return this.multicastAddress;
    }

    public void setMulticastAddress(String multicastAddress) {
        this.multicastAddress = multicastAddress;
    }

    public int getMulticastPort() {
        return this.multicastPort;
    }

    public void setMulticastPort(int multicastPort) {
        this.multicastPort = multicastPort;
    }

    public String getMulticastInterface() {
        return this.multicastInterface;
    }

    public void setMulticastInterface(String multicastInterface) {
        this.multicastInterface = multicastInterface;
    }

    public int getClientPort() {
        return this.clientPort;
    }

    public void setClientPort(int clientPort) {
        this.clientPort = clientPort;
    }

    public boolean isTls() {
        return this.tls;
    }

    public void setTls(boolean tls) {
        this.tls = tls;
    }

    public String getAesKey() {
        return this.aesKey;
    }

    public void setAesKey(String aesKey) {
        this.aesKey = aesKey;
    }

    public Map<String, Integer> getProtocolsDelay() {
        return this.protocolsDelay;
    }

    public void setProtocolsDelay(Map<String, Integer> protocolsDelay) {
        this.protocolsDelay = protocolsDelay;
    }

    public Map<String, String> getProbes() {
        return this.probes;
    }

    public void setProbes(Map<String, String> probes) {
        this.probes = probes;
    }
}
