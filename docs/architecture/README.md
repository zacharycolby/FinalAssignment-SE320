SE320 - Assignment3 - Oscar Saavedra and Zachary Colby

* Disclaimer, AI was used to assist in the completion of this assignment

# Architecture — Digital Therapy Assistant

## System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                        Client Layer                         │
│   React SPA (port 3000)  ──proxy──▶  REST API (port 8080)  │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                      Spring Boot Backend                     │
│                                                             │
│  ┌──────────────┐  ┌──────────────┐  ┌───────────────────┐ │
│  │  Controllers │  │   Services   │  │  MCP Server       │ │
│  │  (REST API)  │─▶│  (Business)  │◀─│  (17 Tools,       │ │
│  └──────────────┘  └──────┬───────┘  │   10 Resources)   │ │
│                           │          └───────────────────┘ │
│  ┌──────────────┐  ┌──────▼───────┐                        │
│  │  JWT Auth    │  │ Repositories │                        │
│  │  (JwtFilter) │  │  (Spring JPA)│                        │
│  └──────────────┘  └──────┬───────┘                        │
│                           │                                 │
│  ┌────────────────────────▼──────────────────────────────┐ │
│  │                  AI Layer (Spring AI)                  │ │
│  │   AiService ──▶ AnthropicChatModel ──▶ Claude API     │ │
│  └───────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                              │
                    ┌─────────▼─────────┐
                    │    PostgreSQL DB   │
                    └───────────────────┘
```

## Package Structure

```
com.digitaltherapy/
├── config/          # Security, OpenAPI, JWT, MCP config
├── controller/      # REST controllers (Auth, Session, Diary, Crisis, Progress)
├── dto/             # Request/response DTOs (TherapyDtos, AuthDtos)
├── entity/          # JPA entities (User, TherapySession, DiaryEntry, …)
├── mcp/             # MCP server — tools (TherapyMcpServer) and resources/prompts
├── repository/      # Spring Data JPA repositories
├── security/        # JWT filter, UserDetailsService
└── service/         # Business logic (Auth, Diary, Crisis, Progress, Session, AI)
```

## Key Design Decisions

**Lazy MCP injection** — `TherapyMcpServer` uses `@Lazy` on all service dependencies to break the Spring circular dependency: `McpConfig → TherapyMcpServer → *Service → AiService → AnthropicChatModel → ToolCallbackProvider → McpConfig`.

**JWT stateless auth** — All API endpoints (except `/api/auth/**`) require a Bearer token. `JwtAuthFilter` validates and injects the `SecurityContext` on every request.

**AI-assisted diary analysis** — On every `DiaryEntry` creation, `AiService.analyzeThought()` calls Claude synchronously to identify cognitive distortions and generate reframing prompts, which are persisted alongside the entry.

---

## MCP Tools & Resources

### Tools (17)

| Tool | Description |
|---|---|
| `start_session` | Start a new CBT session for a user |
| `chat_in_session` | Send a message in an active session |
| `end_session` | End a session and generate a summary |
| `get_session_history` | Get full chat transcript for a session |
| `list_sessions` | List all sessions for a user |
| `create_diary_entry` | Create a thought diary entry with AI analysis |
| `get_diary_entries` | List all diary entries for a user |
| `delete_diary_entry` | Delete a diary entry |
| `detect_crisis` | Analyze text for crisis indicators |
| `get_coping_strategies` | List all coping strategies |
| `get_safety_plan` | Get a user's safety plan |
| `update_safety_plan` | Create or update a safety plan |
| `get_weekly_progress` | Weekly progress metrics |
| `analyze_thought` | Deep CBT analysis of a thought with distortion breakdown |
| `suggest_reframing` | Generate reframing questions for a thought |
| `get_insights` | Summarize diary insights for a user |
| `get_session_library` | List all available CBT session modules |

### Resources (10)

| URI | Description |
|---|---|
| `therapy://diary/{userId}` | All diary entries for a user |
| `therapy://diary/entry/{entryId}` | Single diary entry by ID |
| `therapy://sessions/{userId}` | All sessions for a user |
| `therapy://sessions/detail/{sessionId}` | Single session transcript |
| `therapy://progress/{userId}` | Weekly progress metrics |
| `therapy://safety-plan/{userId}` | User's safety plan |
| `therapy://coping-strategies` | All coping strategies |
| `therapy://crisis/resources` | Emergency hotlines and contacts |
| `therapy://modules` | All available CBT modules |
| `therapy://distortions` | All cognitive distortion definitions |

### Prompts (3)

| Prompt | Description |
|---|---|
| `thought_analysis` | Analyze a thought record using CBT principles |
| `session_summary` | Summarize a completed therapy session |
| `weekly_check_in` | Personalized weekly check-in message |

---

## Data Model

```
User ──┬── TherapySession ──── ChatMessage
       ├── DiaryEntry ──────── (distortions: JSON)
       └── SafetyPlan

CopingStrategy   (global, not per-user)
CognitiveDistortion  (global reference data)
SessionModule    (global CBT module library)
```

## Security

- Passwords hashed with BCrypt
- JWT signed with HS256, configurable expiry
- Refresh tokens supported
- All MCP endpoints protected by the same JWT filter
- CORS configured for `http://localhost:3000` in dev
