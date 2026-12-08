package domain;

import java.util.Optional;

public enum Protocol {
    HTTPS("https"),
    IMAP("imap"),
    SNMP("snmp");

    private final String label;

    Protocol(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }

    public static Optional<Protocol> fromString(String label) {
        for (Protocol protocol : Protocol.values()) {
            if (protocol.label.equals(label.toLowerCase())) {
                return Optional.of(protocol);
            }
        }
        return Optional.empty();
    }
}
