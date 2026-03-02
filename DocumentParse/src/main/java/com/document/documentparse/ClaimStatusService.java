package com.document.documentparse;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

/**
 * Utility to parse claimstatus.xls and fetch expected values for a claim number.
 */
public class ClaimStatusService {

    public Optional<ClaimStatusRecord> parseClaimStatus(File xlsFile, String claimNumber) throws IOException {
        try (FileInputStream fis = new FileInputStream(xlsFile);
             Workbook workbook = new HSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIt = sheet.iterator();
            if (!rowIt.hasNext()) return Optional.empty();

            Row header = rowIt.next();
            Map<String, Integer> colIndex = mapHeaderIndices(header);

            Integer claimIdx = findIndex(colIndex, "cnumber", "c number", "c_no", "c");
            if (claimIdx == null) return Optional.empty();

            Integer statusIdx = findIndex(colIndex, "expectedstatus", "expected  status", "expected_status");
            Integer dispoIdx = findIndex(colIndex, "expected", "expected ", "expected_");
            Integer editsIdx = findIndex(colIndex, "expected", "expected ", "expected");

            DataFormatter df = new DataFormatter(Locale.getDefault());

            while (rowIt.hasNext()) {
                Row r = rowIt.next();
                String cellClaim = df.formatCellValue(r.getCell(claimIdx)).trim();
                if (cellClaim.equals(claimNumber)) {
                    String expectedClaimStatus = statusIdx == null ? null : df.formatCellValue(r.getCell(statusIdx)).trim();
                    String expectedDisposition = dispoIdx == null ? null : df.formatCellValue(r.getCell(dispoIdx)).trim();
                    String expectedEdits = editsIdx == null ? null : df.formatCellValue(r.getCell(editsIdx)).trim();

                    return Optional.of(new ClaimStatusRecord(expectedClaimStatus, expectedDisposition, expectedEdits));
                }
            }
            return Optional.empty();
        }
    }

    private Map<String, Integer> mapHeaderIndices(Row header) {
        Map<String, Integer> map = new HashMap<>();
        DataFormatter df = new DataFormatter();
        for (Cell c : header) {
            String key = df.formatCellValue(c).trim().toLowerCase(Locale.ROOT);
            if (!key.isEmpty()) map.put(key, c.getColumnIndex());
        }
        return map;
    }

    private Integer findIndex(Map<String, Integer> colIndex, String... possibleNames) {
        for (String n : possibleNames) {
            Integer idx = colIndex.get(n.toLowerCase(Locale.ROOT));
            if (idx != null) return idx;
        }
        return null;
    }

    public static void main(String[] args) {
        // adjust path and claim number as needed
        File xlsFile = new File("/Users/pavankomandur/Documents/workspace/DocumentParse/src/main/resources/status.xls");
        String claimNumber = "1234";

        ClaimStatusService service = new ClaimStatusService();
        try {
            Optional<ClaimStatusRecord> result = service.parseClaimStatus(xlsFile, claimNumber);
            if (result.isPresent()) {
                System.out.println("Found: " + result.get().getExpectedClaimStatus());
            } else {
                System.out.println("Claim not found or file empty.");
            }
        } catch (IOException e) {
            System.err.println("Failed to read file: " + e.getMessage());
            e.printStackTrace();
        }
    }


}
