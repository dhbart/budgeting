# Budgeting API com Spring AI

🇺🇸 [English version](README.md)

Uma API de orçamento pessoal controlada por voz, construída com Spring Boot e Spring AI. Você fala (ou digita) uma transação — *"gastei 50 reais no mercado"* — e a API transcreve o áudio, usa um modelo de IA para entender a intenção, executa casos de uso reais da aplicação (persistir ou listar transações) e responde com uma mensagem de voz sintetizada.

Construído como parte do desafio de Spring AI do bootcamp DIO / Santander, e evoluído com validação de domínio, exceções customizadas, tratamento centralizado de erros e uma suíte de testes dedicada.

## O que o projeto faz

- Recebe transações financeiras por endpoint REST.
- Lista transações filtradas por categoria.
- Recebe um arquivo de áudio por endpoint multipart.
- Transcreve a fala para texto usando Spring AI (OpenAI Whisper).
- Usa `ChatClient` com **Tool Calling**, para que o modelo invoque os próprios casos de uso da aplicação em vez de "adivinhar" o comportamento.
- Sintetiza uma resposta em voz a partir do texto gerado pela IA.
- Persiste transações com Spring Data JPA.
- Valida os dados de entrada e retorna erros REST padronizados.

## Arquitetura

O projeto segue uma **arquitetura hexagonal** enxuta:

```
domain/            → regras de negócio centrais (Transaction, TransactionId, Category), sem dependência de framework
application/        → casos de uso, expostos à IA como métodos @Tool (PersistTransactionUseCase, ListTransactionsByCategoryUseCase)
infrastructure/
  http/             → controllers REST, DTOs de request/response, tratamento global de exceções
  persistence/      → entidade JPA + repositório implementando a porta TransactionRepository do domínio
```

A camada de domínio garante seus próprios invariantes (um id de transação não pode ser nulo, o valor deve ser maior que zero) independentemente de qualquer preocupação web ou de persistência — essa lógica é coberta diretamente por testes unitários.

## Tecnologias usadas

- Java 25
- Spring Boot 4
- Spring AI (OpenAI: chat, transcrição, text-to-speech)
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 (testes) / MariaDB (runtime, via Docker Compose)
- JUnit 5, Mockito, AssertJ
- Gradle

## Como executar

1. Configure sua chave da OpenAI:

   ```bash
   export OPENAI_API_KEY="sua-chave"
   ```

2. Suba o banco de dados (o suporte a Docker Compose do Spring Boot detecta automaticamente):

   ```bash
   docker compose up -d
   ```

3. Execute a aplicação:

   ```bash
   ./gradlew bootRun
   ```

A API fica disponível em `http://localhost:8080`.

## Endpoints REST

### Criar transação

```http
POST /transactions
Content-Type: application/json
```

```json
{
  "description": "Mercado",
  "category": "GROCERIES",
  "amount": 80000
}
```

Resposta — `201 Created`:

```json
{
  "id": "uuid-da-transacao",
  "category": "GROCERIES",
  "description": "Mercado",
  "amount": 80000.0
}
```

### Listar transações por categoria

```http
GET /transactions/GROCERIES
```

Categorias disponíveis: `GROCERIES`, `PHARMA`, `AUTO`.

### Processar comando por voz

```http
POST /transactions/ai
Content-Type: multipart/form-data
```

Campo do arquivo: `file`

Esse endpoint transcreve o áudio, envia o texto para o modelo de IA, permite que o modelo chame as ferramentas da aplicação (criar ou listar transações) e retorna a resposta do modelo como um arquivo `audio/mp3`.

## Tratamento de erros

Um `@RestControllerAdvice` centraliza o tratamento de exceções. Tanto erros de validação quanto erros de domínio retornam `400 Bad Request` com um corpo padronizado.

Exemplo — request inválida:

```json
{
  "description": "Mercado",
  "category": "GROCERIES",
  "amount": 0
}
```

Resposta:

```json
{
  "timestamp": "2026-07-16T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "amount: Amount must be greater than zero",
  "path": "/transactions"
}
```

## Melhorias em relação ao projeto base

Partindo do projeto base do bootcamp, esta evolução focou em deixar a API mais robusta:

- Validação de transações no nível de domínio (id não nulo, valor maior que zero).
- Exceções de domínio dedicadas (`InvalidTransactionException`) em vez de erros genéricos.
- Handler global de exceções REST com um contrato de erro consistente.
- Bean Validation no DTO de entrada (`TransactionRequest`).
- Testes unitários para domínio, casos de uso, mapeamento de entidade e o handler de exceções.

## Como testar

Execute a suíte de testes:

```bash
./gradlew test
```

Fluxo manual ponta a ponta:

1. Inicie a aplicação com `./gradlew bootRun`.
2. Crie uma transação com `POST /transactions`.
3. Consulte uma categoria com `GET /transactions/GROCERIES`.
4. Envie uma transação inválida (`amount: 0`) e confira o erro padronizado.
5. Envie um áudio para `POST /transactions/ai` para testar o fluxo completo com IA.

> Observação: os testes de integração que chamam os modelos reais da OpenAI (`OpenAiChatClientIT`, `OpenAiTranscriptionModelIT`, `OpenAiSpeechModelIT`, `ToolCallingIT`) exigem uma `OPENAI_API_KEY` válida e realizam chamadas reais à API.

## O que aprendi

Esse desafio mostrou como conectar IA a uma aplicação real sem misturar responsabilidades: o modelo de IA entende a intenção, mas quem executa as regras de negócio continua sendo os casos de uso da aplicação. Uma API "inteligente" não dispensa o básico — ela continua precisando de validação, tratamento de erros, testes e organização em camadas.

## Créditos

Projeto construído para o desafio de Spring Boot & IA do **Bootcamp DIO / Santander**, com base no material da trilha conduzida pelo instrutor Poiani.
