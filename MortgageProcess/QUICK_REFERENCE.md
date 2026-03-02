# Quick Reference Card - Mortgage File Reader

## 🎯 One-Minute Summary

High-performance multithreaded solution for reading 800k+ mortgage records with Spring Boot.

## 📚 Three Ways to Use

### Method 1: REST API (Simplest)
```bash
curl -X POST "http://localhost:8080/api/mortgage/read?filePath=/path/to/file.txt"
```

### Method 2: Service Injection (Spring)
```java
@Autowired
private MortgageFileReader reader;

List<MortgageRecord> records = reader.readMortgageFile("/path/to/file.txt");
```

### Method 3: Streaming (Memory-Efficient)
```java
reader.readMortgageFileStreaming("/path/to/file.txt", record -> {
    // Process each record
    System.out.println(record.getMortgageNumber());
});
```

## ⚙️ Configuration Presets

### Fast Mode (Recommended for 800k records)
```properties
mortgage.file.batch-size=50000
mortgage.file.thread-pool-size=8
```

### Balanced Mode (Default)
```properties
mortgage.file.batch-size=10000
mortgage.file.thread-pool-size=4
```

### Memory Saver Mode
```properties
# Use streaming mode instead
reader.readMortgageFileStreaming(...)
```

## 📊 Expected Results

| Scenario | Time | Speed |
|---|---|---|
| 800k records, default settings | 2-4 sec | 200-400k rec/sec |
| 800k records, fast mode | 1-2 sec | 400-800k rec/sec |
| Streaming mode | 3-5 sec | I/O limited |

## 🗂️ File Structure

```
Input File Format:
mortgageNumber       ← Automatically skipped
MORT-000001
MORT-000002
MORT-000003
...
```

- Any column name works
- One mortgage number per line
- UTF-8 encoding
- Empty lines automatically filtered

## 🔧 Common Tasks

### Read 800k mortgages with default settings
```java
List<MortgageRecord> records = reader.readMortgageFile("/data/mortgages.txt");
System.out.println("Loaded: " + records.size()); // Output: 800000
```

### Read with custom threading
```java
List<MortgageRecord> records = reader.readMortgageFile(
    "/data/mortgages.txt",
    5000,   // Small batch for less memory
    16      // More threads for faster I/O
);
```

### Process records one at a time (no RAM issues)
```java
reader.readMortgageFileStreaming("/data/mortgages.txt", record -> {
    saveToDatabase(record.getMortgageNumber());
});
```

### Access mortgage number
```java
MortgageRecord record = records.get(0);
String mortgageNumber = record.getMortgageNumber();
```

## 🧪 Quick Test

### Generate test file (100k records)
```bash
java com.document.mortgageprocess.util.MortgageTestDataGenerator /tmp/test.txt 100000
```

### Run unit tests
```bash
mvn test
```

### Test REST API
```bash
curl -X POST "http://localhost:8080/api/mortgage/read?filePath=/tmp/test.txt"
```

## 📡 REST API Quick Reference

| Endpoint | Method | Purpose | Example |
|---|---|---|---|
| `/api/mortgage/read` | POST | Read with defaults | `?filePath=/data/mortgages.txt` |
| `/api/mortgage/read-custom` | POST | Read with custom config | `?filePath=/data/mortgages.txt&batchSize=5000&threadPoolSize=8` |
| `/api/mortgage/health` | GET | Health check | No parameters |

## 🚀 Performance Tips

1. **For Maximum Speed:** Batch=50k, Threads=8+
2. **For Memory Saving:** Use streaming mode
3. **For Balanced Use:** Use defaults (10k batch, CPU cores threads)
4. **For Database Insert:** Batch=5k, Threads=4-8, combine with streaming

## 🛠️ Troubleshooting

| Issue | Solution |
|---|---|
| File not found | Verify file path is absolute or relative to working directory |
| OutOfMemory | Use streaming mode instead |
| Slow performance | Increase batch size and thread pool size |
| High CPU usage | Decrease thread pool size |

## 📊 Monitoring Progress

The service logs progress every 50,000 records:
```
INFO: Processed 50000 records
INFO: Processed 100000 records
INFO: Successfully read 800000 mortgage records in 3245 ms
```

## 🔐 Thread Safety

✅ Guaranteed safe for concurrent access  
✅ Uses synchronized collections  
✅ Proper executor service management  
✅ Atomic counters for tracking  

## 📝 Input File Validation

✓ First line skipped automatically  
✓ Empty lines ignored  
✓ Whitespace trimmed  
✓ UTF-8 encoding required  
✗ No specific validation (can be added)  

## 🎓 Three-Step Setup

1. **Inject the service:**
   ```java
   @Autowired
   private MortgageFileReader reader;
   ```

2. **Read the file:**
   ```java
   List<MortgageRecord> records = reader.readMortgageFile("/path/to/file.txt");
   ```

3. **Use the records:**
   ```java
   records.forEach(r -> System.out.println(r.getMortgageNumber()));
   ```

## 📚 Documentation Files

- `IMPLEMENTATION_SUMMARY.md` - Full technical details
- `MORTGAGE_READER_GUIDE.md` - Complete feature guide
- `QUICK_REFERENCE.md` - This file

## 💡 Pro Tips

1. **Batch Size:** Lower = more responsive, Higher = faster throughput
2. **Thread Pool:** 2-4x CPU cores for I/O-bound operations
3. **Streaming:** Use when you have memory constraints or need real-time processing
4. **REST API:** Best for microservices and external integrations

## 🔗 Key Classes

- `MortgageFileReader` - Main service (use this!)
- `MortgageRecord` - Data model
- `MortgageController` - REST endpoints
- `MortgageFileConfig` - Configuration
- `MortgageTestDataGenerator` - Test data creator

---

**Quick Links:**
- 📖 Full Guide: See `MORTGAGE_READER_GUIDE.md`
- 💻 Examples: See `MortgageReaderExample.java`
- 🧪 Tests: See `MortgageFileReaderTest.java`

