# PromptPulse

### AI Usage Monitoring & Intelligent Token Management

**Know where your AI tokens go. Keep usage under control. Ask questions in natural language.**

<p align="center">
  <img src="docs/assets/promptpulse-banner.png" alt="PromptPulse — AI Usage Monitoring Platform" width="900">
</p>

<p align="center">
  <a href="https://github.com/MontassarKolsi/promptpulse/actions/workflows/ci.yml">
    <img src="https://github.com/MontassarKolsi/promptpulse/actions/workflows/ci.yml/badge.svg" alt="PromptPulse CI">
  </a>
  <img src="https://img.shields.io/badge/Java-21-orange?logo=openjdk" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Spring%20AI-2.1.0-6DB33F" alt="Spring AI">
  <img src="https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white" alt="MySQL">
  <img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="MIT License">
</p>

<p align="center">
  <strong>Java 21 · Spring Boot · Spring AI · MySQL · Ollama · Model Context Protocol</strong>
</p>

---

## Demo

<p align="center">

https://github.com/user-attachments/assets/81e4c0e0-6014-45b1-bb02-a6b6b7a5dd86

</p>

PromptPulse brings together engineer management, AI model management, token usage tracking, monthly quota monitoring, and an AI assistant that can retrieve information from the database through MCP tools.

---

## Contents

<details open>
<summary><strong>Explore PromptPulse</strong></summary>

- [Overview](#overview)
- [Screenshots](#screenshots)
- [Features](#features)
- [Smart Engineer Name Resolution](#smart-engineer-name-resolution)
- [How It Works](#how-it-works)
- [Technology Stack](#technology-stack)
- [Project Architecture](#project-architecture)
- [Getting Started](#getting-started)
- [API Reference](#api-reference)
- [Testing & Quality Assurance](#testing--quality-assurance)
- [Continuous Integration](#continuous-integration)
- [Configuration](#configuration)
- [Project Structure](#project-structure)
- [Known Limitations](#known-limitations)
- [License](#license)

</details>

---

## Overview

As engineering teams increasingly rely on AI-powered development tools, monitoring token consumption across different models becomes increasingly important.

**PromptPulse** is an AI usage monitoring platform built for **NovaStack**. It helps engineering teams track how developers consume tokens across AI models, monitor monthly quotas, and retrieve usage information through an AI-powered assistant.

Rather than offering only a traditional monitoring dashboard, PromptPulse combines:

- A Spring Boot REST API for managing engineers, AI models, and usage records.
- A web interface for monitoring and managing AI consumption.
- An AI assistant that answers natural-language questions using actual database information.
- A separate Model Context Protocol (MCP) server that provides the assistant with controlled access to usage data.
- Conversation memory and progressive response streaming.

The objective is simple: make AI usage visible, understandable, and easier to manage.

## Screenshots

### Dashboard

<p align="center">
  <img src="docs/assets/dashboard.png" alt="PromptPulse dashboard" width="850">
</p>


### Usage management

<p align="center">
  <img src="docs/assets/usage-management.png" alt="PromptPulse usage management" width="850">
</p>

### AI assistant

<p align="center">
  <img src="docs/assets/ai-assistant.png" alt="PromptPulse AI assistant" width="850">
</p>

### API documentation

<p align="center">
  <img src="docs/assets/swagger-ui.png" alt="PromptPulse Swagger UI" width="850">
</p>

---

## Features

<details open>
<summary><strong>Usage Monitoring</strong></summary>

- Record input and output token consumption.
- Associate usage records with engineers and AI models.
- Browse and manage usage history.
- Calculate monthly token consumption.
- Monitor monthly quotas and remaining tokens.
- Identify engineers approaching or exceeding their limits.
- View usage information for individual engineers.

</details>

<details>
<summary><strong>Engineer Management</strong></summary>

- Create engineer records.
- Update engineer information.
- Activate and deactivate engineers.
- View individual monthly quota information.
- Track token consumption across usage records.

</details>

<details>
<summary><strong>AI Model Management</strong></summary>

- Register AI models.
- Activate and deactivate models.
- Associate usage records with the models used.

</details>

<details>
<summary><strong>Usage Record Management</strong></summary>

- Create usage records.
- Edit existing records.
- Delete records.
- Associate records with engineers and AI models.
- Record token consumption and usage purpose.

</details>

<details>
<summary><strong>AI-Powered Assistant</strong></summary>

Ask questions in natural language instead of navigating through multiple dashboard pages.

Example questions:

- "How many tokens has Nour Ben Salem used this month?"
- "What is her monthly quota?"
- "How many tokens does she have remaining?"
- "Is she approaching her monthly limit?"
- "How many tokens did she consume in the previous month?"

The assistant retrieves information through MCP tools rather than relying on invented database values.

</details>

<details>
<summary><strong>Model Context Protocol Integration</strong></summary>

PromptPulse uses a separate Spring Boot MCP server to expose dedicated, read-only tools to the AI assistant.

| MCP tool | Responsibility |
|---|---|
| `findEngineer` | Resolve an engineer's name and identify possible matches. |
| `getMonthlyConsumedTokens` | Retrieve monthly token consumption, including a requested historical month. |
| `getMonthlyQuota` | Retrieve the engineer's current monthly quota. |
| `getMonthlyRemainingTokens` | Calculate remaining tokens for the current month. |
| `getMonthlyUsageStatus` | Retrieve the current monthly quota status. |

The assistant selects the relevant tool according to the user's question.

Historical month support is available for consumption queries through the `YYYY-MM` format. Quota, remaining-token, and status tools continue to use the current month.

</details>

<details>
<summary><strong>Conversation Memory & Streaming</strong></summary>

The AI assistant uses JDBC-backed conversation memory.

Each conversation is associated with a `conversationId`, allowing the assistant to retain relevant context across successive requests.

For example:

1. "How many tokens has Nour Ben Salem used this month?"
2. "What is her quota?"
3. "And how many does she have left?"

The assistant can reuse the engineer's identity established earlier in the conversation.

PromptPulse also supports Server-Sent Events (SSE). Instead of waiting for the entire answer, the client receives response chunks progressively.

</details>

<details>
<summary><strong>API Documentation</strong></summary>

The REST API is documented using OpenAPI and Springdoc.

The integrated Swagger UI provides:

- Endpoint descriptions.
- Request and response schemas.
- HTTP status codes.
- Error response documentation.
- Interactive API testing.

</details>

---

## Smart Engineer Name Resolution

An AI assistant that queries a database depends on identifying the correct engineer. A small spelling variation should not necessarily result in an unsuccessful lookup.

To improve name identification, PromptPulse implements a shared **EngineerResolver** service.

### Matching strategy

The resolver follows a progressive matching strategy:

1. **Normalization** — cleans the input before comparison.
2. **Exact matching** — checks whether the normalized name matches a database name.
3. **Partial matching** — identifies names containing the supplied name or all its words.
4. **Fuzzy matching** — estimates similarity using Levenshtein distance.

<details>
<summary><strong>Levenshtein similarity calculation</strong></summary>

Levenshtein distance measures the minimum number of single-character insertions, deletions, and substitutions required to transform one string into another.

The similarity score is calculated as:

\[
\text{Similarity} = 1 - \frac{\text{Distance}}{\text{MaxLength}}
\]

Where:

- `Distance` is the Levenshtein distance between the two normalized names.
- `MaxLength` is the length of the longer name.

The resolver uses two thresholds:

| Parameter | Value | Meaning |
|---|---:|---|
| Similarity threshold | 0.80 | Minimum similarity for a fuzzy candidate. |
| Ambiguity margin | 0.04 | Candidates this close to the best score are considered ambiguous. |

</details>

### Resolution statuses

Rather than automatically selecting a potentially incorrect engineer, the resolver returns a structured `Resolution` object containing a resolution status and possible engineer candidates.

| Status | Meaning |
|---|---|
| `EXACT_MATCH` | A unique exact match was found. |
| `PARTIAL_MATCH` | A unique partial match was found. |
| `POSSIBLE_MATCH` | A possible spelling correction was found. |
| `AMBIGUOUS` | Multiple candidates require clarification. |
| `NOT_FOUND` | No suitable candidate was found. |

The MCP tools use this result to distinguish a confirmed identity from a possible match. When the match is uncertain, the assistant should ask the user to confirm before retrieving usage information.

### Why this matters

Selecting the wrong engineer could expose another person's usage information. The resolver therefore aims to improve spelling tolerance without silently guessing when multiple candidates are plausible.

Dedicated unit tests cover exact, partial, fuzzy, ambiguous, and unsuccessful name resolution.

---

## How It Works

PromptPulse consists of two Spring Boot applications that communicate through the Model Context Protocol.

```mermaid
flowchart TD
    U[User] --> W[Web Interface]
    U --> A[AI Assistant]

    W --> R[REST API]
    A --> S[Spring AI ChatClient]

    S --> M[MCP Client]
    M --> T[MCP Server]

    T --> ER[EngineerResolver]
    T --> DB[(MySQL Database)]

    R --> DB

    S --> MEM[JDBC Conversation Memory]
    S --> O[Ollama - Qwen 3.5 9B]

    O --> S
    S --> A
```

### Main application — Port 8080

The main Spring Boot application is responsible for:

- REST API endpoints.
- Business logic and usage calculations.
- Engineer, model, and usage management.
- AI assistant requests.
- Conversation memory.
- SSE response streaming.
- Serving the static web interface.
- OpenAPI documentation.

### MCP server — Port 8081

The separate MCP server is responsible for:

- Exposing engineer lookup functionality.
- Resolving engineer names.
- Retrieving monthly token consumption.
- Retrieving monthly quotas.
- Calculating remaining tokens.
- Determining monthly usage status.

The MCP server uses read-only database operations for these tools.

### Database

Both applications connect to the same MySQL database.

The main application manages the domain entities and usage records, while the MCP server accesses the information required by its read-only tools.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| Spring Boot 4.2.0 | Backend framework |
| Spring Data JPA | Persistence layer |
| Spring Web MVC | REST API and web endpoints |
| Spring AI 2.1.0 | AI integration |
| Spring AI MCP | MCP client and server |
| Springdoc OpenAPI | API documentation and Swagger UI |
| MySQL 8.4 | Relational database |
| Hibernate | ORM |
| Ollama | Local LLM runtime |
| Qwen 3.5 9B | Conversational AI model |
| Reactor | Reactive streaming |
| Docker | Database containerization |
| Maven Wrapper | Dependency management and builds |
| JUnit 5 & Mockito | Automated testing |
| GitHub Actions | Continuous integration |

---

## Getting Started

### Prerequisites

Before running PromptPulse, make sure you have:

- Java Development Kit (JDK) 21.
- Docker Desktop with Docker Compose.
- Ollama installed and running.
- Git.
- The `qwen3.5:9b` model available through Ollama.

Maven does not need to be installed globally; both projects include their own Maven Wrapper.

### 1. Clone the repository

```bash
git clone https://github.com/MontassarKolsi/promptpulse.git
cd promptpulse
```

### 2. Configure environment variables

Copy the environment template.

**Windows (PowerShell):**

```powershell
Copy-Item .env.example .env
```

**Linux / macOS:**

```bash
cp .env.example .env
```

Configure the database credentials in `.env` according to the variables used by `docker-compose.yml`:

```dotenv
DB_ROOT_PASSWORD=your_root_password
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
```

Both Spring Boot applications read the database credentials from the repository-root `.env` file.


### 3. Start MySQL

From the repository root:

```bash
docker compose up -d
```

Verify that the database container is running:

```bash
docker ps
```

MySQL 8.4 is exposed on port `3306`, and the `promptpulse` database is created by Docker Compose.

### 4. Install the Ollama model

Make sure Ollama is installed and running, then pull the model:

```bash
ollama pull qwen3.5:9b
```

The main application uses the following model settings:

| Setting | Value |
|---|---|
| Model | `qwen3.5:9b` |
| Base URL | `http://localhost:11434` |
| Thinking mode | Disabled |
| Temperature | `0` |

These settings are configured in `promptpulse/src/main/resources/application.properties`.

### 5. Start the MCP server

Open a terminal from the repository root:

```bash
cd PromptPulseMcpServer
```

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

The MCP server listens on:

```text
http://localhost:8081
```

Its Streamable HTTP MCP endpoint is:

```text
http://localhost:8081/mcp
```

Wait until Spring Boot reports that the application has started.

### 6. Start the main application

Open another terminal from the repository root:

```bash
cd promptpulse
```

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

The main application listens on:

```text
http://localhost:8080
```

### 7. Open PromptPulse

| Resource | URL |
|---|---|
| Web interface | [http://localhost:8080](http://localhost:8080) |
| REST API | `http://localhost:8080/api` |
| Swagger UI | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| MCP endpoint | `http://localhost:8081/mcp` |

Make sure MySQL, Ollama, the MCP server, and the main application are running.

### Sample data

The application ships with a `data.sql` file in `promptpulse/src/main/resources/`.

It is executed automatically on startup because `spring.sql.init.mode=always` is configured.

The sample dataset inserts:

- Three engineers.
- Three AI models.
- Five access pairs.
- Five usage records dated today.

This allows the dashboard and quota views to display data immediately.

To disable automatic sample-data initialization, set:

```properties
spring.sql.init.mode=never
```

> **Database warning:** The current main-application configuration uses `spring.jpa.hibernate.ddl-auto=create`. This recreates the database tables on startup, so existing data can be lost. Do not use this configuration against a database containing information you need to preserve.

---

## API Reference

PromptPulse exposes a REST API through the main Spring Boot application.

<details open>
<summary><strong>Engineers</strong></summary>

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/engineers` | Retrieve all engineers. |
| `POST` | `/api/engineers` | Create an engineer. |
| `PUT` | `/api/engineers/{id}` | Update engineer information. |
| `PATCH` | `/api/engineers/{id}/status` | Activate or deactivate an engineer. |
| `GET` | `/api/engineers/{id}/quota` | Retrieve current monthly quota information. |

</details>

<details>
<summary><strong>AI Models</strong></summary>

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/models` | Retrieve all AI models. |
| `POST` | `/api/models` | Register a new model. |
| `PATCH` | `/api/models/{id}/status` | Activate or deactivate a model. |

</details>

<details>
<summary><strong>Usage Records</strong></summary>

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/usages` | Retrieve usage history. |
| `POST` | `/api/usages` | Record a new usage event. |
| `PUT` | `/api/usages/{id}` | Update a usage record. |
| `DELETE` | `/api/usages/{id}` | Delete a usage record. |

</details>

<details>
<summary><strong>AI Assistant</strong></summary>

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/ai/ask` | Submit a question to the AI assistant. |
| `GET` | `/api/ai/stream` | Stream an AI response using SSE. |

</details>

### Example: Record a usage event

`POST /api/usages`

Request body:

```json
{
  "engineerId": 1,
  "modelId": 1,
  "inputTokens": 1000,
  "outputTokens": 500,
  "purpose": "Code review"
}
```

### Example: Ask the AI assistant

`POST /api/ai/ask`

Request body:

```json
{
  "question": "How many tokens has Nour Ben Salem used this month?",
  "conversationId": "demo-session"
}
```

The response contains the generated answer:

```json
{
  "answer": "..."
}
```

### Example: Stream an AI response

`GET /api/ai/stream`

Query parameters:

- `question`
- `conversationId`

Example:

```text
/api/ai/stream?question=How%20many%20tokens%20has%20Nour%20Ben%20Salem%20used%3F&conversationId=demo-session
```

The endpoint returns `text/event-stream`.

### Interactive API documentation

For complete request and response schemas, documented status codes, error responses, and interactive endpoint testing, open:

[**Swagger UI — PromptPulse API**](http://localhost:8080/swagger-ui/index.html)

The OpenAPI specification is also available at:

`http://localhost:8080/v3/api-docs`

---

## Testing & Quality Assurance

Testing is an important part of PromptPulse. The project includes unit tests for the REST controllers, service layer, AI service interactions, streaming endpoint, MCP tools, and engineer-name resolution.

### Main application

The main application includes **68 regression tests** covering:

| Test class | Tests |
|---|---:|
| `EngineerControllerTest` | 7 |
| `ModelControllerTest` | 7 |
| `UsageControllerTest` | 10 |
| `AiControllerTest` | 2 |
| `AiStreamingControllerTest` | 2 |
| `UsageServiceTest` | 18 |
| `EngineerServiceTest` | 13 |
| `ModelServiceTest` | 6 |
| `PromptpulseApplicationTests` | 1 |
| `AiAssistantServiceTest` | 2 |
| **Total** | **68** |

Run the isolated regression suite from the `promptpulse` directory.

**Windows (PowerShell):**

```powershell
.\mvnw.cmd "-Dtest=EngineerControllerTest,ModelControllerTest,UsageControllerTest,AiControllerTest,AiStreamingControllerTest,UsageServiceTest,EngineerServiceTest,ModelServiceTest,AiAssistantServiceTest" clean test
```

**Linux / macOS:**

```bash
./mvnw "-Dtest=EngineerControllerTest,ModelControllerTest,UsageControllerTest,AiControllerTest,AiStreamingControllerTest,UsageServiceTest,EngineerServiceTest,ModelServiceTest,AiAssistantServiceTest" clean test
```

### MCP server

The MCP server includes **25 tests** covering:

| Test class | Tests |
|---|---:|
| `EngineerResolverTest` | 9 |
| `MonthlyUsageToolsTest` | 15 |
| Application context test | 1 |
| **Total** | **25** |

The tests cover:

- Exact, partial, fuzzy, and ambiguous name resolution.
- Monthly token consumption.
- Historical month consumption queries.
- Quota and remaining-token calculations.
- Usage status.
- Error handling.

Run the isolated resolver and MCP tool tests from the `PromptPulseMcpServer` directory.

**Windows (PowerShell):**

```powershell
.\mvnw.cmd "-Dtest=EngineerResolverTest,MonthlyUsageToolsTest" clean test
```

**Linux / macOS:**

```bash
./mvnw "-Dtest=EngineerResolverTest,MonthlyUsageToolsTest" clean test
```

### Full verification

To run the complete build and test suite for either application, execute the following command from that application's directory:

```bash
./mvnw clean verify
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean verify
```

The full verification process includes compilation, automated tests, and Maven verification.

### Testing approach

The automated tests use JUnit 5 and Mockito to isolate application behavior and avoid requiring live external services for ordinary unit testing.

Live functional verification is a separate step for checking:

- Main application to MCP server communication.
- Actual database-backed usage retrieval.
- AI tool selection and responses.
- Conversation memory across requests.
- SSE streaming with the live AI service.

> Unit-test success does not, by itself, prove that Ollama, MCP communication, and database-backed conversation memory work correctly together.

---

## Continuous Integration

PromptPulse uses **GitHub Actions** to automatically build and test both Spring Boot applications.

The workflow is defined in:

```text
.github/workflows/ci.yml
```

It runs automatically on:

- Pushes to the repository.
- Pull requests targeting the repository.

### CI pipeline

The workflow performs the following steps:

1. Checks out the repository.
2. Sets up Java 21.
3. Starts a MySQL 8.4 service container.
4. Packages the MCP server.
5. Starts the MCP server for the main application's tests.
6. Builds and tests the main PromptPulse application.
7. Stops the MCP server.
8. Builds and tests the MCP server independently.

The workflow uses the Maven Wrappers included in the repository and does not depend on a globally installed Maven installation.

### Build status

The badge at the top of this README displays the status of the latest workflow run.

[**View GitHub Actions runs →**](https://github.com/MontassarKolsi/promptpulse/actions)

---

## Configuration

The main application and MCP server have separate Spring configuration files.

| Application | Configuration |
|---|---|
| Main application | `promptpulse/src/main/resources/application.properties` |
| MCP server | `PromptPulseMcpServer/src/main/resources/application.properties` |

Important configuration values include:

| Property | Main application | MCP server |
|---|---|---|
| Server port | `8080` | `8081` |
| Database | MySQL `promptpulse` | MySQL `promptpulse` |
| Database URL | `jdbc:mysql://localhost:3306/promptpulse` | Same database |
| Hibernate schema strategy | `create` | `none` |
| AI model | `qwen3.5:9b` | Not required |

Database credentials are supplied through environment variables loaded from the repository-root `.env` file.

The MCP server does not need an Ollama connection: it exposes database tools to the main application's AI assistant.

---

## Project Structure

```text
PromptPulse/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── docs/
│   └── assets/
│       ├── promptpulse-banner.png
│       ├── dashboard.png
│       ├── usage-management.png
│       ├── ai-assistant.png
│       └── swagger-ui.png
│
├── promptpulse/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/novastack/promptpulse/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── exception/
│   │   │   │   ├── model/
│   │   │   │   ├── repository/
│   │   │   │   ├── service/
│   │   │   │   └── PromptpulseApplication.java
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── static/
│   │   │       │   ├── index.html
│   │   │       │   ├── css/
│   │   │       │   └── js/
│   │   │       ├── application.properties
│   │   │       └── data.sql
│   │   │
│   │   └── test/java/com/novastack/promptpulse/
│   │       ├── controller/
│   │       └── service/
│   │
│   ├── pom.xml
│   └── mvnw
│
├── PromptPulseMcpServer/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/novastack/promptpulse/mcpserver/
│   │   │   │   ├── model/
│   │   │   │   ├── repository/
│   │   │   │   ├── service/
│   │   │   │   └── tools/
│   │   │   │
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   │
│   │   └── test/java/com/novastack/promptpulse/mcpserver/
│   │       ├── service/
│   │       └── tools/
│   │
│   ├── pom.xml
│   └── mvnw
│
├── .env.example
├── .gitignore
├── docker-compose.yml
├── LICENSE
└── README.md
```

---

## Known Limitations

- The assistant's ability to interpret natural-language questions depends on the selected language model.
- The assistant relies on the availability of the Ollama runtime and the MCP server for database-backed answers.
- Unit tests use mocked external dependencies; live integration behavior must be verified separately.
- The current database initialization strategy recreates tables on main application startup and is intended for the project's development and demonstration setup, not production data preservation.

---

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

<p align="center">
  <strong>PromptPulse — Make AI usage visible.</strong>
</p>