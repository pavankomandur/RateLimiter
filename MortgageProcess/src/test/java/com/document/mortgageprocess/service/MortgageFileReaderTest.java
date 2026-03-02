package com.document.mortgageprocess.service;

import com.document.mortgageprocess.model.MortgageRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MortgageFileReaderTest {

    @Autowired
    private MortgageFileReader mortgageFileReader;

    private String testFilePath;

    @BeforeEach
    void setUp() throws IOException {
        // Create a test file with mortgage data
        testFilePath = Files.createTempFile("mortgage_test_", ".txt").toString();

        StringBuilder content = new StringBuilder();
        content.append("mortgageNumber\n"); // Header
        for (int i = 1; i <= 100; i++) {
            content.append("MORT-").append(String.format("%06d", i)).append("\n");
        }

        Files.write(Path.of(testFilePath), content.toString().getBytes());
    }

    @Test
    void testReadMortgageFileBasic() throws IOException {
        List<MortgageRecord> records = mortgageFileReader.readMortgageFile(testFilePath);

        assertNotNull(records);
        assertEquals(100, records.size());
        assertEquals("MORT-000001", records.get(0).getMortgageNumber());
        assertEquals("MORT-000100", records.get(99).getMortgageNumber());
    }

    @Test
    void testReadMortgageFileCustomBatchSize() throws IOException {
        List<MortgageRecord> records = mortgageFileReader.readMortgageFile(testFilePath, 25, 2);

        assertNotNull(records);
        assertEquals(100, records.size());
    }

    @Test
    void testReadMortgageFileNotFound() {
        assertThrows(IOException.class, () ->
            mortgageFileReader.readMortgageFile("/nonexistent/path/file.txt")
        );
    }

    @Test
    void testReadMortgageFileStreaming() throws IOException {
        java.util.List<MortgageRecord> records = new java.util.ArrayList<>();
        mortgageFileReader.readMortgageFileStreaming(testFilePath, records::add);

        assertNotNull(records);
        assertEquals(100, records.size());
    }
}

