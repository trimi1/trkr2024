import config.ConfigContainer;
import config.ConfigReader;

import java.util.Optional;

public class Monitor {
    public static void main(String[] args) {
        Optional<ConfigContainer> configuration = ConfigReader.Build(args[0]);

        if (configuration.isEmpty()) {
            System.out.println("La configuration est vide.");
            return;
        }

        ConfigContainer config = configuration.get();
        System.out.println(config);
    }
}