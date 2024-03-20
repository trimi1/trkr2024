package client;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
import config.ConfigWriter;
import domain.ServicesStates;
import domain.State;

import javax.net.ssl.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UnicastHandler {
    /*private final ServerSocket serverSocket;*/
    private final SSLServerSocket serverSocket;
    private final Analyzer analyzer;
    private final String configFilePath = "src/main/resources/config.json";
    private final ConfigReader configReader;
    private final ExecutorService executorService;


    public UnicastHandler(int port) throws IOException {
        this.analyzer = Analyzer.getInstance();
        /*this.serverSocket = new ServerSocket(port);*/
        this.serverSocket = (SSLServerSocket) SSLServerSocketFactory.getDefault().createServerSocket(port);
        this.serverSocket.setReuseAddress(true);
        this.configReader = ConfigReader.getInstance();
        this.executorService = Executors.newCachedThreadPool();
    }

    public void startListening() {
        this.executorService.execute(this::listenForUnicastMessages);
    }

    private void listenForUnicastMessages() {
        while (true) {
            try {
                Socket client = this.serverSocket.accept();
                /*this.executorService.execute(() -> */
                handleClient(client)/*)*/;
            } catch (IOException e) {
                System.out.println("Error accepting client connection: " + e.getMessage());
            }
        }
    }

    private void handleClient(Socket client) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {
            var x = this.readLine(in);
            System.out.println(x);
//                InputStream inputStream = client.getInputStream();
//             OutputStream outputStream = client.getOutputStream()) {
//            byte[] buffer = new byte[1024];
//            int bytesRead;
//            while ((bytesRead = inputStream.read(buffer)) != -1) {
//                String message = new String(buffer, 0, bytesRead);
//                System.out.println("**UnicastHandler - MESSAGE RECEIVED : " + message);
//                analyzeAndRespond(message, new PrintWriter(new OutputStreamWriter(outputStream), true));
        } catch (IOException e) {
            System.out.println("Error handling client: " + e.getMessage());
        } finally {
            try {
                client.close();
            } catch (IOException e) {
                System.out.println("Error closing client: " + e.getMessage());
            }
        }
    }

    private void analyzeAndRespond(String message, PrintWriter toClient) {
        Map<String, String> result = this.analyzer.getGroups(message);
        if (result.containsKey("Type")) {
            switch (result.get("Type")) {
                case "NEWMON" -> handleNewMon(message, toClient);
                case "LISTMON" -> handleListMon(message, toClient);
                case "REQUEST" -> handleRequest(message, toClient);
            }
        }
    }


    private void handleNewMon(String message, PrintWriter toClient) {
        Map<String, String> groups = this.analyzer.getGroups(message);
        if (groups.isEmpty()) {
            return;
        }

        String aurl = groups.get("Aurl");
        Map<String, String> aurlGroups = this.analyzer.getGroups(aurl);

        try {
            ConfigWriter.addAurl(this.configFilePath, aurlGroups.get("Id"), aurl);
            toClient.write(Builder.buildNewMonRespOk("Service added successfully"));
            toClient.flush();
        } catch (IOException e) {
            toClient.write(Builder.buildNewMonRespErr("Failed to add service"));
            toClient.flush();
        }
    }

    private void handleListMon(String message, PrintWriter toClient) {
        if (!message.matches(Analyzer.LISTMON_REGEX)) {
            return;
        }

        toClient.write(Builder.buildMon(ServicesStates.servicesStates.keySet().stream().toList()));
        toClient.flush();
    }


    private void handleRequest(String message, PrintWriter toClient) {
        Map<String, String> groups = analyzer.getGroups(message);
        if (groups.isEmpty()) {
            return;
        }
        String id = groups.get("Id");
        if (ServicesStates.servicesStates.containsKey(id)) {
            State state = ServicesStates.servicesStates.get(id);
            this.configReader.getValueForId(this.configFilePath, id).ifPresent(aurl -> {
                Map<String, String> aurlGroups = this.analyzer.getGroups(aurl);
                toClient.write(Builder.buildRespond(id, aurlGroups.get("Url"), state.getLabel()));
                toClient.flush();
            });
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