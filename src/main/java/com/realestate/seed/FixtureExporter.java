package com.realestate.seed;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for exporting fixture data to JSON
 */
@Component
@Slf4j
public class FixtureExporter {

    private final ObjectMapper objectMapper;

    public FixtureExporter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Export fixtures to JSON file
     *
     * @param fixtures Map of entity name to list of entities
     * @param outputPath Path to output file
     */
    public void exportToJson(Map<String, List<?>> fixtures, String outputPath) {
        try {
            File outputFile = new File(outputPath);
            outputFile.getParentFile().mkdirs();

            objectMapper.writeValue(outputFile, fixtures);

            log.info("✅ Fixtures exported successfully to: {}", outputFile.getAbsolutePath());
        } catch (Exception e) {
            log.error("❌ Failed to export fixtures to JSON", e);
            throw new RuntimeException("Failed to export fixtures", e);
        }
    }

    /**
     * Export single entity type to JSON
     */
    public <T> void exportEntityToJson(String entityName, List<T> entities, String outputPath) {
        Map<String, List<?>> fixtures = new HashMap<>();
        fixtures.put(entityName, entities);
        exportToJson(fixtures, outputPath);
    }

    /**
     * Create fixture map from multiple entity lists
     */
    public Map<String, List<?>> createFixtureMap() {
        return new HashMap<>();
    }
}