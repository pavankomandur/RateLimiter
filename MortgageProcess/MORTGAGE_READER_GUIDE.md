# Mortgage File Reader - Multithreaded Implementation

## Overview

This implementation provides an efficient, multithreaded solution for reading large mortgage files (800k+ records) with excellent performance optimization.

## Features

### 1. **Multithreading Support**
   - Uses `ExecutorService` with configurable thread pool
   - Default thread pool size = number of CPU cores
   - Automatically scales with system resources

### 2. **Batch Processing**
   - Default batch size: 10,000 records
   - Configurable batch size for optimization
   - Each batch is processed by a separate thread

### 3. **Header Skipping**
   - Automatically skips the first row (column headers)
   - No manual configuration needed

### 4. **Performance Features**
   - Thread-safe `Collections.synchronizedList` for concurrent access
   - Progress logging every 50,000 records
   - Execution time tracking
   - Records/second throughput calculation

### 5. **Streaming Option**
   - Memory-efficient streaming for extremely large files
   - Consumer-based approach for custom processing
   - Ideal for ETL pipelines

## Usage Examples

### Method 1: Basic Reading (Default Settings)
```java
@Autowired
private MortgageFileReader mortgageFileReader;

// Read file with default batch size (10,000) and thread pool (CPU cores)
List<MortgageRecord> records = mortgageFileReader.readMortgageFile("/path/to/mortgage_file.txt");
```

### Method 2: Custom Configuration
```java
// Read file with custom batch size and thread pool
List<MortgageRecord> records = mortgageFileReader.readMortgageFile(
    "/path/to/mortgage_file.txt",
    5000,    // batch size
    8        // thread pool size
);
```

### Method 3: Streaming (Memory-Efficient)
```java
mortgageFileReader.readMortgageFileStreaming(
    "/path/to/mortgage_file.txt",
    record -> {
        // Process each record
        System.out.println(record.getMortgageNumber());
    }
);
```

### REST API Endpoints

#### 1. Read with Default Settings
```bash
curl -X POST "http://localhost:8080/api/mortgage/read?filePath=/path/to/file.txt"
```

Response:
```json
{
    "totalRecords": 800000,
    "processingTimeMs": 3500,
    "records": [...]
}
```

#### 2. Read with Custom Configuration
```bash
curl -X POST "http://localhost:8080/api/mortgage/read-custom?filePath=/path/to/file.txt&batchSize=5000&threadPoolSize=8"
```

Response:
```json
{
    "totalRecords": 800000,
    "processingTimeMs": 2800,
    "batchSize": 5000,
    "threadPoolSize": 8,
    "recordsPerSecond": 285714.29
}
```

#### 3. Health Check
```bash
curl -X GET "http://localhost:8080/api/mortgage/health"
```

## File Format

Expected input file format:
```
mortgageNumber
MORT-000001
MORT-000002
MORT-000003
...
MORT-800000
```

**Important Notes:**
- First line is treated as header and automatically skipped
- Each mortgage number should be on a separate line
- Empty lines are automatically filtered out
- Lines are trimmed of whitespace

## Performance Optimization Tips

### 1. **Batch Size Tuning**
   - Smaller batches (5,000): Better responsiveness, more thread overhead
   - Larger batches (50,000): Higher throughput, less overhead
   - Default (10,000) is a good balance

### 2. **Thread Pool Size**
   - For I/O-bound operations: Use 2-4x CPU cores
   - For CPU-bound operations: Use 1x CPU cores (default)
   - Example for 4-core system: 8-16 threads for better I/O throughput

### 3. **Memory Considerations**
   - List-based approach: Loads all records in memory
   - Use streaming approach for memory-constrained environments
   - Each MortgageRecord uses minimal memory (~50-100 bytes)

### Expected Performance for 800k Records
- **Default Settings (10,000 batch, CPU cores threads):**
  - Processing time: 2-4 seconds
  - Throughput: 200,000-400,000 records/second

## Configuration Classes

### MortgageRecord
- Simple POJO to represent mortgage data
- Properties: `mortgageNumber`
- Easily extensible for additional fields

### MortgageFileReader
- Main service for file reading operations
- Spring `@Service` component for dependency injection
- Thread-safe and production-ready

### MortgageController
- REST API endpoints for remote file processing
- Error handling and response formatting
- Performance metrics in responses

## Error Handling

The implementation includes robust error handling:
- File not found exceptions
- Thread interruption handling
- Batch processing errors (logged without stopping)
- Graceful executor shutdown

## Logging

Progress is logged at INFO level:
- File read start/completion
- Record count updates every 50,000 records
- Processing time statistics
- Error details with context

Example log output:
```
INFO: Starting to read mortgage file: /path/to/file.txt
INFO: Total records to process: 800000
INFO: Processed 50000 records
INFO: Processed 100000 records
...
INFO: Successfully read 800000 mortgage records in 3245 ms
```

## Future Enhancements

1. Database batch insertion
2. Data validation and filtering
3. Duplicate detection
4. Compression support for input files
5. Async processing with callbacks
6. Custom record parsing logic

## Testing

Unit tests are provided in `MortgageFileReaderTest.java`:
- Basic file reading
- Custom batch/thread configuration
- File not found handling
- Streaming functionality

Run tests:
```bash
mvn test
```

## Dependencies

- Spring Boot 4.0.3
- Java 21+
- JUnit 5 (for testing)

## Thread Safety

The implementation ensures thread safety through:
- `Collections.synchronizedList()` for thread-safe list operations
- `AtomicInteger` for atomic counter operations
- Proper `ExecutorService` lifecycle management
- Exception handling in thread tasks

