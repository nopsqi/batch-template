package dev.nopsqi.batch_template.bootstrap;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Demo runner that automatically executes a batch job on application startup.
 * This demonstrates the batch processing functionality.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DemoRunner implements CommandLineRunner {

    private final JobLauncher jobLauncher;
    private final Job userProcessingJob;

    @Override
    public void run(String... args) throws Exception {
        log.info("=== Spring Batch Demo Starting ===");
        log.info("Running user processing job with 25 sample records");

        // Build job parameters
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("recordCount", 25L)
                .addLong("startTime", System.currentTimeMillis())
                .toJobParameters();

        // Execute the job
        jobLauncher.run(userProcessingJob, jobParameters);

        log.info("=== Spring Batch Demo Completed ===");
        log.info("Check the logs above to see the batch processing in action:");
        log.info("  1. Reader: Generates 25 sample users");
        log.info("  2. Processor: Filters inactive users, transforms email/names");
        log.info("  3. Writer: Writes processed users in chunks of 10");
        log.info("  4. Cleanup: Executes cleanup tasklet");
        log.info("");
        log.info("You can also trigger jobs manually via REST API:");
        log.info("  POST http://localhost:8080/api/batch/users/process?recordCount=50");
    }
}
