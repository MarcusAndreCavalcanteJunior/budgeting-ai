package dio.budgeting.application;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListTransactionsUseCase {

    private final TransactionRepository repository;

    public ListTransactionsUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public List<Transaction> all() {
        return repository.findAll();
    }

    public List<Transaction> byCategory(String category) {
        return repository.findByCategory(category);
    }

    public List<Transaction> byType(TransactionType type) {
        return repository.findByType(type);
    }
}
