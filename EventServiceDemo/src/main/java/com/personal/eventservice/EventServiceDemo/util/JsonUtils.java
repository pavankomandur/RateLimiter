package com.personal.eventservice.EventServiceDemo.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;

public class JsonUtils {

    public static void main(String[] args) {
        try {
            // 1. Read the JSON file
            ObjectMapper objectMapper = new ObjectMapper();
            File file = new File("path/to/your/file.json");
            JsonNode rootNode = objectMapper.readTree(file);

            // 2. Modify the JsonNode
            if (rootNode.isObject()) {
                ObjectNode objectNode = (ObjectNode) rootNode;

                // Example: Update the "name" field
                objectNode.put("name", "Updated Name");

                // Example: Update the "age" field
                objectNode.put("age", 31);

                // Example: Add a new field
                objectNode.put("city", "New York");
            }

            // 3. Write the updated JsonNode back to the JSON file
            objectMapper.writeValue(file, rootNode);

            System.out.println("JSON file updated successfully.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}