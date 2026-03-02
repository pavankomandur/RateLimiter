package com.document.mortgageprocess.util;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Utility class to generate sample mortgage data files for testing
 */
public class MortgageTestDataGenerator {

    /**
     * Generate a test mortgage file with specified number of records
     *
     * @param filePath  path where the file will be created
     * @param numRecords number of mortgage records to generate
     * @throws IOException if file cannot be written
     */
    public static void generateMortgageFile(String filePath, int numRecords) throws IOException {
        long startTime = System.currentTimeMillis();

        try (FileWriter writer = new FileWriter(filePath)) {
            // Write header
            writer.write("mortgageNumber\n");

            // Write records
            for (int i = 1; i <= numRecords; i++) {
                String mortgageNumber = String.format("MORT-%010d", i);
                writer.write(mortgageNumber + "\n");

                if (i % 100000 == 0) {
                    System.out.println("Generated " + i + " records");
                }
            }
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Generated " + numRecords + " mortgage records in " + (endTime - startTime) + " ms");
    }

    /**
     * Main method to generate test data
     * Usage: java MortgageTestDataGenerator <filepath> <numRecords>
     */
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java MortgageTestDataGenerator <filepath> <numRecords>");
            System.out.println("Example: java MortgageTestDataGenerator /tmp/mortgage_data.txt 800000");
            return;
        }

        String filePath = args[0];
        int numRecords = Integer.parseInt(args[1]);

        try {
            generateMortgageFile(filePath, numRecords);
            System.out.println("File created successfully: " + filePath);
        } catch (IOException e) {
            System.err.println("Error generating file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

