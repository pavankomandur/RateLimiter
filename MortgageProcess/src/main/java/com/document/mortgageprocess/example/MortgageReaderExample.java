package com.document.mortgageprocess.example;

import com.document.mortgageprocess.model.MortgageRecord;
import com.document.mortgageprocess.service.MortgageFileReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Example usage of MortgageFileReader
 * This can be enabled by uncommenting @Component annotation if you want to run examples on startup
 */
//@Component
public class MortgageReaderExample implements CommandLineRunner {

    @Autowired
    private MortgageFileReader mortgageFileReader;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Mortgage File Reader Examples ===\n");

        // Example 1: Basic reading with default settings
        basicReadingExample();

        // Example 2: Reading with custom batch size and thread pool
        customConfigExample();

        // Example 3: Streaming reading for memory efficiency
        streamingExample();
    }

    /**
     * Example 1: Basic reading with default settings
     * Uses default batch size (10,000) and thread pool size (CPU cores)
     */
    private void basicReadingExample() {
        try {
            System.out.println("Example 1: Basic Reading (Default Settings)");
            System.out.println("-------------------------------------------");

            String filePath = "/path/to/mortgage_file.txt"; // Update with actual file path

            long startTime = System.currentTimeMillis();
            List<MortgageRecord> records = mortgageFileReader.readMortgageFile(filePath);
            long duration = System.currentTimeMillis() - startTime;

            System.out.println("Total records: " + records.size());
            System.out.println("Processing time: " + duration + " ms");
            System.out.println("Records per second: " + (records.size() * 1000.0 / duration) + "\n");

            // Display first 5 records
            System.out.println("First 5 records:");
            records.stream().limit(5).forEach(r -> System.out.println("  " + r.getMortgageNumber()));
            System.out.println();

        } catch (Exception e) {
            System.err.println("Error in Example 1: " + e.getMessage());
        }
    }

    /**
     * Example 2: Reading with custom configuration
     * Optimized for higher throughput with larger batch size and more threads
     */
    private void customConfigExample() {
        try {
            System.out.println("Example 2: Custom Configuration");
            System.out.println("-------------------------------");

            String filePath = "/path/to/mortgage_file.txt"; // Update with actual file path
            int batchSize = 50000;      // Larger batch for higher throughput
            int threadPoolSize = 8;     // More threads for I/O-bound operations

            long startTime = System.currentTimeMillis();
            List<MortgageRecord> records = mortgageFileReader.readMortgageFile(filePath, batchSize, threadPoolSize);
            long duration = System.currentTimeMillis() - startTime;

            System.out.println("Batch size: " + batchSize);
            System.out.println("Thread pool size: " + threadPoolSize);
            System.out.println("Total records: " + records.size());
            System.out.println("Processing time: " + duration + " ms");
            System.out.println("Records per second: " + (records.size() * 1000.0 / duration) + "\n");

        } catch (Exception e) {
            System.err.println("Error in Example 2: " + e.getMessage());
        }
    }

    /**
     * Example 3: Streaming reading for memory efficiency
     * Ideal for very large files when you don't need to keep all records in memory
     */
    private void streamingExample() {
        try {
            System.out.println("Example 3: Streaming Reading (Memory-Efficient)");
            System.out.println("----------------------------------------------");

            String filePath = "/path/to/mortgage_file.txt"; // Update with actual file path

            long startTime = System.currentTimeMillis();

            mortgageFileReader.readMortgageFileStreaming(filePath, record -> {
                // Process each record individually
                // Example: Insert into database, validate, transform, etc.
                String mortgageNumber = record.getMortgageNumber();

                // Your custom processing logic here
                // Example: processRecord(mortgageNumber);
            });

            long duration = System.currentTimeMillis() - startTime;

            System.out.println("Streaming completed in: " + duration + " ms\n");

        } catch (Exception e) {
            System.err.println("Error in Example 3: " + e.getMessage());
        }
    }

    /**
     * Example 4: Performance tuning recommendations
     * Based on different scenarios
     */
    public static void printPerformanceTuningGuide() {
        System.out.println("\n=== Performance Tuning Guide ===\n");

        System.out.println("Scenario 1: Fast Processing (Throughput Priority)");
        System.out.println("  - Batch size: 50,000");
        System.out.println("  - Thread pool: 8-16 (2-4x CPU cores)");
        System.out.println("  - Use when: You need maximum throughput\n");

        System.out.println("Scenario 2: Balanced Performance");
        System.out.println("  - Batch size: 10,000 (default)");
        System.out.println("  - Thread pool: Number of CPU cores (default)");
        System.out.println("  - Use when: General purpose, no specific requirements\n");

        System.out.println("Scenario 3: Memory Constrained Environment");
        System.out.println("  - Use streaming mode");
        System.out.println("  - Batch size: Not applicable");
        System.out.println("  - Use when: Limited memory available\n");

        System.out.println("Scenario 4: Database Insertion");
        System.out.println("  - Batch size: 5,000");
        System.out.println("  - Thread pool: 4-8");
        System.out.println("  - Use streaming with batch inserts\n");
    }
}

