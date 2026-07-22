package dio.budgeting;

import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.SummarizeBudgetUseCase;
import dio.budgeting.domain.TransactionType;
import dio.budgeting.infrastructure.persistence.InMemoryTransactionRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * These are plain unit tests over the use cases (no Spring context, no API key needed),
 * so they run fine even without OPENAI_API_KEY configured.
 */
class BudgetingApplicationTests {

    @Test
    void createsTransactionAndUpdatesSummary() {
        var repository = new InMemoryTransactionRepository();
        var createUseCase = new CreateTransactionUseCase(repository);
        var summarizeUseCase = new SummarizeBudgetUseCase(repository);

        createUseCase.execute(TransactionType.INCOME, "salario", new BigDecimal("3000"), "salario de julho");
        createUseCase.execute(TransactionType.EXPENSE, "mercado", new BigDecimal("450"), "compras do mes");
        createUseCase.execute(TransactionType.EXPENSE, "transporte", new BigDecimal("120"), "combustivel");

        var summary = summarizeUseCase.execute();

        assertThat(summary.totalIncome()).isEqualByComparingTo("3000");
        assertThat(summary.totalExpense()).isEqualByComparingTo("570");
        assertThat(summary.balance()).isEqualByComparingTo("2430");
        assertThat(summary.expensesByCategory()).containsEntry("mercado", new BigDecimal("450"));
    }

    @Test
    void rejectsTransactionWithoutAmount() {
        var repository = new InMemoryTransactionRepository();
        var createUseCase = new CreateTransactionUseCase(repository);

        assertThat(
                org.junit.jupiter.api.Assertions.assertThrows(
                        IllegalArgumentException.class,
                        () -> createUseCase.execute(TransactionType.EXPENSE, "lazer", BigDecimal.ZERO, "cinema")
                )
        ).isNotNull();
    }
}
