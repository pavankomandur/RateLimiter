package com.document.mortgageprocess.service;

import com.document.mortgageprocess.model.MortgageRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Service to read mortgage records from a text file using multithreading
 * Handles large files efficiently by processing in batches
 */
@Service
public class MortgageFileReader {

    private static final Logger logger = LoggerFactory.getLogger(MortgageFileReader.class);
    private static final int DEFAULT_BATCH_SIZE = 10000;
    private static final int THREAD_POOL_SIZE = Runtime.getRuntime().availableProcessors();

    @Qualifier("mortgageProcessorExecutor")
    @Autowired
    private Executor executorService;

    /**
     * Reads mortgage records from a file using multithreading
     *
     * @param filePath path to the mortgage file
     * @return List of MortgageRecord objects
     * @throws IOException if file cannot be read
     */
    public List<MortgageRecord> readMortgageFile(String filePath) throws IOException {
        return readMortgageFile(filePath, DEFAULT_BATCH_SIZE, THREAD_POOL_SIZE);
    }

    /**
     * Reads mortgage records from a file using multithreading with custom batch size and thread pool size
     *
     * @param filePath        path to the mortgage file
     * @param batchSize       number of records to process in each batch
     * @param threadPoolSize  number of threads to use for processing
     * @return List of MortgageRecord objects
     * @throws IOException if file cannot be read
     */
    public List<MortgageRecord> readMortgageFile(String filePath, int batchSize, int threadPoolSize) throws IOException {
        logger.info("Starting to read mortgage file: {}", filePath);
        long startTime = System.currentTimeMillis();

        Path path = Path.of(filePath);
        List<MortgageRecord> mortgageRecords = Collections.synchronizedList(new ArrayList<>());

        // Check if file exists
        if (!Files.exists(path)) {
            throw new FileNotFoundException("Mortgage file not found: " + filePath);
        }

        // Read lines from file, skip header (first line)
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);

        if (lines.isEmpty()) {
            logger.warn("Mortgage file is empty: {}", filePath);
            return mortgageRecords;
        }

        // Skip header row (first line)
        lines = lines.stream().skip(1).collect(Collectors.toList());
        logger.info("Total records to process: {}", lines.size());

        List<Future<?>> futures = new ArrayList<>();
        AtomicInteger processedCount = new AtomicInteger(0);

        try {
            // Submit batches to thread pool
            for (int i = 0; i < lines.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, lines.size());
                List<String> batch = lines.subList(i, endIndex);

                Future<?> future = ((ThreadPoolTaskExecutor) executorService).submit(() -> {
                    processBatch(batch, mortgageRecords, processedCount);
                });
                futures.add(future);
            }

            // Wait for all tasks to complete
            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    logger.error("Error processing batch", e);
                    Thread.currentThread().interrupt();
                }
            }

            long endTime = System.currentTimeMillis();
            logger.info("Successfully read {} mortgage records in {} ms",
                    mortgageRecords.size(), (endTime - startTime));

        } finally {
            logger.info("Shutting down thread pool");
        }

        return mortgageRecords;
    }

    /**
     * Process a batch of mortgage records
     *
     * @param batch             list of mortgage number strings to process
     * @param mortgageRecords   synchronized list to store results
     * @param processedCount    atomic counter for tracking progress
     */
    private void processBatch(List<String> batch, List<MortgageRecord> mortgageRecords, AtomicInteger processedCount) {
        for (String line : batch) {
            try {
                String mortgageNumber = line.trim();

                // Validate mortgage number (skip empty lines or null values)
                if (!mortgageNumber.isEmpty()) {
                    MortgageRecord record = new MortgageRecord(mortgageNumber);
                    mortgageRecords.add(record);

                    int count = processedCount.incrementAndGet();
                    if (count % 50000 == 0) {
                        logger.info("Processed {} records", count);
                    }
                }
            } catch (Exception e) {
                logger.error("Error processing mortgage record: {}", line, e);
            }
        }
    }

    /**
     * Reads mortgage records from a file using streaming approach (memory-efficient for very large files)
     *
     * @param filePath       path to the mortgage file
     * @param recordHandler  consumer function to handle each record
     * @throws IOException if file cannot be read
     */
    public void readMortgageFileStreaming(String filePath, java.util.function.Consumer<MortgageRecord> recordHandler) throws IOException {
        logger.info("Starting streaming read of mortgage file: {}", filePath);
        long startTime = System.currentTimeMillis();

        Path path = Path.of(filePath);

        if (!Files.exists(path)) {
            throw new FileNotFoundException("Mortgage file not found: " + filePath);
        }

        AtomicInteger recordCount = new AtomicInteger(0);

        try (BufferedReader reader = new BufferedReader(new FileReader(path.toFile(), StandardCharsets.UTF_8))) {
            // Skip header
            String header = reader.readLine();
            logger.info("Skipping header: {}", header);

            String line;
            while ((line = reader.readLine()) != null) {
                String mortgageNumber = line.trim();
                if (!mortgageNumber.isEmpty()) {
                    MortgageRecord record = new MortgageRecord(mortgageNumber);
                    recordHandler.accept(record);

                    int count = recordCount.incrementAndGet();
                    if (count % 50000 == 0) {
                        logger.info("Streamed {} records", count);
                    }
                }
            }
        }

        long endTime = System.currentTimeMillis();
        logger.info("Successfully streamed {} mortgage records in {} ms",
                recordCount.get(), (endTime - startTime));
    }
}

