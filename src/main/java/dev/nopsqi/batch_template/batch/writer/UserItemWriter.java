package dev.nopsqi.batch_template.batch.writer;

import dev.nopsqi.batch_template.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemWriter;

import java.util.List;

/**
 * ItemWriter that writes processed User records.
 * In a real application, this would write to a database, file, or external service.
 */
@Slf4j
public class UserItemWriter implements ItemWriter<User> {

    /**
     * Writes a chunk of items. Spring Batch calls this method with a list
     * of items (chunk) after they've been read and processed.
     *
     * @param items the chunk of processed users to write
     */
    @Override
    public void write(List<? extends User> items) throws Exception {
        log.info("Writing {} users to output", items.size());

        // In a real application, you would:
        // - Insert into database using JdbcBatchItemWriter
        // - Write to a file using FlatFileItemWriter
        // - Send to an API using custom logic
        // - Publish to a message queue

        for (User user : items) {
            log.info("Written user: ID={}, Name={} {}, Email={}",
                    user.getId(), user.getFirstName(), user.getLastName(), user.getEmail());
        }

        log.info("Successfully wrote {} users", items.size());
    }
}
