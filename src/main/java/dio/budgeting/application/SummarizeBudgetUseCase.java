package dio.budgeting.application;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * EVOLUCAO DO PROJETO BASE:
 * O projeto original so permitia criar e listar transacoes.
 * Este use case adiciona um novo tipo de consulta financeira: um resumo do orcamento,
 * mostrando total de entradas, total de saidas, saldo final e o total gasto por categoria.
 * E exposto tanto via REST (GET /api/transactions/summary) quanto como uma nova
 * ferramenta de Tool Calling, para que o assistente de IA tambem possa responder
 * perguntas como "qual e o meu saldo?" ou "quanto eu gastei em cada categoria?".
 */
@Service
public class SummarizeBudgetUseCase {

    private final TransactionRepository repository;

    public SummarizeBudgetUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public BudgetSummary execute() {
        var transactions = repository.findAll();

        BigDecimal totalIncome = sum(transactions, TransactionType.INCOME);
        BigDecimal totalExpense = sum(transactions, TransactionType.EXPENSE);
        BigDecimal balance = totalIncome.subtract(totalExpense);

        Map<String, BigDecimal> expensesByCategory = transactions.stream()
                .filter(t -> t.type() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        Transaction::category,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::amount, BigDecimal::add)
                ));

        return new BudgetSummary(totalIncome, totalExpense, balance, expensesByCategory);
    }

    private BigDecimal sum(java.util.List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(t -> t.type() == type)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public record BudgetSummary(
            BigDecimal totalIncome,
            BigDecimal totalExpense,
            BigDecimal balance,
            Map<String, BigDecimal> expensesByCategory
    ) {
    }
}
