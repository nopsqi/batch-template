# Quick Start Guide

## Build and Run

```bash
# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

On startup, you'll see the demo batch job automatically process 25 users.

## Trigger Jobs via REST API

```bash
# Process 50 records
curl -X POST "http://localhost:8080/api/batch/users/process?recordCount=50"

# Process 1000 records
curl -X POST "http://localhost:8080/api/batch/users/process?recordCount=1000"
```

## What Happens in the Demo

1. **Read**: Generates 25 sample users
2. **Process**: Filters out inactive users (~50%), transforms data
3. **Write**: Writes processed users in chunks of 10
4. **Cleanup**: Executes cleanup tasklet

## Key Files to Modify for Your Use Case

1. **Model** (`model/User.java`): Change to your data structure
2. **Reader** (`batch/reader/UserItemReader.java`): Read from CSV, DB, or API
3. **Processor** (`batch/processor/UserItemProcessor.java`): Add your business logic
4. **Writer** (`batch/writer/UserItemWriter.java`): Write to DB, file, or API
5. **Config** (`config/BatchConfig.java`): Adjust chunk size and job flow

## Common Modifications

### Change Chunk Size
```java
// In BatchConfig.java
.<User, User>chunk(100) // Change from 10 to 100
```

### Read from CSV File
```java
@Bean
public FlatFileItemReader<User> reader() {
    return new FlatFileItemReaderBuilder<User>()
        .name("userReader")
        .resource(new ClassPathResource("users.csv"))
        .delimited()
        .names("id", "firstName", "lastName", "email", "active")
        .targetType(User.class)
        .build();
}
```

### Write to Database
```java
@Bean
public JdbcBatchItemWriter<User> writer(DataSource dataSource) {
    return new JdbcBatchItemWriterBuilder<User>()
        .dataSource(dataSource)
        .sql("INSERT INTO users (id, first_name, last_name, email, active) VALUES (:id, :firstName, :lastName, :email, :active)")
        .beanMapped()
        .build();
}
```

### Add Error Handling
```java
.<User, User>chunk(100)
    .reader(reader)
    .processor(processor)
    .writer(writer)
    .faultTolerant()
    .skip(ValidationException.class)
    .skipLimit(10)
    .retry(TransientException.class)
    .retryLimit(3)
    .build()
```

## Monitoring Job Executions

Query the H2 console at: http://localhost:8080/h2-console

```sql
-- View job executions
SELECT * FROM BATCH_JOB_EXECUTION;

-- View step executions
SELECT * FROM BATCH_STEP_EXECUTION;

-- View job parameters
SELECT * FROM BATCH_JOB_EXECUTION_PARAMS;
```

## Production Checklist

- [ ] Replace H2 with production database (PostgreSQL/MySQL)
- [ ] Configure real data sources (CSV files, databases, APIs)
- [ ] Add proper error handling (skip/retry logic)
- [ ] Set appropriate chunk size (balance memory vs performance)
- [ ] Add job scheduling (Spring @Scheduled or external scheduler)
- [ ] Configure monitoring and alerting
- [ ] Set up job restart capability for failures
- [ ] Add proper logging and metrics
- [ ] Secure REST endpoints (Spring Security)
- [ ] Configure transaction management
