package dio.budgeting.domain;

import java.util.List;

/**
 * Repository contract. The domain only knows about this interface;
 * it has no idea whether transactions live in memory, in Postgres, etc.
 * That decision belongs to the infrastructure layer.
 */
public interface TransactionRepository {

    Transaction save(Transaction transaction);

    List<Transaction> findAll();

    List<Transaction> findByCategory(String category);

    List<Transaction> findByType(TransactionType type);
}
