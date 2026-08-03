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
| Katha Patel | Monitoring engine & demo services (Factory Method, Adapter, Decorator) |
| Ashwin S Thankachan | Health evaluation & lifecycle (Strategy, State) |
| Meet Patel | Processing & alert workflow (Chain of Responsibility, Command) |
| Pavithra Prasad | React dashboard & service registration (Observer, MVC) |

## Tech Stack

- **Backend:** Java SE JDK 22, Spring Boot, Spring Web, Spring Scheduler, Spring Data JPA, Maven
- **Frontend:** React, TypeScript, Vite
- **Data & Infra:** PostgreSQL, Docker Compose
- **Testing & Docs:** JUnit 5, Mockito, Spring Boot integration tests, OpenAPI/Swagger

## Project Structure

```
csye6300-summer26-group3-final-project/
├─ docs/               # Milestone proposals, diagrams
├─ backend/            # Spring Boot API (Maven, includes ./mvnw)
├─ demo-services/      # Three minimal Spring Boot services used for demos
│  ├─ demo-standard/   # {"status":"UP", "responseTimeMs": ...} shape, port 8081
│  ├─ demo-legacy/      # {"result":"ok", "latency": ...} shape, port 8082
│  └─ demo-flaky/       # randomly slow / down / healthy, port 8083
├─ frontend/           # React + TypeScript + Vite dashboard (service management UI)
└─ docker-compose.yml  # Postgres + backend, for a Dockerized local run
```

> Alert and event-history views, browser-level frontend tests, and a
> frontend service in `docker-compose.yml` are still planned for the final
> submission. See [`docs/milestone-1-proposal.md`](docs/milestone-1-proposal.md)
> for the full plan, UML/ER diagrams, and design patterns.

## Getting Started

### Prerequisites
- JDK 22 (or later)
- That's it — you do **not** need Maven installed. Every module
  (`backend/`, each `demo-services/*`) includes its own wrapper
  (`./mvnw` on macOS/Linux, `mvnw.cmd` on Windows), which downloads the
  correct Maven version on first run.

### 1. Run the backend
```bash
cd backend
./mvnw spring-boot:run
```
Runs against an in-memory H2 database by default (`dev` profile) — no
Postgres or Docker required to try it locally.
- API: `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 2. (Optional) Run a demo service to see monitoring in action
Each demo service exposes a `/health` endpoint the backend's `HttpServiceMonitor`
can poll. Start whichever ones you want to test against, each in its own terminal:
```bash
cd demo-services/demo-standard && ./mvnw spring-boot:run   # port 8081
cd demo-services/demo-legacy   && ./mvnw spring-boot:run   # port 8082
cd demo-services/demo-flaky    && ./mvnw spring-boot:run   # port 8083
```

### 3. Frontend
```bash
cd frontend
npm install
npm run dev
```
- Dashboard: `http://localhost:5173` (talks to the backend at `http://localhost:8080`)
- Currently supports: viewing the service list, summary cards, and status
  badges, and registering/editing/deleting services.
- Not yet in the UI (use Swagger for these until the final submission):
  manual checks, enable/disable, evaluation-policy changes, alert
  acknowledge/resolve, and health-check/status-event history.

### 4. (Alternative) Run everything with Docker Compose
This builds the backend image and starts it alongside PostgreSQL, using the
`docker` Spring profile instead of the in-memory H2 database:
```bash
docker compose up --build
```
- API: `http://localhost:8080`
- PostgreSQL: `localhost:5432` (db `cloudpulse`, user/pass `cloudpulse`/`cloudpulse`)

Stop everything with `docker compose down` (add `-v` to also drop the
Postgres data volume).

## Documentation

- [Milestone 1 Proposal](docs/milestone-1-proposal.md) — problem statement,
  ER diagram, and the design patterns implemented in this project.
- [Milestone 2 Progress Update](docs/CloudPulse_Milestone2.md) and
  [Design Document — Milestone 2](docs/DesignDocument_Milestone2.pdf)
- [Milestone 3 Progress Update](docs/CloudPulse_Milestone3.pdf) and
  [Design Document — Milestone 3](docs/DesignDocument_Milestone3.pdf)

## Repository

https://github.com/KathaPatel29/csye6300-summer26-group3-final-project
