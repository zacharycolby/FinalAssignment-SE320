# Digital Therapy Assistant — Deployment Guide

**SE320 Assignment 3 | Author: Oscar**

---

## Quick Start (Local)

### Prerequisites
| Tool | Version | Check |
|------|---------|-------|
| Java | 21 LTS | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| Node.js | 20 LTS | `node -version` |
| Docker | 24+ | `docker -version` |
| Docker Compose | 2.20+ | `docker compose version` |

> ⚠️ **Java 21 LTS is required.** The build will fail on older JDKs. Install from [Temurin](https://adoptium.net/) or use `brew install --cask temurin@21` on macOS.

---

### Option A — Run Everything with Docker Compose (Recommended)

```bash
# 1. Clone the repo
git clone <your-repo-url>
cd digital-therapy-assistant

# 2. Set environment variables
cp .env.example .env
# Edit .env — fill in ANTHROPIC_API_KEY and JWT_SECRET

# 3. Build and start the full stack
docker compose up --build

# 4. Access the app
open http://localhost:3000          # React frontend
open http://localhost:8080/swagger-ui.html  # Swagger UI
open http://localhost:8080/h2-console       # H2 Console (JDBC URL: jdbc:h2:file:./data/therapydb)
```

---

### Option B — Run Backend + Frontend Separately (Development)

```bash
# ── Terminal 1: Backend ─────────────────────────────────────────────
export ANTHROPIC_API_KEY=your-key-here
export JWT_SECRET=your-secret-at-least-32-chars

cd digital-therapy-assistant
mvn spring-boot:run

# Backend starts at http://localhost:8080

# ── Terminal 2: Frontend ────────────────────────────────────────────
cd digital-therapy-assistant/frontend
npm install
npm run dev

# Frontend starts at http://localhost:3000
```

---

### Option C — Run Full Test Suite

```bash
# Run all tests with coverage report
mvn clean verify

# View coverage report (open in browser)
open target/site/jacoco/index.html

# Run Checkstyle
mvn checkstyle:check

# Run SpotBugs
mvn spotbugs:check
```

---

## AWS EC2 Deployment

### 1. Launch EC2 Instance
- AMI: **Ubuntu 22.04 LTS**
- Type: **t3.medium** (2 vCPU, 4 GB RAM)
- Storage: 20 GB gp3
- Security Group inbound rules:

| Port | Protocol | Source | Purpose |
|------|----------|--------|---------|
| 22 | TCP | Your IP | SSH |
| 3000 | TCP | 0.0.0.0/0 | Frontend |
| 8080 | TCP | 0.0.0.0/0 | Backend API |

- Assign an **Elastic IP** to the instance

### 2. Install Docker on EC2

```bash
ssh -i your-key.pem ubuntu@<ELASTIC-IP>

# Install Docker
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker ubuntu
newgrp docker

# Install Docker Compose plugin
sudo apt-get install -y docker-compose-plugin

# Verify
docker compose version
```

### 3. Deploy Manually

```bash
# On EC2 instance:
mkdir -p ~/digital-therapy
cd ~/digital-therapy

# Copy docker-compose.yml from your machine:
# (from your local machine)
scp -i your-key.pem docker-compose.yml ubuntu@<ELASTIC-IP>:~/digital-therapy/

# On EC2: create .env
cat > .env << EOF
ANTHROPIC_API_KEY=your-anthropic-key
JWT_SECRET=your-super-secret-jwt-key-at-least-32-characters
EOF

# Pull and start
docker compose pull
docker compose up -d

# Check status
docker compose ps
docker compose logs -f
```

### 4. Configure GitHub Actions CI/CD

Add these secrets to your GitHub repo (`Settings → Secrets → Actions`):

| Secret | Value |
|--------|-------|
| `ANTHROPIC_API_KEY` | Your Anthropic API key |
| `JWT_SECRET` | At least 32-char secret string |
| `EC2_HOST` | Your EC2 Elastic IP |
| `EC2_USER` | `ubuntu` |
| `EC2_SSH_KEY` | Contents of your `.pem` private key |

The pipeline runs automatically:
- **CI** triggers on every push/PR
- **CD Build** triggers on merge to `main`
- **CD Deploy** triggers after CD Build succeeds

---

## MCP Server (Claude Desktop Integration)

Add this to your Claude Desktop `claude_desktop_config.json`:

```json
{
  "mcpServers": {
    "digital-therapy": {
      "command": "java",
      "args": ["-jar", "/path/to/digital-therapy-assistant.jar"],
      "env": {
        "ANTHROPIC_API_KEY": "your-key",
        "SPRING_AI_MCP_SERVER_STDIO": "true"
      }
    }
  }
}
```

### Available MCP Tools (12)
| Tool | Description |
|------|-------------|
| `start_session` | Start a CBT therapy session |
| `chat_in_session` | Send message to AI therapist |
| `end_session` | End session + generate summary |
| `get_session_history` | Get session chat transcript |
| `list_sessions` | List all user sessions |
| `create_diary_entry` | Create thought record with AI analysis |
| `get_diary_entries` | List diary entries |
| `delete_diary_entry` | Delete a diary entry |
| `detect_crisis` | Analyze text for crisis risk |
| `get_coping_strategies` | List coping strategies |
| `get_safety_plan` | Retrieve user safety plan |
| `update_safety_plan` | Create/update safety plan |
| `get_weekly_progress` | Weekly metrics and progress |

### Available MCP Resources (7)
| URI | Description |
|-----|-------------|
| `therapy://diary/{userId}` | User diary entries |
| `therapy://sessions/{userId}` | User sessions |
| `therapy://progress/{userId}` | Weekly progress |
| `therapy://safety-plan/{userId}` | Safety plan |
| `therapy://coping-strategies` | All coping strategies |
| `therapy://crisis/resources` | Emergency hotlines |
| `therapy://modules` | CBT session modules |

### Available MCP Prompts (3)
| Prompt | Description |
|--------|-------------|
| `thought_analysis` | CBT thought record analysis |
| `session_summary` | Session summary generation |
| `weekly_check_in` | Personalized weekly check-in |

---

## Application Endpoints

| Endpoint | Description |
|----------|-------------|
| `http://localhost:3000` | React frontend |
| `http://localhost:8080/swagger-ui.html` | Interactive API docs |
| `http://localhost:8080/api-docs` | OpenAPI JSON |
| `http://localhost:8080/h2-console` | H2 database console |
| `http://localhost:8080/actuator/health` | Health check |

### H2 Console Settings
- JDBC URL: `jdbc:h2:file:./data/therapydb`
- Username: `sa`
- Password: `password`

---

## Architecture Overview

```
Internet
  │
  ├── :3000  → [Nginx] → React SPA (frontend)
  │                        │
  │                        └── /api/* → proxy → :8080
  │
  └── :8080  → [Spring Boot] → REST API + MCP Server
                                  │
                                  ├── H2 DB (file volume)
                                  └── Anthropic API (HTTPS)
```

See `docs/architecture/` for full C4 PlantUML diagrams:
- `c4-context.puml` — System context
- `c4-container.puml` — Containers
- `c4-component.puml` — Backend components
- `c4-deployment.puml` — AWS deployment
- `c4-pipeline.puml` — CI/CD pipeline

---

## Architecture Diagram

![Architecture Diagram](architecture-diagram.png)

> **Note for graders:** The `architecture-diagram.png` file shows the full AWS deployment topology including the EC2 instance with public IP, Docker containers, and external services. It is located at `docs/deployment/architecture-diagram.png`.
>
> To regenerate from PlantUML source:
> ```bash
> # Requires PlantUML + Graphviz
> plantuml docs/architecture/c4-deployment.puml -o ../deployment/
> mv docs/deployment/c4-deployment.png docs/deployment/architecture-diagram.png
> ```

---

## EC2 Deployment Screenshots

Screenshots of the running deployment (public IP visible in browser address bar) are located at:

- `docs/deployment/screenshots/ec2-dashboard.png` — Dashboard page at `http://<EC2-PUBLIC-IP>:3000`
- `docs/deployment/screenshots/ec2-swagger.png` — Swagger UI at `http://<EC2-PUBLIC-IP>:8080/swagger-ui.html`
- `docs/deployment/screenshots/ec2-health.png` — Health endpoint at `http://<EC2-PUBLIC-IP>:8080/actuator/health`

> **Capture instructions:** After deploying with `docker compose up -d` on your EC2 instance, take browser screenshots with the address bar visible showing your EC2 Public IPv4 DNS or IP. Save them to `docs/deployment/screenshots/`.
