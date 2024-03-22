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

    public DataTask(UtilsInfo unicastInfo, AES aes) {
        this.utilsInfo = unicastInfo;
        this.configReader = ConfigReader.getInstance();
        this.analyzer = Analyzer.getInstance();
        this.aes = aes;
    }

//    @Override
//    public void execute() {
//        try {
//            try (Socket unicastSocket = new Socket(this.utilsInfo.address().getHostAddress(), this.utilsInfo.port());
//                 OutputStream out = unicastSocket.getOutputStream();
//                 InputStream in = unicastSocket.getInputStream()) {
//                this.configReader.getServicesId("src/main/resources/config.json", this.utilsInfo.protocol().getLabel().substring(0, 4).toLowerCase()).ifPresent(serviceIds -> {
//                    for (String serviceId : serviceIds) {
//                        try {
//                            byte[] encryptedMessage = this.aes.encrypt(Builder.buildStatusOf(serviceId));
//                            out.write(encryptedMessage);
//                            out.flush();
//
//                            byte[] encryptedResponse = new byte[128];
//                            int bytesRead = in.read(encryptedResponse);
//                            if (bytesRead != -1) {
//                                String response = this.aes.decrypt(encryptedResponse);
//                                System.out.println(response);
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            System.out.println("Error processing serviceId " + serviceId + ": " + e.getMessage());
//                        }
//                    }
//
//                    try {
//                        out.close();
//                    } catch (IOException e) {
//                        throw new RuntimeException(e);
//                    }
//                    try {
//                        unicastSocket.close();
//                    } catch (IOException e) {
//                        System.out.println("Error closing socket: " + e.getMessage());
//                    }
//                });
//            } catch (IOException e) {
//                System.out.println("Error connecting to source address: " + e.getMessage());
//            }
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
    public void execute() {
        try {
            try (Socket unicastSocket = new Socket(this.utilsInfo.address().getHostAddress(), this.utilsInfo.port());
                 OutputStream out = unicastSocket.getOutputStream();
                 InputStream in = unicastSocket.getInputStream()) {
                this.configReader.getServicesId("src/main/resources/config.json", this.utilsInfo.protocol().getLabel().substring(0, 4).toLowerCase()).ifPresent(serviceIds -> {
                    for (String serviceId : serviceIds) {
                        try {
                            byte[] encryptedMessage = this.aes.encrypt(Builder.buildStatusOf(serviceId));
                            out.write(encryptedMessage);
                            out.flush();

                            byte[] encryptedResponse = new byte[128];
                            int bytesRead = in.read(encryptedResponse);
                            if (bytesRead != -1) {
                                byte[] exactSizeResponse = Arrays.copyOf(encryptedResponse, bytesRead);
                                String response = this.aes.decrypt(exactSizeResponse);
                                System.out.println(response);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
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