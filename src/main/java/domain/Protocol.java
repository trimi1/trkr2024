package domain;

public enum Protocol {
    HTTPS("Https"),
    SNMP("Snmp");

    private final String label;

    Protocol(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }
}
