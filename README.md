# PromptPulse — NovaStack AI Usage Monitor

PromptPulse tracks how NovaStack engineers consume tokens on AI models
(ChatGPT, Claude, DeepSeek), monitors their monthly quotas, and lets them
ask an AI assistant questions about their usage.

This repository contains two Maven projects:

  promptpulse/            Spring Boot REST API + web interface (port 8080)
  PromptPulseMcpServer/   MCP server exposing a monthly usage tool (port 8081)

## Technologies

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- Spring Web REST
- Spring AI 2.1.0
- MySQL 8.4
- Docker
- Ollama / Qwen3 0.6B
- MCP

## Features

- REST API over JPA entities Engineer, LlmModel, UsageLog
- Monthly quota calculation with Normal / Near limit / Reached status
- AI assistant with JDBC-backed conversation memory
- Server-Sent Events streaming endpoint
- MCP tool `getMonthlyUsage` queried by the assistant
- Simple static web interface served by Spring Boot

## Requirements

Java 17 or newer, Docker, and Ollama with the qwen3:0.6b model.

## Getting started

1. Clone the repository and move into it:

       git clone https://github.com/MontassarKolsi/promptpulse
       cd promptpulse

2. Copy the environment template and fill in your database credentials:

       cp .env.example .env

   The file contains DB_USERNAME and DB_PASSWORD. Both projects read these
   from the .env file at the repository root.

3. Start MySQL and Ollama:

       docker compose up -d

   MySQL is exposed on port 3306 and creates the `promptpulse` database.
   Ollama is exposed on port 11434. Pull the model once:

       ollama pull qwen3:0.6b

4. Start the MCP server in its own terminal:

       cd PromptPulseMcpServer
       ./mvnw spring-boot:run

   Wait for "Started PromptPulseMcpServerApplication" and the log line that
   registers the getMonthlyUsage tool on http://localhost:8081/mcp.

5. Start the main application in another terminal:

       cd promptpulse
       ./mvnw spring-boot:run

6. Open http://localhost:8080 in a browser.

## Sample data

The application ships with a data.sql file in
`promptpulse/src/main/resources/`. It is executed automatically on startup
because `spring.sql.init.mode=always` is set. It inserts three engineers,
three models, five access pairs and five usage records dated today, so the
dashboard and quota views are populated immediately.

To disable this behaviour, set `spring.sql.init.mode=never` in
`application.properties`. To start from a clean database, change
`spring.jpa.hibernate.ddl-auto` to `create` and restart — the tables are
recreated and reseeded.

## API endpoints

    GET  /api/engineers              list engineers
    GET  /api/engineers/{id}/quota   current month quota status
    GET  /api/models                 list AI models
    GET  /api/usages                 usage history
    POST /api/usages                 record a new usage event
    POST /api/ai/ask                 ask the assistant (JSON body)
    GET  /api/ai/stream              stream the assistant response (SSE)

Sample POST /api/usages body:

    {
      "engineerId": 1,
      "modelId": 1,
      "inputTokens": 1000,
      "outputTokens": 500,
      "purpose": "Code review"
    }


## Project layout

    promptpulse/
      src/main/java/com/novastack/promptpulse/
        controller/   REST endpoints
        dto/          request and response records
        exception/    central error handling
        model/        JPA entities
        repository/   Spring Data repositories
        service/      business logic and AI assistant
      src/main/resources/
        application.properties
        data.sql
        static/       web interface (index.html, css, js)

    PromptPulseMcpServer/
      src/main/java/com/novastack/promptpulse/mcpserver/
        model/        read-only Engineer and UsageLog entities
        repository/   read-only repositories
        tools/        MonthlyUsageTools with @McpTool

## Notes on Ollama

The main application uses qwen3:0.6b with thinking mode disabled and
temperature set to 0. These settings help the small model call the MCP tool
reliably. They are configured in
`promptpulse/src/main/resources/application.properties`.

## License

MIT — see [LICENSE](LICENSE)