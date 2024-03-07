package config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import handler.task.Service;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ConfigReader {
    private final String filePath;

    public ConfigReader(String filePath) {
        this.filePath = filePath;
    }

    private Optional<JsonNode> readJsonFile() {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return Optional.of(objectMapper.readTree(new File(filePath)));
        } catch (IOException e) {
            System.out.println(e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<List<Service>> getServicesForProtocol(String protocol) {
        return readJsonFile().map(jsonNode -> {
            if (jsonNode.has("probes")) {
                JsonNode probesNode = jsonNode.get("probes");
                return StreamSupport.stream(Spliterators.spliteratorUnknownSize(probesNode.fields(), Spliterator.ORDERED), false)
                        .filter(field -> field.getKey().contains(protocol))
                        .map(field -> new Service(field.getKey(), field.getValue().asText()))
                        .collect(Collectors.toList());
            }
            return new ArrayList<>();
        });
    }

    public Optional<String> printDelayForProtocol(String protocol) {
        return readJsonFile().map(jsonNode -> {
            if (jsonNode.has("protocolsDelay")) {
                JsonNode protocolsDelayNode = jsonNode.get("protocolsDelay");
                return StreamSupport.stream(Spliterators.spliteratorUnknownSize(protocolsDelayNode.fields(), Spliterator.ORDERED), false)
                        .filter(field -> field.getKey().contains(protocol))
                        .map(Map.Entry::getValue)
                        .map(JsonNode::asText)
                        .findFirst()
                        .orElse(String.valueOf(120));
            }
            return String.valueOf(120);
        });
    }
}