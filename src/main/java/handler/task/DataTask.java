package handler.task;

import Secutity.AES;
import Secutity.IAES;
import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.builder.Builder;
import be.helmo.reseau.interfaces.IAnalyzer;
import config.ConfigReader;
import domain.ServicesStates;
import domain.State;
import domain.UtilsInfo;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DataTask implements Task {
    private final UtilsInfo utilsInfo;
    private final ConfigReader configReader;
    private final IAnalyzer analyzer;

    public DataTask(UtilsInfo unicastInfo) {
        this.utilsInfo = unicastInfo;
        this.configReader = ConfigReader.getInstance();
        this.analyzer = Analyzer.getInstance();
    }

    @Override
    public void execute() {
        try {
            String configPath = "src/main/resources/config.json";
            try(Socket unicastSocket = new Socket(this.utilsInfo.address().getHostAddress(), this.utilsInfo.port());
                 OutputStream out = unicastSocket.getOutputStream();
                 InputStream in = unicastSocket.getInputStream()) {
                ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    byteStream.write(buffer, 0, bytesRead);
                }
                byte[] messageBytes = byteStream.toByteArray();
                this.configReader.getServicesId(configPath, this.utilsInfo.protocol().getLabel().substring(0, 4).toLowerCase()).ifPresent(serviceIds -> {
                    for (String serviceId : serviceIds) {
                        try {
                            out.write(encryptMessage(Builder.buildStatusOf(serviceId),configPath));
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                        try {
                            out.flush();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                        try {
                            String response = decryptMessage(messageBytes, configPath);
                            Map<String, String> groups = this.analyzer.getGroups(response);
                            String id = groups.get("Id");
                            String state = groups.get("State");
                            ServicesStates.servicesStates.put(id, State.fromString(state).orElse(State.UNKNOWN));

                            System.out.println("Id : " + id + " State : " + state);

                        } catch (IOException e) {
                            System.out.println("Error reading response: " + e.getMessage());
                        } catch (Exception e) {
                            throw new RuntimeException(e);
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

    /*private String readLine(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return null;
        }

        String BOM = "\uFEFF";
        if (line.startsWith(BOM)) {
            return line.substring(BOM.length());
        }

        return line;
    }*/
    private byte[] encryptMessage(String messageSecret, String pithFale) throws Exception {
        IAES aes = new AES();
        byte[] key = Base64.getDecoder().decode(this.configReader.getAESKey(pithFale).get());
        SecretKey secretKey = new SecretKeySpec(key, "AES");
        byte[] associatedData = "ProtocolVersion1".getBytes(StandardCharsets.UTF_8);
        return aes.encrypt(messageSecret, secretKey, associatedData);
    }
    private String decryptMessage(byte[] messageSecret, String pithFale) throws Exception {
        IAES aes = new AES();
        byte[] key = Base64.getDecoder().decode(this.configReader.getAESKey(pithFale).get());
        SecretKey secretKey = new SecretKeySpec(key, "AES");
        byte[] associatedData = "ProtocolVersion1".getBytes(StandardCharsets.UTF_8);
        return aes.decrypt(messageSecret, secretKey, associatedData);
    }
}
