package client;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.builder.Builder;
import config.ConfigReader;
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
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
        Map<String, String> result = analyzer.getGroups(message);
        if (result.containsKey("Type")) {
            String typeValue = result.get("Type");
            switch (typeValue) {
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
        if (!message.matches(Analyzer.LISTMON_REGEX)) {
            return;
        }
        List<String> services = new ArrayList<>(ServicesStates.servicesStates.keySet());

        String servicesMessage = Builder.buildMon(services);

        toClient.write(servicesMessage);
        toClient.flush();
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
    private String decryptMessage(String message) throws KeyStoreException, NoSuchAlgorithmException, IOException, UnrecoverableKeyException, CertificateException {
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(new FileInputStream("keystoreFile"), "keystorePassword".toCharArray());

        KeyManagerFactory kmf = KeyManagerFactory.getInstance("X509");
        kmf.init(ks, "keystorePassword".toCharArray());

        TrustManagerFactory tmf = TrustManagerFactory.getInstance("X509");
        tmf.init(ks);

        SSLContext sc = SSLContext.getInstance("TLS");
        TrustManager[] trustManagers = tmf.getTrustManagers();
        sc.init(kmf.getKeyManagers(), trustManagers, null);

        SSLServerSocketFactory ssf = sc.getServerSocketFactory();
        SSLServerSocket s = (SSLServerSocket) ssf.createServerSocket(serverport);
        SSLSocket c = (SSLSocket) s.accept();
    }
}