import client.UnicastHandler;
import config.ConfigBuilder;
import config.Configuration;
import handler.multicast.MulticastHandler;
import handler.task.Task;
import handler.worker.Worker;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;


public class Monitor {
    public static void main(String[] args) throws IOException {

        Optional<Configuration> optionalConfiguration = ConfigBuilder.Build(args[0]);

        if (optionalConfiguration.isEmpty()) {
            System.out.println("La configuration n'est pas correcte.");
            return;
        }
        var configuration = optionalConfiguration.get();
//        var unicastHandler = new UnicastHandler(configuration.clientPort());
//       unicastHandler.handleNewMon("NEWMON http1!https://www.swilabus.com/!0!1500/r/n");
//        unicastHandler.startListening();
        BlockingQueue<Task> tasks = new LinkedBlockingQueue<>();
        var multicastHandler = new MulticastHandler(tasks, configuration.multicastAddress(), configuration.multicastPort(), configuration.multicastInterface());
        new Thread(multicastHandler).start();
        var worker = new Worker(tasks);
        new Thread(worker).start();

    }
}
