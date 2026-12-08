package handler.task;

import Secutity.AES;
import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.builder.Builder;
import be.helmo.reseau.interfaces.IAnalyzer;
import config.ConfigReader;
import domain.ServicesStates;
import domain.State;
import domain.UtilsInfo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Arrays;
import java.util.Map;

public class DataTask implements Task {
    private final UtilsInfo utilsInfo;
    private final ConfigReader configReader;
    private final IAnalyzer analyzer;
    private final AES aes;
    private final String configFilePath;

    public DataTask(UtilsInfo unicastInfo, AES aes, String configFilePath) {
        this.utilsInfo = unicastInfo;
        this.configReader = ConfigReader.getInstance();
        this.analyzer = Analyzer.getInstance();
        this.aes = aes;
        this.configFilePath = configFilePath;
    }

    @Override
    public void execute() {
        try {
            try (Socket unicastSocket = new Socket(this.utilsInfo.address().getHostAddress(), this.utilsInfo.port());
                 OutputStream out = unicastSocket.getOutputStream();
                 InputStream in = unicastSocket.getInputStream()) {
                System.out.println("New Services received");
                this.configReader.getServicesId(this.configFilePath, this.utilsInfo.protocol().getLabel().substring(0, 4).toLowerCase()).ifPresent(serviceIds -> {
                    for (String serviceId : serviceIds) {
                        try {
                            byte[] encryptedMessage = this.aes.encrypt(Builder.buildStatusOf(serviceId));
                            System.out.println("Sending message : " + Builder.buildStatusOf(serviceId));
                            out.write(encryptedMessage);
                            out.flush();

                            byte[] encryptedResponse = new byte[128];
                            int bytesRead = in.read(encryptedResponse);
                            if (bytesRead != -1) {
                                String response = this.aes.decrypt(Arrays.copyOf(encryptedResponse, bytesRead));
                                System.out.println("Response : " + response);
                                Map<String, String> groups = this.analyzer.getGroups(response);
                                String id = groups.get("Id");
                                String state = groups.get("State");
                                ServicesStates.servicesStates.put(id, State.fromString(state).orElse(State.UNKNOWN));

                                System.out.println("Id : " + id + " State : " + state);
                            }
                        } catch (Exception e) {
                            System.out.println("Error processing serviceId " + serviceId + ": " + e.getMessage());
                        }
                    }

                    try {
                        out.close();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        unicastSocket.close();
                    } catch (IOException e) {
                        System.out.println("Error closing socket: " + e.getMessage());
                    }
                });
            } catch (IOException e) {
                System.out.println("Error connecting to source address: " + e.getMessage());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String readLine(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return null;
        }

        String BOM = "\uFEFF";
        if (line.startsWith(BOM)) {
            return line.substring(BOM.length());
        }

        return line;
    }
}