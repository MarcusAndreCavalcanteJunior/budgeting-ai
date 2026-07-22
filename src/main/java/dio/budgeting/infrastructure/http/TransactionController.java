package dio.budgeting.infrastructure.http;

import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.ListTransactionsUseCase;
import dio.budgeting.application.SummarizeBudgetUseCase;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final SummarizeBudgetUseCase summarizeBudgetUseCase;

    public TransactionController(CreateTransactionUseCase createTransactionUseCase,
                                  ListTransactionsUseCase listTransactionsUseCase,
                                  SummarizeBudgetUseCase summarizeBudgetUseCase) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.listTransactionsUseCase = listTransactionsUseCase;
        this.summarizeBudgetUseCase = summarizeBudgetUseCase;
    }

    @PostMapping
    public Transaction create(@RequestBody CreateTransactionRequest request) {
        return createTransactionUseCase.execute(request.type(), request.category(), request.amount(), request.description());
    }

    @GetMapping
    public List<Transaction> list(@RequestParam(required = false) String category) {
        return (category == null || category.isBlank())
                ? listTransactionsUseCase.all()
                : listTransactionsUseCase.byCategory(category);
    }

    @GetMapping("/summary")
    public SummarizeBudgetUseCase.BudgetSummary summary() {
        return summarizeBudgetUseCase.execute();
    }

    public record CreateTransactionRequest(
            @NotNull TransactionType type,
            @NotBlank String category,
            @NotNull @Positive BigDecimal amount,
            String description
    ) {
    }
}
