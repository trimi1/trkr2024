
import Client.UnicastHandler;
import config.ConfigContainer;
import config.ConfigReader;
import handler.multicast.MulticastHandler;
import handler.task.Task;
import handler.worker.Worker;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.LinkedBlockingQueue;


public class Monitor {
    public static void main(String[] args) throws IOException {

        Optional<ConfigContainer> optionalConfigContainer = ConfigReader.Build(args[0]);

        if (optionalConfigContainer.isEmpty()) {
            System.out.println("La configuration n'est pas correcte.");
            return;
        }

        var configContainer = optionalConfigContainer.get();
        var staticConfig = configContainer.getStaticConfig();
        var dynamicConfig = configContainer.getDynamicConfig();
        var unicastHandler = new UnicastHandler(staticConfig.clientPort());

        unicastHandler.startListening();
        BlockingQueue<Task> tasks = new LinkedBlockingQueue<>();

        var worker = new Worker(tasks);
        new Thread(worker).start();

    }
}
