package com.document.mortgageprocess.controller;

import com.document.mortgageprocess.model.MortgageRecord;
import com.document.mortgageprocess.service.MortgageFileReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for mortgage file operations
 */
@RestController
@RequestMapping("/api/mortgage")
public class MortgageController {

    @Autowired
    private MortgageFileReader mortgageFileReader;

    /**
     * Read mortgage file and return all records
     *
     * @param filePath path to the mortgage file
     * @return List of mortgage records with metadata
     */
    @PostMapping("/read")
    public ResponseEntity<?> readMortgageFile(@RequestParam String filePath) {
        try {
            long startTime = System.currentTimeMillis();
            List<MortgageRecord> records = mortgageFileReader.readMortgageFile(filePath);
            long endTime = System.currentTimeMillis();

            Map<String, Object> response = new HashMap<>();
            response.put("totalRecords", records.size());
            response.put("processingTimeMs", (endTime - startTime));
            response.put("records", records);

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Read mortgage file with custom batch size and thread pool
     *
     * @param filePath       path to the mortgage file
     * @param batchSize      number of records per batch (default: 10000)
     * @param threadPoolSize number of threads to use (default: CPU count)
     * @return List of mortgage records with metadata
     */
    @PostMapping("/read-custom")
    public ResponseEntity<?> readMortgageFileCustom(
            @RequestParam String filePath,
            @RequestParam(defaultValue = "10000") int batchSize,
            @RequestParam(defaultValue = "4") int threadPoolSize) {
        try {
            long startTime = System.currentTimeMillis();
            List<MortgageRecord> records = mortgageFileReader.readMortgageFile(filePath, batchSize, threadPoolSize);
            long endTime = System.currentTimeMillis();

            Map<String, Object> response = new HashMap<>();
            response.put("totalRecords", records.size());
            response.put("processingTimeMs", (endTime - startTime));
            response.put("batchSize", batchSize);
            response.put("threadPoolSize", threadPoolSize);
            response.put("recordsPerSecond", (records.size() * 1000.0 / (endTime - startTime)));

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}

