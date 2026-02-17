package dev.nopsqi.batch_template.batch.reader;

import dev.nopsqi.batch_template.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;

import java.util.concurrent.atomic.AtomicLong;

/**
 * ItemReader that generates sample User records for demonstration.
 * In a real application, this would read from a database, file, or API.
 */
@Slf4j
public class UserItemReader implements ItemReader<User> {

    private final AtomicLong counter = new AtomicLong(0);
    private final long maxRecords;

    public UserItemReader(long maxRecords) {
        this.maxRecords = maxRecords;
    }

    /**
     * Reads one item at a time. Returns null when no more items are available,
     * which signals Spring Batch that reading is complete.
     */
    @Override
    public User read() {
        long currentCount = counter.incrementAndGet();

        if (currentCount > maxRecords) {
            log.info("Finished reading {} records", maxRecords);
            return null; // Signals end of data
        }

        // Generate sample user data
        User user = User.builder()
                .id(currentCount)
                .firstName("FirstName" + currentCount)
                .lastName("LastName" + currentCount)
                .email("user" + currentCount + "@example.com")
                .active(currentCount % 2 == 0) // Every other user is active
                .build();

        log.debug("Read user: {}", user);
        return user;
    }
}
