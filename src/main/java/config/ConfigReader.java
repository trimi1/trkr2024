package config;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

public class ConfigReader {
    public static Optional<Configuration> Build(String path) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            Configuration configuration = objectMapper.readValue(new File(path), Configuration.class);
            return Optional.ofNullable(configuration);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
