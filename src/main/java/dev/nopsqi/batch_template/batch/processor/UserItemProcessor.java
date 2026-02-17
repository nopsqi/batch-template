package dev.nopsqi.batch_template.batch.processor;

import dev.nopsqi.batch_template.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;

/**
 * ItemProcessor that transforms/validates User records.
 * This is where business logic and data transformation happens.
 */
@Slf4j
public class UserItemProcessor implements ItemProcessor<User, User> {

    /**
     * Processes each user record. Can transform data, apply business rules,
     * or filter out records by returning null.
     *
     * @param user the input user
     * @return processed user, or null to filter out this record
     */
    @Override
    public User process(User user) throws Exception {
        log.debug("Processing user: {}", user);

        // Example: Skip inactive users (filter them out)
        if (!user.isActive()) {
            log.info("Filtering out inactive user: {}", user.getEmail());
            return null; // Returning null skips this record
        }

        // Example: Transform data - convert email to lowercase
        String processedEmail = user.getEmail().toLowerCase();
        user.setEmail(processedEmail);

        // Example: Add business logic - standardize names to title case
        user.setFirstName(toTitleCase(user.getFirstName()));
        user.setLastName(toTitleCase(user.getLastName()));

        log.debug("Processed user: {}", user);
        return user;
    }

    private String toTitleCase(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        return input.substring(0, 1).toUpperCase() + input.substring(1).toLowerCase();
    }
}
