package domain;

import java.util.Optional;

public enum State {
    OK("ok"), ALARM("alarm"), DOWN("down"), UNKNOWN("unknown");
    private final String label;

    State(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }

    public static Optional<State> fromString(String label) {
        for (State state : State.values()) {
            if (state.label.equals(label.toLowerCase())) {
                return Optional.of(state);
            }
        }
        return Optional.empty();
    }
}
