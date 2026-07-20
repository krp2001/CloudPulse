# CloudPulse - Milestone 1

## 1. Project Group Number/Name
**Group number:** 3
**Group name:** CloudPulse Team

**Team members:**
- Katha Patel
- Ashwin Thankachan
- Meet Patel
- Pavithra Prasad

## 2. Project Topic/Name
**CloudPulse - Cloud Service Health Monitoring and Alert Dashboard**

CloudPulse is a full-stack Java application that monitors the availability and response time of application services. It is intentionally a student-scale observability project rather than a replacement for commercial platforms such as Datadog or New Relic.

## 3. Problem Statement
Modern applications are often divided into several services, making it difficult for developers to notice immediately when one service becomes slow or unavailable. Small teams and student developers may not have access to expensive observability platforms, so failures are often discovered only after users report them. CloudPulse will periodically perform real HTTP health checks against registered services and measure their response time and availability. It will classify every service as Unknown, Healthy, Degraded, Down, or Recovered and display the current condition through a React dashboard. When a service changes to an unhealthy state, the application will create an alert and maintain a chronological event history that users can review and acknowledge. The project provides a controlled and demonstrable introduction to monitoring, alerting, state management, and extensible software architecture through meaningful object-oriented design patterns.

## 4. UML Diagram / ER Diagram

### UML Class Diagram

*[UML class diagram to be added here]*

### ER Diagram

```mermaid
erDiagram
    MONITORED_SERVICE ||--o{ HEALTH_CHECK_RESULT : "has many"
    MONITORED_SERVICE ||--o{ ALERT : "has many"
    MONITORED_SERVICE ||--o{ STATUS_EVENT : "has many"

    MONITORED_SERVICE {
        UUID id PK
        String name
        String healthUrl
        String monitorType
        String currentStatus
        boolean enabled
        long checkIntervalSeconds
        String activeEvaluationStrategy
        Instant createdAt
        Instant lastCheckedAt
    }

    HEALTH_CHECK_RESULT {
        UUID id PK
        UUID serviceId FK
        Instant checkedAt
        boolean reachable
        int httpStatus
        long responseTimeMs
        String rawMessage
        String evaluatedStatus
    }

    ALERT {
        UUID id PK
        UUID serviceId FK
        String severity
        String status
        String message
        Instant createdAt
        Instant acknowledgedAt
        String acknowledgedBy
        Instant resolvedAt
    }

    STATUS_EVENT {
        UUID id PK
        UUID serviceId FK
        String previousStatus
        String newStatus
        String reason
        Instant occurredAt
    }
```

## 5. Design Patterns to be Implemented

### Observer Pattern
- **Problem solved:** Several components must react when service health changes without tightly coupling them to the monitoring engine.
- **Implementation:** A status event publisher will notify observers such as `DashboardUpdateObserver`, `AlertObserver`, and `EventHistoryObserver` whenever a service transitions between health states.
- **Visible demonstration:** When Payment Service changes from Healthy to Degraded, the dashboard, alert list, and event timeline all update from the same event.

### Strategy Pattern
- **Problem solved:** Different environments require different definitions of acceptable response time.
- **Implementation:** `NormalHealthStrategy`, `StrictHealthStrategy`, and `DemoHealthStrategy` will implement a common `HealthEvaluationStrategy` interface. Each `MonitoredService` carries its own `activeEvaluationStrategy`, so different services can be evaluated with different thresholds at the same time. New services default to the global policy held by the monitoring registry.
- **Visible demonstration:** The presenter switches Payment Service from Normal to Strict while Notification Service stays on Normal, and the two services classify differently from the same response times without modifying the monitoring engine.

### State Pattern
- **Problem solved:** A service behaves differently depending on its current health condition, and status transitions must be controlled and recorded.
- **Implementation:** `UnknownState`, `HealthyState`, `DegradedState`, `DownState`, and `RecoveredState` will implement a common `ServiceState` interface.
- **Visible demonstration:** Notification Service transitions from Healthy to Down, then to Recovered and Healthy after restoration.

### Factory Method Pattern
- **Problem solved:** The monitoring scheduler should not directly construct every concrete monitor.
- **Implementation:** A monitor factory will create `HttpServiceMonitor` or `MockServiceMonitor` based on the selected monitor type.
- **Visible demonstration:** A real HTTP service and a simulated service can be registered through the same UI and processed through the same monitoring workflow.

### Chain of Responsibility Pattern
- **Problem solved:** Health-check processing contains several independent stages that should remain modular and testable.
- **Implementation:** Results will pass through `ResponseValidationHandler`, `AvailabilityHandler`, `LatencyHandler`, `StatusChangeHandler`, and `AlertCreationHandler`.
- **Visible demonstration:** The event details can display which pipeline stages processed a failing health check.

### Command Pattern
- **Problem solved:** User operations should have consistent execution, validation, and audit history.
- **Implementation:** `RunHealthCheckCommand`, `AcknowledgeAlertCommand`, `ResolveAlertCommand`, and `EnableMonitoringCommand` will implement a common command interface.
- **Visible demonstration:** A user acknowledges an alert, and the command is recorded in the alert history with the user and timestamp.

### Adapter Pattern
- **Problem solved:** Services may return different health-response formats.
- **Implementation:** `StandardHealthAdapter` and `LegacyHealthAdapter` will convert different JSON payloads into the common `HealthCheckResult` model.
- **Visible demonstration:** Two demo services return differently structured health responses, but both appear consistently in CloudPulse.

### Decorator Pattern
- **Problem solved:** Monitoring concerns such as logging, retry behavior, and timing metrics should be added without modifying every concrete monitor.
- **Implementation:** `LoggingMonitorDecorator`, `RetryMonitorDecorator`, and `MetricsMonitorDecorator` will wrap a `ServiceMonitor` and add behavior while preserving the same interface.
- **Visible demonstration:** The team enables retry and logging around an HTTP monitor, then shows that a failed check is retried and recorded without changing `HttpServiceMonitor`.

### Singleton Pattern
- **Problem solved:** Multiple components (scheduler, REST controllers, alert checks) need to read and update the same global monitoring configuration and service registry without risking conflicting or duplicated state.
- **Implementation:** A `MonitoringRegistry` class exposes a single, globally accessible instance via `getInstance()`, holding the list of registered services and the **default** monitoring policy (Normal/Strict) applied to newly registered services. Per-service evaluation strategy is stored on each `MonitoredService` and can override this default.
- **Visible demonstration:** Changing the default policy in the UI updates the one shared registry instance so that newly registered services pick it up, while existing services retain their own per-service strategy.

### Builder Pattern
- **Problem solved:** A `MonitoredService` has many optional configuration fields (name, health URL, monitor type, check interval, evaluation strategy, enabled flag), making a single large constructor error-prone and hard to read.
- **Implementation:** A `MonitoredService.Builder` allows fields to be set individually and validated before constructing the final immutable `MonitoredService` object, e.g. `MonitoredService.builder().name(...).healthUrl(...).checkInterval(...).build()`.
- **Visible demonstration:** Registering a new service through the UI shows only the fields actually provided being set, with sensible defaults applied for the rest via the builder.

### Facade Pattern
- **Problem solved:** Running a health check involves coordinating several subsystems — the monitor factory, the Chain of Responsibility pipeline, the Strategy evaluation, and the Observer notifications — which should not all be wired together directly inside the REST controller.
- **Implementation:** A `HealthMonitoringFacade` exposes one simple method, `runCheck(serviceId)`, that internally orchestrates monitor selection, evaluation, state transition, alerting, and event publishing.
- **Visible demonstration:** The REST controller for "run immediate check" calls a single facade method, while the code walkthrough shows the multiple subsystems the facade coordinates behind that one call.

### MVC Architecture
- **Problem solved:** The UI, request handling, business logic, and domain data should remain separated.
- **Implementation:** React provides the View, Spring REST controllers provide the Controller layer, and Java entities/services provide the Model and business layers.
- **Note:** MVC should be described as the application's architectural pattern. It is not one of the original Gang of Four patterns.

## 6. Tech Stack

**Backend**
- Java SE JDK 22, matching the course syllabus
- Spring Boot
- Spring Web / REST controllers
- Spring Scheduler
- Spring Data JPA
- Maven

**Frontend**
- React
- TypeScript
- Vite
- CSS or a lightweight component library selected by the team

**Data and Infrastructure**
- PostgreSQL
- Docker Compose for local database and optional final packaging
- Three minimal Spring Boot demo services

**Testing and Documentation**
- JUnit 5
- Mockito
- Spring Boot integration tests
- Optional Testcontainers for PostgreSQL integration tests
- OpenAPI/Swagger for REST API documentation
- GitHub for version control and pull requests

## 7. Functionalities to be Implemented by the End of Milestone 2
- Add, view, edit, enable, and disable monitored services
- Run scheduled HTTP health checks against registered endpoints
- Run an immediate manual health check
- Record reachability, HTTP status, response time, and timestamp
- Classify services as Unknown, Healthy, Degraded, Down, or Recovered
- Switch between Normal and Strict evaluation strategies
- Generate alerts when a service becomes Degraded or Down
- Acknowledge and resolve alerts
- Display current service health through React status cards
- Display active alerts and chronological status events
- Persist services, checks, alerts, and events in PostgreSQL
- Run three controllable Java demo services
- Demonstrate Observer, Strategy, State, Factory Method, Chain of Responsibility, Command, Adapter, Decorator, Singleton, Builder, Facade, and MVC
- Add unit tests for health evaluation, state transitions, alert generation, and command behavior
- Provide setup instructions and stable demonstration data

## 8. Contributions

| Person Name | Contribution |
|---|---|
| Katha Patel | Monitoring engine and demo services — HTTP monitors, monitor decorators, demo endpoints, normalization, unit tests (Factory Method, Abstract Factory, Decorator) |
| Ashwin S Thankachan | Health evaluation and lifecycle — threshold strategies, state transitions, recovery logic, singleton monitoring engine and alert dispatcher, unit tests (Strategy, State, Singleton) |
| Meet Patel | Processing and alert workflow — processing handlers, alerts, acknowledgement, persistence tests (Chain of Responsibility, Command, Simple Factory) |
| Pavithra Prasad | React dashboard, event updates, and service registration — dashboard, service/alert views, API integration, service builder, UI tests (Observer, MVC, Builder) |

## 9. GitHub Repository
**Repository URL:** https://github.com/KathaPatel29/csye6300-summer26-group3-final-project
