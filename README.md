# Budgeting AI — Desafio Spring Boot + Spring AI (DIO / Santander 2026)

Projeto do desafio final da trilha [dio-spring-boot-learning-track](https://github.com/digitalinnovationone/dio-spring-boot-learning-track), módulo `05-spring-ai`.

> Este projeto foi montado usando **Maven** (não Gradle) para evitar problemas de ambiente
> com múltiplas instalações de JDK/Gradle conflitando no PATH do Windows.

## O que o projeto faz

API de orçamento pessoal que entende comandos em texto ou voz sobre transações
financeiras. Fluxo principal:

1. Cliente envia um comando (texto direto ou arquivo de áudio).
2. Se for áudio, o Whisper (via Spring AI) transcreve para texto.
3. O `ChatClient` interpreta a intenção e escolhe uma ferramenta (Tool Calling).
4. A ferramenta chama um *use case* real da aplicação (criar transação, listar,
   ou gerar resumo do orçamento).
5. O resultado é devolvido como resposta em texto.

## Arquitetura

Segue a mesma organização em camadas (DDD) usada no restante da trilha:

```
src/main/java/dio/budgeting/
├── domain/            -> Transaction, TransactionType, TransactionRepository (contrato)
├── application/        -> Use cases: CreateTransactionUseCase, ListTransactionsUseCase,
│                          SummarizeBudgetUseCase
└── infrastructure/
    ├── persistence/     -> InMemoryTransactionRepository (implementação do contrato)
    ├── ai/              -> BudgetingTools (Tool Calling) + ChatClientConfig
    └── http/             -> TransactionController, AssistantController (REST)
```

Os *use cases* não sabem se quem os chamou foi o controller REST ou a IA —
por isso o `BudgetingTools` é só um adaptador fino que reaproveita a mesma lógica.

## Melhoria implementada (evolução do projeto base)

O projeto base só permitia **criar** e **listar** transações. Foi adicionado um
**novo tipo de consulta financeira**: `SummarizeBudgetUseCase`, que calcula:

- total de receitas;
- total de despesas;
- saldo (receitas − despesas);
- gasto total por categoria.

Essa consulta está disponível de duas formas:

- REST: `GET /api/transactions/summary`
- Tool Calling: o assistente responde perguntas como *"qual é o meu saldo?"* ou
  *"quanto eu gastei em cada categoria?"* usando a ferramenta `resumoDoOrcamento`.

Também foram adicionadas validações antes de salvar uma transação (valor precisa
ser positivo, categoria não pode ser vazia).

## Tecnologias usadas

- Java 17
- Spring Boot 3.3
- Spring AI 1.0.0 (OpenAI: `ChatClient`, Tool Calling, `whisper-1` para transcrição)
- Maven
- JUnit 5 + AssertJ

## Como executar

1. Defina sua chave da OpenAI como variável de ambiente:

   ```
   # Windows (PowerShell)
   setx OPENAI_API_KEY "sua_chave_aqui"

   # Linux/Mac
   export OPENAI_API_KEY="sua_chave_aqui"
   ```

2. Rodar a aplicação:

   ```
   mvn spring-boot:run
   ```

3. Rodar os testes (não precisam de chave de API, testam só os use cases):

   ```
   mvn test
   ```

A aplicação sobe em `http://localhost:8080`.

## Como testar o fluxo principal

**Criar uma transação (REST puro, sem IA):**

```
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"type":"EXPENSE","category":"mercado","amount":150.50,"description":"compras da semana"}'
```

**Ver o resumo do orçamento:**

```
curl http://localhost:8080/api/transactions/summary
```

**Comando em texto para o assistente de IA:**

```
curl -X POST http://localhost:8080/api/assistant/command \
  -H "Content-Type: application/json" \
  -d '{"message":"registrar uma despesa de 80 reais em transporte, gasolina do carro"}'
```

**Comando em áudio (transcrição + IA):**

```
curl -X POST http://localhost:8080/api/assistant/voice-command \
  -F "audio=@meu-comando.mp3"
```

## O que eu aprendi durante o desafio

- Como manter as regras de negócio (use cases) desacopladas de quem as chama,
  seja um controller REST ou uma ferramenta de IA (Tool Calling).
- Como configurar o `ChatClient` do Spring AI com um `system prompt` e registrar
  ferramentas (`@Tool`) que o modelo pode invocar sozinho.
- Como usar o modelo de transcrição de áudio (Whisper) integrado ao Spring AI.
- Que problemas de ambiente (várias versões de JDK/Gradle no PATH) podem travar
  o build inteiro, e que Maven é uma alternativa mais previsível quando isso acontece.

## Observações

- Este projeto é educacional; testes de integração com o provedor da OpenAI
  exigem uma chave de API válida e créditos ativos.
- A camada de persistência é em memória (`InMemoryTransactionRepository`)
  propositalmente, para manter o foco no fluxo de IA — trocar por JPA/Postgres
  no futuro não exige mudar nem `domain` nem `application`.
