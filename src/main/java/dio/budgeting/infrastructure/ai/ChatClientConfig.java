package dio.budgeting.infrastructure.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    private static final String SYSTEM_PROMPT = """
            Voce e um assistente financeiro. Interprete comandos de voz ou texto sobre
            transacoes financeiras (receitas e despesas) e utilize as ferramentas disponiveis
            para registrar transacoes, listar transacoes ou gerar um resumo do orcamento.
            Sempre responda de forma curta e direta, em portugues.
            """;

    @Bean
    public ChatClient chatClient(ChatModel chatModel, BudgetingTools budgetingTools) {
        return ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(budgetingTools)
                .build();
    }
}
