import Client.UnicastHandler;
import config.ConfigContainer;
import config.ConfigReader;

import java.io.IOException;
import java.util.Optional;


public class Monitor {
    public static void main(String[] args) throws IOException {
        Optional<ConfigContainer> configContainer = ConfigReader.Build(args[0]);
        UnicastHandler unicastHandler = new UnicastHandler(12);
        unicastHandler.startListening();
//        if (configContainer.isEmpty()) {
//            System.out.println("La configuration n'est pas correcte.");
//            return;
//        }
    }
}
