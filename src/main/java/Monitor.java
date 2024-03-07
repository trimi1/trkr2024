import client.UnicastHandler;
import config.ConfigBuilder;
import config.ConfigReader;
import config.Configuration;
import handler.task.ProbeTask;
import handler.task.Protocol;
import handler.task.Task;
import handler.task.UnicastInfo;
import handler.worker.Worker;

import java.io.IOException;
import java.net.InetAddress;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;


public class Monitor {
    public static void main(String[] args) throws IOException {
        Optional<Configuration> optionalConfiguration = ConfigBuilder.Build(args[0]);

        if (optionalConfiguration.isEmpty()) {
            System.out.println("La configuration n'est pas correcte.");
            return;
        }

        var configuration = optionalConfiguration.get();
        var unicastHandler = new UnicastHandler(configuration.clientPort());
        unicastHandler.startListening();
        BlockingQueue<Task> tasks = new LinkedBlockingQueue<>();

        var worker = new Worker(tasks);
        new Thread(worker).start();
    }
}
