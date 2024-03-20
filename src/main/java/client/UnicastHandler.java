package client;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
import config.ConfigWriter;
import domain.ServicesStates;
import domain.State;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UnicastHandler {
    private ServerSocket serverSocket;
    private final Analyzer analyzer;
    private final String configFilePath = "src/main/resources/config.json";
    private final ConfigReader configReader;
    private final ExecutorService executorService;


    public UnicastHandler(int port) throws IOException {
        analyzer = Analyzer.getInstance();
        serverSocket = new ServerSocket(port);
        serverSocket.setReuseAddress(true);
        configReader = ConfigReader.getInstance();
        this.executorService = Executors.newCachedThreadPool();
    }

    public void startListening() {
        executorService.execute(this::listenForUnicastMessages);
    }

    private void listenForUnicastMessages() {
        while (true) {
            try {
                Socket client = serverSocket.accept();
                executorService.execute(() -> handleClient(client));
            } catch (IOException e) {
                System.out.println("Error accepting client connection: " + e.getMessage());
            }
        }
    }

    private void handleClient(Socket client) {
        try (BufferedReader fromClient = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter toClient = new PrintWriter(new OutputStreamWriter(client.getOutputStream()), true)) {
             String message = fromClient.readLine();
            if (message != null) {
                analyzeAndRespond(message, toClient);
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
        Map<String, String> result = analyzer.getGroups(message);
        if (result.containsKey("Type")) {
            switch (result.get("Type")) {
                case "NEWMON" -> handleNewMon(message, toClient);
                case "LISTMON" -> handleListMon(message, toClient);
                case "REQUEST" -> handleRequest(message, toClient);
            }
        }
    }


    public void handleNewMon(String message, PrintWriter toClient) {
        Map<String, String> groups = analyzer.getGroups(message);
        if (groups.isEmpty()) {
            return;
        }

        String aurl = groups.get("Aurl");
        Map<String, String> aurlGroups = analyzer.getGroups(aurl);
        String id = aurlGroups.get("Id");

        try {
            ConfigWriter.addAurl(configFilePath, id, aurl);
            String successMessage = "Service added successfully";
            String response = Builder.buildNewMonRespOk(successMessage);
            toClient.write(response);
            toClient.flush();
        } catch (IOException e) {
            String errorMessage = "Failed to add service";
            String response = Builder.buildNewMonRespErr(errorMessage);
            toClient.write(response);
            toClient.flush();
        }
    }

    public void handleListMon(String message, PrintWriter toClient) {
        System.out.println("Handling listmon");
        if (!message.matches(Analyzer.LISTMON_REGEX)) {
            return;
        }
        List<String> services = new ArrayList<>(ServicesStates.servicesStates.keySet());
        String servicesMessage = Builder.buildMon(services);
        toClient.write(servicesMessage);
        toClient.flush();
        System.out.println("Listmon response sent");
    }


    public void handleRequest(String message, PrintWriter toClient) {
        Map<String, String> groups = analyzer.getGroups(message);
        if (groups.isEmpty()) {
            return;
        }
        String id = groups.get("Id");
        if (ServicesStates.servicesStates.containsKey(id)) {
            State state = ServicesStates.servicesStates.get(id);
            String aurl = configReader.getValueForId(configFilePath, id).get();
            Map<String, String> aurlGroups = analyzer.getGroups(aurl);
            String url = aurlGroups.get("Url");
            toClient.write(Builder.buildRespond(id, url, state.getLabel()));
            toClient.flush();
        }

    }
}