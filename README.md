# Spring Boot Batch Template

A comprehensive Spring Boot template demonstrating **Spring Batch** for large-scale data processing and ETL operations.

## Overview

Spring Batch is a framework for batch processing, designed to handle large volumes of data efficiently. It provides reusable functions for:
- Reading data from various sources (files, databases, APIs)
- Processing and transforming data
- Writing data to destinations
- Transaction management and restart capabilities
- Job monitoring and metrics

## Features Demonstrated

### 1. **Chunk-Oriented Processing**
- **ItemReader**: Reads data one record at a time
- **ItemProcessor**: Transforms and filters data
- **ItemWriter**: Writes data in configurable chunk sizes
- Efficient bulk processing with configurable chunk size

### 2. **Tasklet Processing**
- Simple single-operation tasks
- Useful for setup/cleanup, notifications, file operations

### 3. **Job Parameters**
- Runtime parameter injection using `@StepScope`
- Dynamic job configuration

### 4. **REST API Integration**
- Trigger jobs via HTTP endpoints
- Pass parameters dynamically

### 5. **Job Monitoring**
- Job execution metadata stored in database
- Track job status, duration, and results

## Project Structure

```
src/main/java/dev/nopsqi/batch_template/
├── BatchTemplateApplication.java       # Main application
├── config/
│   └── BatchConfig.java               # Job and step configuration
├── model/
│   └── User.java                      # Domain model
├── batch/
│   ├── reader/
│   │   └── UserItemReader.java        # Reads data
│   ├── processor/
│   │   └── UserItemProcessor.java     # Processes/transforms data
│   ├── writer/
│   │   └── UserItemWriter.java        # Writes processed data
│   └── tasklet/
│       └── CleanupTasklet.java        # Simple task execution
├── controller/
│   └── BatchJobController.java        # REST endpoints
└── bootstrap/
    └── DemoRunner.java                # Demo execution on startup
```

## Key Concepts

### Chunk-Oriented Processing
```
Read Item → Process Item → Accumulate in Chunk
→ When chunk full → Write Chunk → Repeat
```

**Chunk Size**: Number of items to process before writing
- Small chunks (10-50): Less memory, more frequent writes
- Large chunks (1000+): More memory, fewer writes, better performance

### Job Hierarchy
```
Job (userProcessingJob)
├── Step 1 (processUsersStep) - Chunk-oriented
│   ├── Reader: UserItemReader
│   ├── Processor: UserItemProcessor
│   └── Writer: UserItemWriter
└── Step 2 (cleanupStep) - Tasklet
    └── Tasklet: CleanupTasklet
```

### ItemReader
Reads data one item at a time. Returns `null` when finished.
- In production: `FlatFileItemReader` (CSV), `JdbcCursorItemReader` (DB), custom readers

### ItemProcessor
Optional transformation layer:
- Transform data (format, convert types)
- Filter records (return `null` to skip)
- Validate and apply business rules

### ItemWriter
Writes chunks of processed items:
- Receives a list of items (chunk)
- In production: `JdbcBatchItemWriter`, `FlatFileItemWriter`, custom writers

### Tasklet
Single-operation tasks:
- Initialization/cleanup
- Sending notifications
- File operations
- Anything that doesn't fit chunk model

## Running the Application

### Prerequisites
- Java 8+
- Maven

### Build and Run
```bash
mvn clean install
mvn spring-boot:run
```

### Automatic Demo
On startup, the application automatically runs a demo batch job that:
1. Generates 25 sample users
2. Filters out inactive users (50% are filtered)
3. Transforms email to lowercase and names to title case
4. Writes processed users in chunks of 10
5. Executes cleanup tasklet

### Manual Execution via REST API
```bash
# Process 50 records
curl -X POST "http://localhost:8080/api/batch/users/process?recordCount=50"

# Process 1000 records
curl -X POST "http://localhost:8080/api/batch/users/process?recordCount=1000"
```

## Configuration

### application.properties
```properties
# Prevent auto-execution of all jobs on startup
spring.batch.job.enabled=false

# H2 database for job metadata
spring.datasource.url=jdbc:h2:mem:batchdb
spring.h2.console.enabled=true
```

### Chunk Size
Configured in `BatchConfig.java`:
```java
.<User, User>chunk(10) // Process 10 items before writing
```

### Job Parameters
Inject parameters using `@StepScope` and `@Value`:
```java
@Bean
@StepScope
public UserItemReader userItemReader(
    @Value("#{jobParameters['recordCount'] ?: 100}") Long recordCount) {
    return new UserItemReader(recordCount);
}
```

## Production Considerations

### 1. **Database Configuration**
Replace H2 with production database (PostgreSQL, MySQL):
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/batchdb
spring.datasource.username=user
spring.datasource.password=password
```

### 2. **Error Handling**
Add skip and retry logic:
```java
.<User, User>chunk(100)
    .reader(reader)
    .processor(processor)
    .writer(writer)
    .faultTolerant()
    .skip(Exception.class)
    .skipLimit(10)
    .retry(TransientException.class)
    .retryLimit(3)
    .build()
```

### 3. **Real Data Sources**
- **CSV Files**: Use `FlatFileItemReader`
- **Databases**: Use `JdbcCursorItemReader` or `JdbcPagingItemReader`
- **APIs**: Implement custom `ItemReader`

### 4. **Job Scheduling**
Use Spring `@Scheduled` or external schedulers (cron, Jenkins, Airflow):
```java
@Scheduled(cron = "0 0 2 * * *") // Run at 2 AM daily
public void scheduledJob() {
    jobLauncher.run(job, parameters);
}
```

### 5. **Monitoring**
- Use Spring Boot Actuator for health checks
- Monitor job execution table: `BATCH_JOB_EXECUTION`
- Integrate with monitoring tools (Prometheus, Grafana)

## Testing

Run tests:
```bash
mvn test
```

Use `spring-batch-test` for testing jobs:
```java
@SpringBatchTest
@SpringBootTest
class BatchJobTest {
    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Test
    void testJob() throws Exception {
        JobExecution jobExecution = jobLauncherTestUtils.launchJob();
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
    }
}
```

## Common Use Cases

1. **ETL Operations**: Extract data from source, transform, load to destination
2. **Data Migration**: Move data between systems
3. **Report Generation**: Process large datasets to generate reports
4. **Data Cleansing**: Validate and clean large volumes of data
5. **Bulk Email/Notifications**: Send notifications to large user bases
6. **File Processing**: Process CSV, XML, or other file formats
7. **Data Archival**: Archive old records from active tables

## Dependencies

- `spring-boot-starter-batch`: Core Spring Batch functionality
- `h2`: In-memory database for job metadata
- `spring-boot-starter-web`: REST API support
- `lombok`: Reduce boilerplate code
- `spring-batch-test`: Testing utilities

## Resources

- [Spring Batch Documentation](https://docs.spring.io/spring-batch/docs/current/reference/html/)
- [Spring Batch Samples](https://github.com/spring-projects/spring-batch/tree/main/spring-batch-samples)
- [Spring Boot Batch Guide](https://spring.io/guides/gs/batch-processing/)
