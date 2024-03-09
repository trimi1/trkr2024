package domain;

import java.util.concurrent.ConcurrentHashMap;

public class ServicesStates {
    private static ConcurrentHashMap servicesStates;

    public static ConcurrentHashMap getServicesStates() {
        return servicesStates;
    }

    public static void setServicesStates(ConcurrentHashMap servicesStates) {
        ServicesStates.servicesStates = servicesStates;
    }
}
