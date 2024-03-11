import be.helmo.reseau.analyzer.Analyzer;
import client.UnicastHandler;
import config.ConfigBuilder;
import config.Configuration;
import domain.ServicesStates;
import domain.State;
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
        ServicesStates.servicesStates.put("http1", State.OK);

        if (optionalConfiguration.isEmpty()) {
            System.out.println("La configuration n'est pas correcte.");
            return;
        }
        var configuration = optionalConfiguration.get();
        var unicastHandler = new UnicastHandler(configuration.clientPort());
        Optional<String> result = Analyzer.getInstance().getRegex("LISTMON\r\n");
        System.out.println(result.get()+ " ici");
//        unicastHandler.handleListMon("LISTMON\r\n");
        unicastHandler.handleRequest("REQU,EST http1\r\n");
        unicastHandler.startListening();
        BlockingQueue<Task> tasks = new LinkedBlockingQueue<>();

        var worker = new Worker(tasks);
        new Thread(worker).start();

    }
}
