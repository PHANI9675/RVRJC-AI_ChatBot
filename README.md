# RVRJC AI Chatbot

AI-powered college enquiry chatbot for **RVR & JC College of Engineering, Guntur**.

Built with: **Java 17 + Spring Boot 3.3 · Google Gemini 2.0 Flash · RAG (vector similarity) · MySQL · Vanilla JS**

---

## Architecture

```
Browser  ──POST /api/chat──►  ChatController
                                   │
                          ChatService (orchestrator)
                         /         │          \
                RagService    GeminiService   ChatMessageRepository
                    │               │               │
          EmbeddingService    Gemini API        MySQL DB
                    │
          Gemini Embedding API
                    │
          (In-memory vector store built at startup
           from knowledge/rvrjc_college.txt)
```

**RAG Flow:**
1. At startup, `RagService` chunks `rvrjc_college.txt` into ~500-char segments and embeds each via Gemini `text-embedding-004`.
2. On every user message, the query is embedded and cosine-similarity searched against the vector store.
3. Top-4 matching chunks are injected as context into the Gemini prompt.
4. Gemini 2.0 Flash generates the final answer, grounded in retrieved knowledge.

---

## Prerequisites

| Tool | Version |
|------|---------|
| JDK  | 17+     |
| Maven | 3.8+ (or use `./mvnw`) |
| MySQL | 8.0+ |
| Gemini API Key | [Get free key](https://aistudio.google.com/app/apikey) |

---

## Quick Start

### 1. Create MySQL database
```sql
CREATE DATABASE rvrjc_chatbot;
```
*(Spring Boot will auto-create tables on first run via `ddl-auto=update`.)*

### 2. Set environment variables

**Windows PowerShell:**
```powershell
$env:GEMINI_API_KEY = "your-gemini-api-key-here"
$env:DB_USERNAME    = "root"
$env:DB_PASSWORD    = "your-mysql-password"
# DB_URL defaults to jdbc:mysql://localhost:3306/rvrjc_chatbot?...
```

**Linux / macOS:**
```bash
export GEMINI_API_KEY="your-gemini-api-key-here"
export DB_USERNAME="root"
export DB_PASSWORD="your-mysql-password"
```

### 3. Build and run
```bash
cd backend
mvn spring-boot:run
# or: mvnw spring-boot:run  (uses bundled Maven)
```

### 4. Open the chatbot
Navigate to **http://localhost:8080** in your browser.

---

## Without MySQL (H2 in-memory, dev only)

In `application.properties`, comment out the MySQL lines and uncomment:
```properties
spring.datasource.url=jdbc:h2:mem:rvrjcdb;DB_CLOSE_DELAY=-1
spring.datasource.driver-class-name=org.h2.Driver
spring.h2.console.enabled=true
```
Then set only `GEMINI_API_KEY`.

---

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/chat` | Send a message; returns AI reply |
| `GET` | `/api/chat/history/{sessionId}` | Get conversation history |
| `GET` | `/api/chat/session/new` | Generate a new session ID |
| `DELETE` | `/api/chat/session/{sessionId}` | Clear a session |
| `GET` | `/api/chat/health` | Health check |

**POST /api/chat body:**
```json
{ "sessionId": "optional-uuid", "message": "What courses does RVRJC offer?" }
```

---

## Extending the Knowledge Base

Edit `backend/src/main/resources/knowledge/rvrjc_college.txt` and restart the server. The RAG vector store rebuilds automatically on startup.

---

## Project Structure

```
RVRJC-AI-Chatbot/
└── backend/
    ├── pom.xml
    └── src/main/
        ├── java/com/rvrjc/chatbot/
        │   ├── RvrjcChatbotApplication.java
        │   ├── config/        CorsConfig, AppConfig
        │   ├── controller/    ChatController
        │   ├── dto/           ChatRequest, ChatResponse, HistoryResponse
        │   ├── entity/        ChatMessage
        │   ├── repository/    ChatMessageRepository
        │   └── service/
        │       ├── EmbeddingService  (Gemini text-embedding-004)
        │       ├── RagService        (chunking + cosine similarity)
        │       ├── GeminiService     (Gemini 2.0 Flash chat)
        │       └── ChatService       (orchestration + history)
        └── resources/
            ├── application.properties
            ├── knowledge/rvrjc_college.txt   ← RAG knowledge base
            └── static/                        ← Frontend (HTML/CSS/JS)
```
