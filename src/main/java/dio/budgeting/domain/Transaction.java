package dio.budgeting.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain entity representing a single financial transaction.
 * Modeled as a record because it is immutable once created:
 * any change to a transaction is a new transaction, not a mutation.
 */
public record Transaction(
        TransactionId id,
        TransactionType type,
        String category,
        BigDecimal amount,
        String description,
        LocalDateTime createdAt
) {

    public static Transaction create(TransactionType type, String category, BigDecimal amount, String description) {
        return new Transaction(
                TransactionId.newId(),
                type,
                category,
                amount,
                description,
                LocalDateTime.now()
        );
    }

    /**
     * Strong typed identifier, avoids mixing up a Transaction id with any other UUID/Long
     * flying around the application (e.g. accidentally passing a User id where a
     * Transaction id is expected).
     */
    public record TransactionId(UUID value) {
        public static TransactionId newId() {
            return new TransactionId(UUID.randomUUID());
        }

        public static TransactionId of(String raw) {
            return new TransactionId(UUID.fromString(raw));
        }
    }
}
