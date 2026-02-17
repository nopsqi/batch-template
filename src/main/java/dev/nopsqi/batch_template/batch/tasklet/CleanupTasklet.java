package dev.nopsqi.batch_template.batch.tasklet;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

/**
 * Tasklet for simple, single-operation tasks.
 * Unlike chunk-oriented steps (Reader->Processor->Writer), Tasklets
 * execute a single operation and are useful for:
 * - Initialization/cleanup tasks
 * - Sending notifications
 * - File operations
 * - Any operation that doesn't fit the chunk model
 */
@Slf4j
public class CleanupTasklet implements Tasklet {

    /**
     * Executes the tasklet logic. Return RepeatStatus.FINISHED when done.
     *
     * @param contribution allows you to update step execution metadata
     * @param chunkContext provides access to job/step context
     * @return RepeatStatus.FINISHED to complete, or CONTINUABLE to repeat
     */
    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Executing cleanup tasklet");

        // Example: Perform cleanup operations
        // - Delete temporary files
        // - Archive processed records
        // - Send completion notification
        // - Clear caches

        String jobName = chunkContext.getStepContext().getJobName();
        log.info("Cleanup completed for job: {}", jobName);

        // You can add metadata to the step execution
        contribution.incrementWriteCount(1);

        // Return FINISHED to complete the tasklet
        return RepeatStatus.FINISHED;
    }
}
