package config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import domain.Service;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ConfigReader {
    private static ConfigReader instance;

    private ConfigReader() {
    }

    public static ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }

        return instance;
    }

    private JsonNode readJsonFile(String filePath) throws IOException {
        return new ObjectMapper().readTree(new File(filePath));
    }

    private Optional<JsonNode> getNode(String filePath, String nodeName) {
        try {
            JsonNode jsonNode = this.readJsonFile(filePath);
            if (jsonNode.has(nodeName)) {
                return Optional.of(jsonNode.get(nodeName));
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return Optional.empty();
    }

    public Optional<String> getValueForId(String filePath, String key) {
        try {
            JsonNode jsonNode = this.readJsonFile(filePath);

            if (jsonNode.has("probes")) {
                JsonNode probesNode = jsonNode.get("probes");

                if (probesNode.has(key)) {
                    return Optional.of(probesNode.get(key).asText());
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return Optional.empty();
    }
    public Optional<String> getAESKey(String filePath) {
        try {
            JsonNode jsonNode = this.readJsonFile(filePath);

            if (jsonNode.has("aesKey")) {
                return Optional.of(jsonNode.get("aesKey").asText());
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return Optional.empty();
    }


    public Optional<List<Service>> getServices(String filePath) {
        return this.getNode(filePath, "probes").map(probesNode ->
                StreamSupport.stream(Spliterators.spliteratorUnknownSize(probesNode.fields(), Spliterator.ORDERED), false)
                        .map(field -> new Service(field.getKey(), field.getValue().asText()))
                        .collect(Collectors.toList())
        );
    }

    public Optional<List<Service>> getServicesForProtocol(String filePath, String protocol) {
        return this.getNode(filePath, "probes").map(probesNode ->
                StreamSupport.stream(Spliterators.spliteratorUnknownSize(probesNode.fields(), Spliterator.ORDERED), false)
                        .filter(field -> field.getKey().contains(protocol))
                        .map(field -> new Service(field.getKey(), field.getValue().asText()))
                        .collect(Collectors.toList())
        );
    }
    public Optional<List<String>> getServicesId(String filePath, String protocol) {
        return this.getNode(filePath, "probes").map(probesNode ->
                StreamSupport.stream(Spliterators.spliteratorUnknownSize(probesNode.fields(), Spliterator.ORDERED), false)
                        .filter(field -> field.getKey().contains(protocol))
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList())
        );
    }

    public Optional<Integer> getDelayForProtocol(String filePath, String protocol) {
        return this.getNode(filePath, "protocolsDelay").flatMap(protocolsDelayNode ->
                StreamSupport.stream(Spliterators.spliteratorUnknownSize(protocolsDelayNode.fields(), Spliterator.ORDERED), false)
                        .filter(field -> field.getKey().contains(protocol))
                        .map(Map.Entry::getValue)
                        .map(JsonNode::asText)
                        .map(Integer::parseInt)
                        .findFirst()
        );
    }
}