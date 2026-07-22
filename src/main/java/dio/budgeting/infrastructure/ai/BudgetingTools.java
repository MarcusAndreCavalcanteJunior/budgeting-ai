package dio.budgeting.infrastructure.ai;

import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.ListTransactionsUseCase;
import dio.budgeting.application.SummarizeBudgetUseCase;
import dio.budgeting.domain.TransactionType;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Bridges the AI model to real application use cases (Tool Calling).
 * Every @Tool method here is just a thin adapter: it does not contain business
 * rules, it only translates what the model asks for into a call to a use case.
 */
@Component
public class BudgetingTools {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final SummarizeBudgetUseCase summarizeBudgetUseCase;

    public BudgetingTools(CreateTransactionUseCase createTransactionUseCase,
                           ListTransactionsUseCase listTransactionsUseCase,
                           SummarizeBudgetUseCase summarizeBudgetUseCase) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.listTransactionsUseCase = listTransactionsUseCase;
        this.summarizeBudgetUseCase = summarizeBudgetUseCase;
    }

    @Tool(description = "Registra uma nova transacao financeira (receita ou despesa) com categoria, valor e descricao.")
    public String registrarTransacao(
            @ToolParam(description = "Tipo da transacao: INCOME para receita ou EXPENSE para despesa") TransactionType tipo,
            @ToolParam(description = "Categoria da transacao, por exemplo: mercado, transporte, salario") String categoria,
            @ToolParam(description = "Valor da transacao em reais, sempre positivo") BigDecimal valor,
            @ToolParam(description = "Descricao curta da transacao") String descricao
    ) {
        var transaction = createTransactionUseCase.execute(tipo, categoria, valor, descricao);
        return "Transacao registrada com sucesso: id=%s, tipo=%s, categoria=%s, valor=%s"
                .formatted(transaction.id().value(), transaction.type(), transaction.category(), transaction.amount());
    }

    @Tool(description = "Lista todas as transacoes registradas, opcionalmente filtrando por categoria.")
    public String listarTransacoes(
            @ToolParam(description = "Categoria para filtrar, ou vazio para listar todas", required = false) String categoria
    ) {
        var transactions = (categoria == null || categoria.isBlank())
                ? listTransactionsUseCase.all()
                : listTransactionsUseCase.byCategory(categoria);

        if (transactions.isEmpty()) {
            return "Nenhuma transacao encontrada.";
        }

        return transactions.stream()
                .map(t -> "%s | %s | %s | R$ %s".formatted(t.type(), t.category(), t.description(), t.amount()))
                .reduce("", (a, b) -> a + b + "\n");
    }

    @Tool(description = "Retorna um resumo do orcamento: total de receitas, total de despesas, saldo e gastos por categoria.")
    public String resumoDoOrcamento() {
        var summary = summarizeBudgetUseCase.execute();

        String porCategoria = summary.expensesByCategory().isEmpty()
                ? "sem despesas registradas"
                : summary.expensesByCategory().entrySet().stream()
                    .map(e -> "%s: R$ %s".formatted(e.getKey(), e.getValue()))
                    .reduce("", (a, b) -> a + b + "; ");

        return "Receitas: R$ %s | Despesas: R$ %s | Saldo: R$ %s | Por categoria: %s"
                .formatted(summary.totalIncome(), summary.totalExpense(), summary.balance(), porCategoria);
    }
}
