package handler.task;

import Secutity.AES;
import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
import domain.Service;
import domain.UtilsInfo;

import java.io.OutputStream;
import java.net.Socket;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProbeTask implements Task {
    private final UtilsInfo utilsInfo;
    private final ConfigReader configReader;
    private final AES aes;
    private final String configFilePath;

    public ProbeTask(UtilsInfo utilsInfo, AES aes, String configFilePath) {
        this.utilsInfo = utilsInfo;
        this.configReader = ConfigReader.getInstance();
        this.aes = aes;
        this.configFilePath = configFilePath;
    }

    @Override
    public void execute() {
        String protocol = this.utilsInfo.protocol().getLabel().substring(0, 4).toLowerCase();

        Optional<List<Service>> services = this.configReader.getServicesForProtocol(this.configFilePath, protocol);
        services.ifPresent(this::processServices);
    }

    private void processServices(List<Service> services) {
        String protocol = this.utilsInfo.protocol().getLabel().substring(0, 4).toLowerCase();
        String message = Builder.buildSetup(this.configReader.getDelayForProtocol(this.configFilePath, protocol).get(), services.stream().map(Service::aurl).collect(Collectors.toList()));
        try (Socket unicastSocket = new Socket(this.utilsInfo.address().getHostAddress(), this.utilsInfo.port());
             OutputStream out = unicastSocket.getOutputStream()) {
            byte[] encryptedMessage = this.aes.encrypt(message);
            out.write(encryptedMessage);
            out.flush();
        } catch (Exception e) {
            System.out.println("Error processing services: " + e.getMessage());
        }
    }
}