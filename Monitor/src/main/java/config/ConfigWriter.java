package config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;

public class ConfigWriter {
    public static void addAurl(String filePath, String id, String aurl) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            JsonNode jsonNode = objectMapper.readTree(new File(filePath));
            ((ObjectNode) jsonNode.get("probes")).put(id, aurl);
            objectMapper.writeValue(new File(filePath), jsonNode);
        } catch (IOException e) {
            throw new IOException(e.getMessage());
        }
    }

    public static void clearAurls(String filePath) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            JsonNode jsonNode = objectMapper.readTree(new File(filePath));
            ((ObjectNode) jsonNode.get("probes")).removeAll();
            objectMapper.writeValue(new File(filePath), jsonNode);
        } catch (IOException e) {
            throw new IOException(e.getMessage());
        }
    }
}
