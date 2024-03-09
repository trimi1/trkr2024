package domain;

public enum State {
    OK("Ok"), ALARM("Alarm"), DOWN("Down"), UNKNOWN("Unknown");
    private final String label;

    State(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }
}
