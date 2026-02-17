package dev.nopsqi.batch_template.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for triggering batch jobs.
 * Provides endpoints to start jobs with parameters.
 */
@Slf4j
@RestController
@RequestMapping("/api/batch")
@RequiredArgsConstructor
public class BatchJobController {

    private final JobLauncher jobLauncher;
    private final Job userProcessingJob;

    /**
     * Triggers the user processing batch job.
     *
     * @param recordCount number of records to process (optional, default 100)
     * @return job execution details
     */
    @PostMapping("/users/process")
    public ResponseEntity<Map<String, String>> processUsers(
            @RequestParam(defaultValue = "100") Long recordCount) {

        log.info("Triggering user processing job with recordCount: {}", recordCount);

        try {
            // Build job parameters
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("recordCount", recordCount)
                    .addLong("startTime", System.currentTimeMillis()) // Makes each execution unique
                    .toJobParameters();

            // Launch the job asynchronously
            jobLauncher.run(userProcessingJob, jobParameters);

            Map<String, String> response = new HashMap<>();
            response.put("status", "Job started successfully");
            response.put("jobName", "userProcessingJob");
            response.put("recordCount", recordCount.toString());

            return ResponseEntity.ok(response);

        } catch (JobExecutionAlreadyRunningException e) {
            log.error("Job is already running", e);
            return ResponseEntity.badRequest()
                    .body(createErrorResponse("Job is already running"));
        } catch (JobRestartException e) {
            log.error("Job restart error", e);
            return ResponseEntity.badRequest()
                    .body(createErrorResponse("Job restart error: " + e.getMessage()));
        } catch (JobInstanceAlreadyCompleteException e) {
            log.error("Job instance already complete", e);
            return ResponseEntity.badRequest()
                    .body(createErrorResponse("Job instance already complete"));
        } catch (JobParametersInvalidException e) {
            log.error("Invalid job parameters", e);
            return ResponseEntity.badRequest()
                    .body(createErrorResponse("Invalid job parameters: " + e.getMessage()));
        }
    }

    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> response = new HashMap<>();
        response.put("status", "error");
        response.put("message", message);
        return response;
    }
}
