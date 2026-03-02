package com.document.documentparse;

import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class PdfMergeUtil {
    private static final Logger logger = LoggerFactory.getLogger(PdfMergeUtil.class);
    private static final long MAX_FILE_SIZE = 1024L * 1024L * 1024L; // 1GB
    private static final int BATCH_SIZE = 10; // Process 10 PDFs at a time

    /**
     * Unzips PDF files from a zip file and merges them into a single PDF
     * @param zipFilePath path to the input zip file
     * @param outputPdfPath path where the merged PDF should be saved
     * @return true if successful, false otherwise
     */
    public static boolean unzipAndMergePdfs(String zipFilePath, String outputPdfPath) {
        Path tempDir = null;
        try {
            // Create temporary directory for extracted files
            tempDir = Files.createTempDirectory("pdf_extract_");

            // Extract PDFs from zip
            List<Path> pdfFiles = extractPdfsFromZip(zipFilePath, tempDir);
            if (pdfFiles.isEmpty()) {
                logger.warn("No PDF files found in zip file: {}", zipFilePath);
                return false;
            }

            // Sort PDF files by name to ensure consistent ordering
            pdfFiles.sort(Comparator.comparing(p -> p.getFileName().toString()));

            // Merge PDFs
            mergePdfFiles(pdfFiles, outputPdfPath);

            logger.info("Successfully merged {} PDF files into: {}", pdfFiles.size(), outputPdfPath);
            return true;

        } catch (IOException e) {
            logger.error("Error processing PDFs: {}", e.getMessage(), e);
            return false;
        } finally {
            // Cleanup: Delete temporary directory and its contents
            if (tempDir != null) {
                try {
                    Files.walk(tempDir)
                            .sorted(Comparator.reverseOrder())
                            .map(Path::toFile)
                            .forEach(File::delete);
                } catch (IOException e) {
                    logger.error("Error cleaning up temporary directory: {}", e.getMessage());
                }
            }
        }
    }

    private static List<Path> extractPdfsFromZip(String zipFilePath, Path targetDir) throws IOException {
        List<Path> pdfFiles = new ArrayList<>();
        long totalSize = 0;

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFilePath))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory() && entry.getName().toLowerCase().endsWith(".pdf")) {
                    // Check individual file size
                    if (entry.getSize() > MAX_FILE_SIZE) {
                        logger.warn("Skipping large file {}: {} bytes", entry.getName(), entry.getSize());
                        continue;
                    }

                    // Check total size
                    totalSize += entry.getSize();
                    if (totalSize > MAX_FILE_SIZE * 2) { // Allow up to 2GB total
                        logger.warn("Total size exceeds limit. Stopping extraction.");
                        break;
                    }

                    Path filePath = targetDir.resolve(Paths.get(entry.getName()).getFileName());
                    Files.copy(zis, filePath);
                    pdfFiles.add(filePath);

                    logger.debug("Extracted PDF: {} ({} bytes)", filePath, entry.getSize());
                }
            }
        }

        return pdfFiles;
    }

    private static void mergePdfFiles(List<Path> pdfFiles, String outputPath) throws IOException {
        if (pdfFiles.size() <= BATCH_SIZE) {
            // For small number of files, merge directly
            mergeFileBatch(pdfFiles, outputPath);
            return;
        }

        // For large number of files, merge in batches
        Path tempDir = Files.createTempDirectory("pdf_merge_batch_");
        try {
            List<Path> intermediatePdfs = new ArrayList<>();

            // Process files in batches
            for (int i = 0; i < pdfFiles.size(); i += BATCH_SIZE) {
                int end = Math.min(i + BATCH_SIZE, pdfFiles.size());
                List<Path> batch = pdfFiles.subList(i, end);

                // Create intermediate merged PDF
                Path intermediatePath = tempDir.resolve("batch_" + i + ".pdf");
                mergeFileBatch(batch, intermediatePath.toString());
                intermediatePdfs.add(intermediatePath);

                logger.info("Completed batch {}/{}", (i / BATCH_SIZE + 1),
                        (pdfFiles.size() + BATCH_SIZE - 1) / BATCH_SIZE);
            }

            // Final merge of intermediate PDFs
            mergeFileBatch(intermediatePdfs, outputPath);

        } finally {
            // Cleanup intermediate files
            if (tempDir != null) {
                Files.walk(tempDir)
                        .sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            }
        }
    }

    private static void mergeFileBatch(List<Path> pdfFiles, String outputPath) throws IOException {
        PDFMergerUtility merger = new PDFMergerUtility();
        merger.setDestinationFileName(outputPath);

        for (Path pdfFile : pdfFiles) {
            merger.addSource(pdfFile.toFile());
        }

        MemoryUsageSetting memUsageSetting = MemoryUsageSetting.setupTempFileOnly();
        merger.mergeDocuments(memUsageSetting);
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Usage: java PdfMergeUtil <input_zip_file> <output_pdf_file>");
            System.exit(1);
        }

        String zipFile = args[0];
        String outputPdf = args[1];

        boolean success = unzipAndMergePdfs(zipFile, outputPdf);
        if (!success) {
            System.err.println("Failed to process PDF files");
            System.exit(1);
        }
    }
}
