<<<<<<< HEAD
import Client.UnicastHandler;
=======
>>>>>>> a76901b88d17b3e080097f97fc334d2560538119
import config.ConfigContainer;
import config.ConfigReader;
import handler.multicast.MulticastHandler;
import handler.task.Task;
import handler.worker.Worker;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;


public class Monitor {
    public static void main(String[] args) throws IOException {
<<<<<<< HEAD
        Optional<ConfigContainer> configContainer = ConfigReader.Build(args[0]);
        UnicastHandler unicastHandler = new UnicastHandler(12);
        unicastHandler.startListening();
//        if (configContainer.isEmpty()) {
//            System.out.println("La configuration n'est pas correcte.");
//            return;
//        }
=======
        Optional<ConfigContainer> optionalConfigContainer = ConfigReader.Build(args[0]);

        if (optionalConfigContainer.isEmpty()) {
            System.out.println("La configuration n'est pas correcte.");
            return;
        }

        var configContainer = optionalConfigContainer.get();
        var staticConfig = configContainer.getStaticConfig();
        var dynamicConfig = configContainer.getDynamicConfig();

        BlockingDeque<Task> tasks = new LinkedBlockingDeque<>();
        var worker = new Worker(tasks);
        new Thread(worker).start();
>>>>>>> a76901b88d17b3e080097f97fc334d2560538119
    }
}
