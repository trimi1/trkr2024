package handler.task;

import be.helmo.reseau.analyzer.Analyzer;
import be.helmo.reseau.builder.Builder;
import be.helmo.reseau.interfaces.IAnalyzer;
import config.ConfigReader;
import domain.ServicesStates;
import domain.State;
import domain.UtilsInfo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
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
            try (Socket unicastSocket = new Socket(this.utilsInfo.address().getHostAddress(), this.utilsInfo.port());
                 PrintWriter out = new PrintWriter(unicastSocket.getOutputStream(), true);
                 BufferedReader in = new BufferedReader(new InputStreamReader(unicastSocket.getInputStream(), StandardCharsets.UTF_8))) {
                this.configReader.getServicesId("src/main/resources/config.json", this.utilsInfo.protocol().getLabel().substring(0, 4).toLowerCase()).ifPresent(serviceIds -> {
                    for (String serviceId : serviceIds) {
                        out.write(Builder.buildStatusOf(serviceId));
                        out.flush();

                        try {
                            String response = this.readLine(in);
                            Map<String, String> groups = this.analyzer.getGroups(response);
                            String id = groups.get("Id");
                            String state = groups.get("State");
                            ServicesStates.servicesStates.put(id, State.fromString(state).orElse(State.UNKNOWN));

                            System.out.println("Id : " + id + " State : " + state);

                        } catch (IOException e) {
                            System.out.println("Error reading response: " + e.getMessage());
                        }
                    }

                    out.close();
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
