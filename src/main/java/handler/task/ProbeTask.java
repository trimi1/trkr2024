package handler.task;

import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
import domain.Service;
import domain.UtilsInfo;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Optional;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class ProbeTask implements Task {
    private final UtilsInfo utilsInfo;
    private final ConfigReader configReader;

    public ProbeTask(UtilsInfo utilsInfo) {
        this.utilsInfo = utilsInfo;
        this.configReader = ConfigReader.getInstance();
    }

    @Override
    public void execute(Lock lock) {
        lock.lock();
        System.out.println("ProbeTask locked");
        try {
            String configPath = "src/main/resources/config.json";
            String protocol = this.utilsInfo.protocol().getLabel().substring(0, 4).toLowerCase();

            try (Socket unicastSocket = new Socket(this.utilsInfo.address().getHostAddress(), this.utilsInfo.port());
                 PrintWriter out = new PrintWriter(unicastSocket.getOutputStream(), true)) {
                this.configReader.getServicesForProtocol(configPath, protocol).ifPresent(services -> {
                    out.write(Builder.buildSetup(this.configReader.getDelayForProtocol(configPath, protocol).get(), services.stream()
                            .map(Service::aurl)
                            .collect(Collectors.toList())));
                    out.flush();

                    out.close();
                    try {
                        unicastSocket.close();
                    } catch (IOException e) {
                        System.out.println("Error closing socket: " + e.getMessage());;
                    }
                });
            } catch (IOException e) {
                System.out.println("Error connecting to source address: " + e.getMessage());
            }
        } finally {
            lock.unlock();
            System.out.println("ProbeTask unlocked");
        }
    }
}
