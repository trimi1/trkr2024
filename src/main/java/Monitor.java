import be.helmo.reseau.analyzer.Analyzer;
import config.ConfigContainer;
import config.ConfigReader;

import java.util.Optional;


public class Monitor {
    public static void main(String[] args) {
        Optional<ConfigContainer> configContainer = ConfigReader.Build(args[0]);

//        if (configContainer.isEmpty()) {
//            System.out.println("La configuration n'est pas correcte.");
//            return;
//        }
    }
}
