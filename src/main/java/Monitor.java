import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
import config.Configuration;

import java.util.Optional;

public class Monitor {
    public static void main(String[] args) {
        Optional<Configuration> configuration = ConfigReader.Build(args[0]);
        System.out.println(configuration.isPresent() ? configuration.get().getProbes() : "");
    }
}