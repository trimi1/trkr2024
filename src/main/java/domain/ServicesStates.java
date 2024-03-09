package domain;

import java.util.concurrent.ConcurrentHashMap;

public class ServicesStates {
    private static final ConcurrentHashMap<String, State> servicesStates = new ConcurrentHashMap<>();
}
