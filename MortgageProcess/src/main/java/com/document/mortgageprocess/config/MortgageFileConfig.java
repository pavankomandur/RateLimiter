package com.document.mortgageprocess.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for mortgage file reading
 * Can be set in application.properties or application.yml
 */
@Component
@ConfigurationProperties(prefix = "mortgage.file")
public class MortgageFileConfig {

    /**
     * Number of records to process in each batch
     * Default: 10000
     */
    private int batchSize = 10000;

    /**
     * Number of threads in the executor thread pool
     * Default: number of available processors
     */
    private int threadPoolSize = Runtime.getRuntime().availableProcessors();

    /**
     * Whether to skip validation of mortgage numbers
     * Default: false
     */
    private boolean skipValidation = false;

    /**
     * Enable progress logging every N records
     * Default: 50000
     */
    private int progressLogInterval = 50000;

    /**
     * Maximum wait time for executor shutdown in seconds
     * Default: 60
     */
    private long executorShutdownTimeoutSeconds = 60;

    /**
     * Enable streaming mode (memory-efficient)
     * Default: false
     */
    private boolean streamingMode = false;

    // Getters and Setters

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be greater than 0");
        }
        this.batchSize = batchSize;
    }

    public int getThreadPoolSize() {
        return threadPoolSize;
    }

    public void setThreadPoolSize(int threadPoolSize) {
        if (threadPoolSize <= 0) {
            throw new IllegalArgumentException("Thread pool size must be greater than 0");
        }
        this.threadPoolSize = threadPoolSize;
    }

    public boolean isSkipValidation() {
        return skipValidation;
    }

    public void setSkipValidation(boolean skipValidation) {
        this.skipValidation = skipValidation;
    }

    public int getProgressLogInterval() {
        return progressLogInterval;
    }

    public void setProgressLogInterval(int progressLogInterval) {
        if (progressLogInterval <= 0) {
            throw new IllegalArgumentException("Progress log interval must be greater than 0");
        }
        this.progressLogInterval = progressLogInterval;
    }

    public long getExecutorShutdownTimeoutSeconds() {
        return executorShutdownTimeoutSeconds;
    }

    public void setExecutorShutdownTimeoutSeconds(long executorShutdownTimeoutSeconds) {
        if (executorShutdownTimeoutSeconds <= 0) {
            throw new IllegalArgumentException("Executor shutdown timeout must be greater than 0");
        }
        this.executorShutdownTimeoutSeconds = executorShutdownTimeoutSeconds;
    }

    public boolean isStreamingMode() {
        return streamingMode;
    }

    public void setStreamingMode(boolean streamingMode) {
        this.streamingMode = streamingMode;
    }

    @Override
    public String toString() {
        return "MortgageFileConfig{" +
                "batchSize=" + batchSize +
                ", threadPoolSize=" + threadPoolSize +
                ", skipValidation=" + skipValidation +
                ", progressLogInterval=" + progressLogInterval +
                ", executorShutdownTimeoutSeconds=" + executorShutdownTimeoutSeconds +
                ", streamingMode=" + streamingMode +
                '}';
    }
}

