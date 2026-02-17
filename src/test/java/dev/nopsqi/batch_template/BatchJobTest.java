package dev.nopsqi.batch_template;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Integration test for Spring Batch jobs.
 * Demonstrates how to test batch jobs using spring-batch-test utilities.
 */
@SpringBatchTest
@SpringBootTest
class BatchJobTest {

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    /**
     * Tests that the batch job completes successfully.
     */
    @Test
    void testUserProcessingJobCompletes() throws Exception {
        // Build job parameters
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("recordCount", 10L)
                .addLong("startTime", System.currentTimeMillis())
                .toJobParameters();

        // Launch the job
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Verify job completed successfully
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
    }

    /**
     * Tests a specific step in the job.
     */
    @Test
    void testProcessUsersStep() {
        // Launch only the processUsersStep
        JobExecution jobExecution = jobLauncherTestUtils.launchStep("processUsersStep");

        // Verify step completed successfully
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
    }
}
