package handler;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.builder.Builder;
import be.helmo.reseau.interfaces.IAnalyzer;
import config.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import security.AES;
import security.IAES;
import serviceManagement.ServiceStates;
import serviceManagement.Services;
import serviceManagement.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UnicastHandler implements Runnable {
    private static final Logger LOGGER = LoggerFactory.getLogger(UnicastHandler.class);
    private final ServerSocket socket;
    private final Configuration config;

    public UnicastHandler(int unicastPort, Configuration config) throws IOException {
        this.socket = new ServerSocket(unicastPort);
        this.config = config;
        startThread();
    }


    public void run() {
        while (true) {
            try(Socket monitorDaemonSocket = socket.accept();
                InputStream inputStream = monitorDaemonSocket.getInputStream();
                OutputStream outputStream = monitorDaemonSocket.getOutputStream()) {
                processIncomingMessages(inputStream, outputStream);
            } catch (Exception e) {
                LOGGER.error("Error in UnicastHandler", e);
            }
        }
    }
    private void processIncomingMessages(InputStream inputStream, OutputStream outputStream) throws Exception {
        while (true) {
            byte[] messageBytes = readMessage(inputStream);
            if (messageBytes == null) {
                break;
            }
            analyzeAndRespondToMessage(messageBytes, outputStream);
        }
    }
    private void handleMessageType(Map<String, String> groups, OutputStream outputStream) throws Exception {
        String messageType = groups.get("Type");
        switch (messageType) {
            case "SETUP":
                handleSetupMessage(groups);
                break;
            case "STATUSOF":
                handleStatusOfMessage(groups, outputStream);
                break;
            default:
                LOGGER.warn("Unknown message type: " + messageType);
                break;
        }
    }
    private void handleSetupMessage(Map<String, String> groups) {
        LOGGER.info("Setup message received");
        int frequency = Integer.parseInt(groups.get("Frequency"));
        Services.setFrequency(frequency);
        String aurlgroup = groups.get("Aurls");
        ajoutAurlService(aurlgroup);
    }
    private void handleStatusOfMessage(Map<String, String> groups, OutputStream outputStream) throws Exception {
        LOGGER.info("StatusOf message received");
        String id = groups.get("Id");
        sendStatusRespond(id, Services.getService(id).getState(), outputStream);
    }
    private void analyzeAndRespondToMessage(byte[] messageBytes, OutputStream outputStream) throws Exception {
        String messageSecret = decryptMesssage(messageBytes);
        Map<String, String> groups = Analyzer.getInstance().getGroups(messageSecret);
        if (!groups.isEmpty()) {
            handleMessageType(groups, outputStream);
        }
    }
    private byte[] readMessage(InputStream inputStream) throws IOException {
        byte[] buffer = new byte[1024];
        int bytesRead = inputStream.read(buffer);
        if (bytesRead == -1) {
            return null;
        }
        byte[] messageBytes = new byte[bytesRead];
        System.arraycopy(buffer, 0, messageBytes, 0, bytesRead);
        return messageBytes;
    }
//    private void analyzeMessage(byte[] buffer, OutputStream outputStream) throws Exception {
//        IAnalyzer analyzer = Analyzer.getInstance();
//        String messageSecret = decryptMesssage(buffer);
//        Map<String, String> groups = analyzer.getGroups(messageSecret);
//        if (!groups.isEmpty()) {
//            if (groups.get("Type").equals("SETUP")) {
//                System.out.println("Setup message received");
//                int frequency = Integer.parseInt(groups.get("Frequency"));
//                Services.setFrequency(frequency);
//                String aurlgroup = groups.get("Aurls");
//                ajoutAurlService(aurlgroup);
//            } else if (groups.get("Type").equals("STATUSOF")) {
//                System.out.println("StatusOf message received");
//                String id = groups.get("Id");
//                sendStatusRespond(id, Services.getService(id).getState(), outputStream);
//            }
//        }
//    }
    private void ajoutAurlService(String aurl) {
        Pattern pattern = Pattern.compile(Analyzer.AUGMENTED_URL_REGEX);
        Matcher matcher = pattern.matcher(aurl);
        while (matcher.find()) {
            String url = matcher.group("Url");
            String id = matcher.group("Id");
            int min = Integer.parseInt(matcher.group("Min"));
            int max = Integer.parseInt(matcher.group("Max"));
            System.out.println();
            if(!Services.containsService(id)) {
                Services.addService(id, new Service(url,id,min,max));
                System.out.println("**UnicastReceiver - SERVICE ADDED : " + "id : " + id + " url : " + url + " min : " + min + " max : " + max);
            }
        }
    }
    private void sendStatusRespond(String id, ServiceStates states, OutputStream outputStream) throws Exception {
        String message = Builder.buildStatus(id, states.toString());
        System.out.println("Message secret Status envoyé: " + message);
        byte[] messageSecret = encryptMessage(message);
        System.out.println("Message secret Status envoyé: " + new String(messageSecret, StandardCharsets.UTF_8));
        outputStream.write(messageSecret);
        outputStream.flush();
    }
    private byte[] encryptMessage(String messageSecret) throws Exception {
        IAES aes = new AES();
        byte[] key = Base64.getDecoder().decode(config.aesKey());
        SecretKey secretKey = new SecretKeySpec(key, "AES");
        byte[] associatedData = "ProtocolVersion1".getBytes(StandardCharsets.UTF_8);
        return aes.encrypt(messageSecret, secretKey, associatedData);
    }
    private String decryptMesssage(byte[] messageSecret) throws Exception {
        IAES aes = new AES();
        byte[] key = Base64.getDecoder().decode(config.aesKey());
        SecretKey secretKey = new SecretKeySpec(key, "AES");
        byte[] associatedData = "ProtocolVersion1".getBytes(StandardCharsets.UTF_8);
        return aes.decrypt(messageSecret, secretKey, associatedData);
    }

    public void startThread() {
        (new Thread(this)).start();
    }
}
