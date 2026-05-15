# Digital Therapy Assistant

[![CI](https://github.com/your-org/digital-therapy-assistant/actions/workflows/ci.yml/badge.svg)](https://github.com/your-org/digital-therapy-assistant/actions/workflows/ci.yml)
[![CD](https://github.com/your-org/digital-therapy-assistant/actions/workflows/cd.yml/badge.svg)](https://github.com/your-org/digital-therapy-assistant/actions/workflows/cd.yml)
[![Coverage](https://img.shields.io/badge/coverage-80%25-brightgreen)](docs/architecture/README.md)
[![Java](https://img.shields.io/badge/Java-21-blue)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-brightgreen)](https://spring.io/projects/spring-boot)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> A CBT-based digital therapy assistant powered by Spring Boot, Spring AI, and Anthropic Claude — exposing therapy workflows as MCP tools and resources.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Running Locally](#running-locally)
- [API Reference](#api-reference)
- [MCP Tools & Resources](#mcp-tools--resources)
- [Testing](#testing)
- [Deployment](#deployment)

---

## Overview

Digital Therapy Assistant guides users through Cognitive Behavioural Therapy (CBT) exercises via structured sessions, a thought diary, crisis detection, and progress tracking. The backend exposes all functionality as MCP (Model Context Protocol) tools so an AI agent can orchestrate therapy workflows programmatically.

## Architecture

See [docs/architecture/README.md](docs/architecture/README.md) for the full system design.

**Tech stack:**

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.4.5, Java 21 |
| AI | Spring AI 1.0.0, Anthropic Claude |
| MCP | Spring AI MCP Server (WebMVC) |
| Database | PostgreSQL (prod), H2 (test) |
| Auth | JWT (JJWT 0.12.6) |
| Frontend | React 18, Vite, Tailwind CSS |
| Coverage | JaCoCo ≥ 80% |

## Prerequisites

- Java 21+
- Maven 3.9+
- PostgreSQL 15+ (or use the H2 in-memory profile for dev)
- Node.js 20+ (frontend)
- An Anthropic API key

## Running Locally

```bash
# 1. Set your API key
export SPRING_AI_ANTHROPIC_API_KEY=sk-ant-...

# 2. Start the backend
mvn spring-boot:run

# 3. Start the frontend (separate terminal)
cd frontend
npm install
npm run dev
```

Backend runs on `http://localhost:8080`. Frontend runs on `http://localhost:3000` and proxies API calls to the backend.

## API Reference

Full Swagger UI: `http://localhost:8080/swagger-ui.html`

Key endpoints:

| Method | Path | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT |
| GET | `/api/sessions/modules` | List CBT modules |
| POST | `/api/sessions/start` | Start a session |
| POST | `/api/sessions/{id}/chat` | Chat in a session |
| POST | `/api/diary` | Create diary entry |
| GET | `/api/progress/weekly` | Weekly progress |
| POST | `/api/crisis/detect` | Crisis detection |

## MCP Tools & Resources

See [docs/architecture/README.md](docs/architecture/README.md#mcp-tools--resources) for the full list of 17 tools and 10 resources.

## Testing

```bash
# Run tests with coverage report
mvn verify

# Open coverage report
open target/site/jacoco/index.html
```

## Deployment

See [docs/deployment/DEPLOYMENT.md](docs/deployment/DEPLOYMENT.md).

> **Note:** Replace `your-org/digital-therapy-assistant` in the badge URLs above with your actual GitHub repository path.
