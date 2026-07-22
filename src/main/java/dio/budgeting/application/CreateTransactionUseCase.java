package dio.budgeting.application;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Use case shared by both the REST controller and the AI tool calling layer.
 * Neither of those callers know how a transaction is persisted - they just call this.
 */
@Service
public class CreateTransactionUseCase {

    private final TransactionRepository repository;

    public CreateTransactionUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public Transaction execute(TransactionType type, String category, BigDecimal amount, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da transacao precisa ser maior que zero.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("A categoria da transacao e obrigatoria.");
        }

        Transaction transaction = Transaction.create(type, category.trim(), amount, description);
        return repository.save(transaction);
    }
}
