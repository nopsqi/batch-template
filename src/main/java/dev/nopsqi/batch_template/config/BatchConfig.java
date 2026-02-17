package dev.nopsqi.batch_template.config;

import dev.nopsqi.batch_template.batch.processor.UserItemProcessor;
import dev.nopsqi.batch_template.batch.reader.UserItemReader;
import dev.nopsqi.batch_template.batch.tasklet.CleanupTasklet;
import dev.nopsqi.batch_template.batch.writer.UserItemWriter;
import dev.nopsqi.batch_template.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Batch job configuration.
 * This class defines jobs, steps, and wires together readers, processors, and writers.
 */
@Slf4j
@Configuration
@EnableBatchProcessing
public class BatchConfig {

    /**
     * Defines the main user processing job with two steps:
     * 1. Process users (chunk-oriented: read, process, write)
     * 2. Cleanup (tasklet-based: simple operation)
     */
    @Bean
    public Job userProcessingJob(JobBuilderFactory jobBuilderFactory,
                                  Step processUsersStep,
                                  Step cleanupStep) {
        return jobBuilderFactory.get("userProcessingJob")
                .incrementer(new RunIdIncrementer()) // Generates unique job instance IDs
                .start(processUsersStep) // First step: process users
                .next(cleanupStep) // Second step: cleanup
                .build();
    }

    /**
     * Chunk-oriented step that processes users in batches.
     * The chunk size (10) means we read/process 10 items, then write them in one batch.
     */
    @Bean
    public Step processUsersStep(StepBuilderFactory stepBuilderFactory,
                                  UserItemReader reader,
                                  UserItemProcessor processor,
                                  UserItemWriter writer) {
        return stepBuilderFactory.get("processUsersStep")
                .<User, User>chunk(10) // Chunk size: process 10 items at a time
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    /**
     * Tasklet-based step for cleanup operations.
     */
    @Bean
    public Step cleanupStep(StepBuilderFactory stepBuilderFactory,
                            CleanupTasklet cleanupTasklet) {
        return stepBuilderFactory.get("cleanupStep")
                .tasklet(cleanupTasklet)
                .build();
    }

    /**
     * ItemReader bean with @StepScope to allow late binding of job parameters.
     * @StepScope creates a new instance for each step execution, allowing us to
     * inject job parameters using @Value.
     */
    @Bean
    @StepScope
    public UserItemReader userItemReader(
            @Value("#{jobParameters['recordCount'] ?: 100}") Long recordCount) {
        log.info("Creating UserItemReader with recordCount: {}", recordCount);
        return new UserItemReader(recordCount);
    }

    @Bean
    public UserItemProcessor userItemProcessor() {
        return new UserItemProcessor();
    }

    @Bean
    public UserItemWriter userItemWriter() {
        return new UserItemWriter();
    }

    @Bean
    public CleanupTasklet cleanupTasklet() {
        return new CleanupTasklet();
    }
}
