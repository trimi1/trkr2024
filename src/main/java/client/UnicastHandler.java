package client;


import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
import domain.Service;
import domain.ServicesStates;
import domain.State;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UnicastHandler {
    private ServerSocket serverSocket;
    private final Analyzer analyzer;
    private final String configFilePath = "src/main/resources/config.json";
    private final ConfigReader configReader;

    public UnicastHandler(int port) throws IOException {

        analyzer = Analyzer.getInstance();
        serverSocket = new ServerSocket(port);
        serverSocket.setReuseAddress(true);
        configReader = ConfigReader.getInstance();
    }

    public void startListening() {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.submit(this::listenForUnicastMessages);
    }

    private void listenForUnicastMessages() {
        while (true) {
            try {
                Socket client = serverSocket.accept();
                handleClient(client);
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
                System.out.println(message);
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
        Optional<String> result = analyzer.getRegex(message);

//        switch (result) {
//            case 0:
//                //Réception d'un message d'ajout d'un service
//                handleNewMon(message);
//                break;
//            case 2:
//                //Réception d'un message pour lister les services actuellements monitorés
//                handleListMon(message);
//                break;
//            case 4:
//                //Réception d'un message pour demander l'état d'un service
//                handleRequest(message);
//                break;
//            case null:
//                break;
//        }
    }

    public void handleRequest(String message) {
        if (!message.matches(Analyzer.REQUEST_REGEX)) {
            return;
        }

        Pattern pattern = Pattern.compile(Analyzer.REQUEST_REGEX);
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            String id = matcher.group("Id");

            Optional<String> aurl = configReader.getValueForKey(configFilePath, id);
            System.out.println("id " + id);
            if (aurl.isPresent()) {
                String url = extractUrlFromAurl(aurl.get());

                if (ServicesStates.servicesStates.containsKey(id)) {
                    State state = ServicesStates.servicesStates.get(id);
//                    System.out.println(Builder.buildRespond(id, url, state.getLabel()));
//                    toClient.write(Builder.buildRespond(id, url, state.getLabel()));
//                    toClient.flush();
                }
            }
        }
    }

    private String extractUrlFromAurl(String aurl) {
        Pattern pattern = Pattern.compile(Analyzer.AUGMENTED_URL_REGEX);
        Matcher matcher = pattern.matcher(aurl);
        return matcher.find() ? matcher.group("Url") : "";
    }

    public void handleListMon(String message) {
        if (!message.matches(Analyzer.LISTMON_REGEX)) {
            return;
        }
        List<String> services = new ArrayList<>(ServicesStates.servicesStates.keySet());

        String servicesMessage = Builder.buildMon(services);
//        System.out.println("LISTMON "+servicesMessage);
//        toClient.write(servicesMessage);
//        toClient.flush();
    }


    private void handleNewMon(String message) {
        if (!message.matches(Analyzer.NEWMON_REGEX)) {
            return;
        }
        Pattern pattern = Pattern.compile(Analyzer.NEWMON_REGEX);
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            String aurl = matcher.group("Aurl");
            Pattern pattern1 = Pattern.compile(Analyzer.AUGMENTED_URL_REGEX);
            Matcher matcher1 = pattern1.matcher(aurl);
            if (matcher1.find()) {
                String id = matcher1.group("Id");
                ConfigWriter.addAurl(configFilePath, id, aurl);
            }
        }
    }
}
