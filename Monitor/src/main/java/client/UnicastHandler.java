package client;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
import config.ConfigWriter;
import domain.ServicesStates;
import domain.State;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UnicastHandler {
    //private final ServerSocket serverSocket;

    private final SSLServerSocket serverSocket;
    private final Analyzer analyzer;
    private final String configFilePath;
    private final ConfigReader configReader;
    private final ExecutorService executorService;


    public UnicastHandler(int port, String configFilePath) throws IOException {
        this.analyzer = Analyzer.getInstance();
        //this.serverSocket = new ServerSocket(port);
        this.serverSocket = (SSLServerSocket) SSLServerSocketFactory.getDefault().createServerSocket(port);
        this.configFilePath = configFilePath;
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
                this.executorService.execute(() ->
                        this.handleClient(client));
                System.out.println("Connexion client successful: ");
            } catch (IOException e) {
                System.out.println("Error accepting client connection: " + e.getMessage());
            }
        }
    }

    private void handleClient(Socket client) {
        try (InputStream inputStream = client.getInputStream(); OutputStream outputStream = client.getOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                String message = new String(buffer, 0, bytesRead).trim();
                System.out.print("message client recu "+message);
                this.analyzeAndRespond(message, new PrintWriter(new OutputStreamWriter(outputStream), true));
            }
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
            System.out.print("Rentrage : "+Builder.buildNewMonRespOk("Service added successfully"));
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
        if (ServicesStates.servicesStates.isEmpty()) {
            toClient.write("No services are being monitored at the moment.");
            toClient.flush();
        } else {
            toClient.write(Builder.buildMon(ServicesStates.servicesStates.keySet().stream().toList()));
            toClient.flush();
        }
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
                System.out.println(state.getLabel());
                toClient.write(Builder.buildRespond(id, aurlGroups.get("Url"), state.getLabel().toUpperCase()));
                toClient.flush();
            });
        }
    }
}