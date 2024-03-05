import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
import config.Configuration;

import java.util.Optional;

public class Monitor {
    public static void main(String[] args) {
        Optional<Configuration> configuration = ConfigReader.Build(args[0]);

        if (configuration.isEmpty()) {
            System.out.println("La configuration est vide.");
            return;
        }

        Configuration config = configuration.get();
        System.out.println(config);
    }
}