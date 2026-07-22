package dio.budgeting.infrastructure.persistence;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simplest possible adapter for TransactionRepository: keeps everything in memory.
 * Swapping this for a JPA/Postgres adapter later does not require touching the
 * domain or application layers at all - that is the whole point of the port/adapter split.
 */
@Repository
public class InMemoryTransactionRepository implements TransactionRepository {

    private final Map<Transaction.TransactionId, Transaction> storage = new ConcurrentHashMap<>();

    @Override
    public Transaction save(Transaction transaction) {
        storage.put(transaction.id(), transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public List<Transaction> findByCategory(String category) {
        return storage.values().stream()
                .filter(t -> t.category().equalsIgnoreCase(category))
                .toList();
    }

    @Override
    public List<Transaction> findByType(TransactionType type) {
        return storage.values().stream()
                .filter(t -> t.type() == type)
                .toList();
    }
}
