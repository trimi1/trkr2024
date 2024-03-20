package handler.task;

import Secutity.AES;
import Secutity.IAES;
import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
import domain.Service;
import domain.UtilsInfo;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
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
    public void execute() {
        try {
            String configPath = "src/main/resources/config.json";
            String protocol = this.utilsInfo.protocol().getLabel().substring(0, 4).toLowerCase();

            try (Socket unicastSocket = new Socket(this.utilsInfo.address().getHostAddress(), this.utilsInfo.port());
                 OutputStream out = unicastSocket.getOutputStream()) {
                System.out.println("ProbeMessage received");
                System.out.println("Sending setup message to " + this.utilsInfo.address().getHostAddress() + ":" + this.utilsInfo.port());
                this.configReader.getServicesForProtocol(configPath, protocol).ifPresent(services -> {
                    try {
                        out.write(encryptMessage(Builder.buildSetup(this.configReader.getDelayForProtocol(configPath, protocol).get(), services.stream()
                                .map(Service::aurl)
                                .collect(Collectors.toList())), configPath));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        out.flush();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        out.close();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        unicastSocket.close();
                    } catch (IOException e) {
                        System.out.println("Error closing socket: " + e.getMessage());;
                    }
                });
            } catch (IOException e) {
                System.out.println("Error connecting to source address: " + e.getMessage());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    private byte[] encryptMessage(String messageSecret, String pithFale) throws Exception {
        IAES aes = new AES();
        byte[] key = Base64.getDecoder().decode(this.configReader.getAESKey(pithFale).get());
        SecretKey secretKey = new SecretKeySpec(key, "AES");
        byte[] associatedData = "ProtocolVersion1".getBytes(StandardCharsets.UTF_8);
        return aes.encrypt(messageSecret, secretKey, associatedData);
    }
}
