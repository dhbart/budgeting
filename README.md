# Budgeting API with Spring AI

🇧🇷 [Versão em português](README.pt-BR.md)

A voice-driven personal finance API built with Spring Boot and Spring AI. You speak (or type) a transaction — *"gastei 50 reais no mercado"* — and the API transcribes the audio, lets an AI model understand the intent, executes real application use cases (persisting or listing transactions), and replies back with a synthesized voice message.

Built as part of the DIO / Santander Bootcamp Spring AI challenge, then extended with domain validation, custom exceptions, centralized error handling, and a dedicated test suite.

## What it does

- Accepts financial transactions through a REST endpoint.
- Lists transactions filtered by category.
- Accepts an audio file through a multipart endpoint.
- Transcribes speech to text using Spring AI (OpenAI Whisper).
- Uses `ChatClient` with **Tool Calling** so the model can invoke the application's own use cases instead of guessing behavior.
- Synthesizes a voice reply from the AI's response text.
- Persists transactions with Spring Data JPA.
- Validates input and returns standardized REST error responses.

## Architecture

The project follows a light **hexagonal architecture**:

```
domain/            → core business rules (Transaction, TransactionId, Category), no framework dependencies
application/        → use cases, exposed to the AI as @Tool methods (PersistTransactionUseCase, ListTransactionsByCategoryUseCase)
infrastructure/
  http/             → REST controllers, request/response DTOs, global exception handling
  persistence/      → JPA entity + repository implementing the domain's TransactionRepository port
```

The domain layer enforces its own invariants (a transaction id can't be null, an amount must be greater than zero) independent of any web or persistence concern — that logic is covered directly by unit tests.

## Tech stack

- Java 25
- Spring Boot 4
- Spring AI 2.0.0 (OpenAI: chat, transcription, text-to-speech)
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 (tests) / MariaDB (runtime, via Docker Compose)
- JUnit 5, Mockito, AssertJ
- Gradle

## How to run

1. Set your OpenAI API key:

   ```bash
   export OPENAI_API_KEY="your-key"
   ```

2. Run the application:

   ```bash
   ./gradlew bootRun
   ```

By default, Docker Compose auto-start is disabled with `spring.docker.compose.enabled=false`, so the app can run locally without Docker Desktop. Spring Boot will use the embedded H2 driver when no external datasource is configured.

To run with MariaDB through Docker Compose, start Docker Desktop and either run:

```bash
docker compose up -d
./gradlew bootRun --args='--spring.docker.compose.enabled=true'
```

The API will be available at `http://localhost:8080`.

## REST endpoints

### Create a transaction

```http
POST /transactions
Content-Type: application/json
```

```json
{
  "description": "Groceries",
  "category": "GROCERIES",
  "amount": 80000
}
```

Response — `201 Created`:

```json
{
  "id": "transaction-uuid",
  "category": "GROCERIES",
  "description": "Groceries",
  "amount": 80000.0
}
```

### List transactions by category

```http
GET /transactions/GROCERIES
```

Available categories: `GROCERIES`, `PHARMA`, `AUTO`.

### Process a voice command

```http
POST /transactions/ai
Content-Type: multipart/form-data
```

File field: `file`

This endpoint transcribes the audio, sends the text to the AI model, lets the model call the application's tools (create or list transactions), and returns the model's response as an `audio/mp3` file.

## Error handling

A `@RestControllerAdvice` centralizes exception handling. Both validation errors and domain errors return `400 Bad Request` with a standardized body.

Example — invalid request:

```json
{
  "description": "Groceries",
  "category": "GROCERIES",
  "amount": 0
}
```

Response:

```json
{
  "timestamp": "2026-07-16T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "amount: Amount must be greater than zero",
  "path": "/transactions"
}
```

## Improvements over the base project

Starting from the bootcamp's base project, this evolution focused on hardening the API:

- Domain-level transaction validation (non-null id, amount greater than zero).
- Dedicated domain exceptions (`InvalidTransactionException`) instead of generic errors.
- Global REST exception handler with a consistent error contract.
- Bean Validation on the input DTO (`TransactionRequest`).
- Unit tests for the domain, use cases, entity mapping, and the exception handler.

## How to test

Run the test suite:

```bash
./gradlew test
```

Manual end-to-end flow:

1. Start the app with `./gradlew bootRun`.
2. Create a transaction with `POST /transactions`.
3. Query a category with `GET /transactions/GROCERIES`.
4. Send an invalid transaction (`amount: 0`) and confirm the standardized error.
5. Send an audio file to `POST /transactions/ai` to exercise the full AI flow.

> Note: the integration tests that call the real OpenAI models (`OpenAiChatClientIT`, `OpenAiTranscriptionModelIT`, `OpenAiSpeechModelIT`, `ToolCallingIT`) require a valid `OPENAI_API_KEY` and will make real API calls.

## What I learned

This challenge was about connecting AI to a real application without blurring responsibilities: the AI model interprets intent, but the application's use cases still own the business rules. An "intelligent" API doesn't get to skip the fundamentals — it still needs validation, error handling, tests, and clear layering.

## Credits

Project built for the Spring Boot & AI challenge from the **DIO / Santander Bootcamp**, based on the course material led by instructor Poiani.
