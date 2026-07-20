# CloudPulse — Cloud Service Health Monitoring & Alert Dashboard

CloudPulse is a full-stack Java application that monitors the availability and
response time of application services. It periodically performs real HTTP health
checks against registered services, classifies each service as **Unknown,
Healthy, Degraded, Down, or Recovered**, raises alerts on unhealthy transitions,
and displays everything through a React dashboard.

> Student-scale observability project for **CSYE 6300 — Summer 2026, Group 3**.
> It is intentionally a learning project, not a replacement for commercial
> platforms such as Datadog or New Relic.

## Team — Group 3 (CloudPulse Team)

| Member | Area |
|---|---|
| Katha Patel | Monitoring engine & demo services (Factory Method, Abstract Factory, Decorator) |
| Ashwin S Thankachan | Health evaluation & lifecycle (Strategy, State, Singleton) |
| Meet Patel | Processing & alert workflow (Chain of Responsibility, Command, Simple Factory) |
| Pavithra Prasad | React dashboard & service registration (Observer, MVC, Builder) |

## Tech Stack

- **Backend:** Java SE JDK 22, Spring Boot, Spring Web, Spring Scheduler, Spring Data JPA, Maven
- **Frontend:** React, TypeScript, Vite
- **Data & Infra:** PostgreSQL, Docker Compose
- **Testing & Docs:** JUnit 5, Mockito, Spring Boot integration tests, OpenAPI/Swagger

## Planned Project Structure

```
csye6300-summer26-group3-final-project/
├─ docs/               # Milestone proposals, diagrams
├─ backend/            # Spring Boot API (Maven)
├─ frontend/           # React + TypeScript + Vite dashboard
├─ demo-services/      # Three minimal Spring Boot services used for demos
└─ docker-compose.yml  # Local PostgreSQL (and optional packaging)
```

> Not all directories exist yet — the project is under active development toward
> Milestone 2. See [`docs/milestone-1-proposal.md`](docs/milestone-1-proposal.md)
> for the full plan, ER diagram, and design patterns.

## Getting Started

> These steps describe the intended setup. Some components are still being built.

### Prerequisites
- JDK 22
- Node.js 18+ and npm
- Docker & Docker Compose (for PostgreSQL)

### 1. Start the database
```bash
docker compose up -d
```

### 2. Run the backend
```bash
cd backend
./mvnw spring-boot:run
```

### 3. Run the frontend
```bash
cd frontend
npm install
npm run dev
```

The dashboard will be available at the URL printed by Vite (typically
`http://localhost:5173`).

## Documentation

- [Milestone 1 Proposal](docs/milestone-1-proposal.md) — problem statement,
  ER diagram, and the design patterns implemented in this project.

## Repository

https://github.com/KathaPatel29/csye6300-summer26-group3-final-project
