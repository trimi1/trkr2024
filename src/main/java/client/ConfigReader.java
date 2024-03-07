package client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public class ConfigReader {
    public static Optional<String> readKey(String filePath, String key) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            JsonNode jsonNode = objectMapper.readTree(new File(filePath));
            if (jsonNode.has(key)) {
                return Optional.of(jsonNode.get(key).asText());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }
    public static List<String> readServices(String filePath) {
        ObjectMapper objectMapper = new ObjectMapper();
        List<String> keyList = new ArrayList<>();
        try {
            JsonNode jsonNode = objectMapper.readTree(new File(filePath));

            if (jsonNode.has("services")) {
                JsonNode servicesNode = jsonNode.get("services");
                Iterator<String> fieldNames = servicesNode.fieldNames();

                while (fieldNames.hasNext()) {
                    keyList.add(fieldNames.next());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return keyList;
    }
    public static Optional<String> readFieldValue(String filePath, String field, String key) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            JsonNode jsonNode = objectMapper.readTree(new File(filePath));

            if (jsonNode.has(field)) {
                JsonNode servicesNode = jsonNode.get(field);
                if (servicesNode.has(key)) {
                    return Optional.of(servicesNode.get(key).asText());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

}
