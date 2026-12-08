package domain;

import java.util.concurrent.ConcurrentHashMap;

public class ServicesStates {
    public static final ConcurrentHashMap<String, State> servicesStates = new ConcurrentHashMap<>();
}
