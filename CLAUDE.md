# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
./gradlew build       # Build and run all tests
./gradlew test        # Run all tests
./gradlew bootRun     # Run locally (requires MongoDB on localhost:27017)
./gradlew clean       # Clean build artifacts
```

**Run a specific test class:**
```bash
./gradlew test --tests ProductControllerSpec
```

**Docker (full stack with MongoDB):**
```bash
docker-compose up --build
```

## Architecture

This service follows **Hexagonal Architecture (Ports & Adapters)**, strictly separating domain, application, and infrastructure concerns.

```
com.jsanchez.inventory/
├── domain/              # Framework-agnostic domain model and events
├── application/
│   ├── port/in/         # Input ports (use case interfaces)
│   ├── port/out/        # Output ports (repository/event abstractions)
│   └── service/         # Use case implementations
└── infraestructure/     # Note: intentional spelling in package name
    ├── adapter/in/rest/  # REST controllers, DTOs (records), mappers
    ├── adapter/in/event/ # Async Spring event listeners
    ├── adapter/out/mongo/ # MongoDB documents and Spring Data repository
    ├── adapter/out/event/ # Spring ApplicationEventPublisher adapter
    └── config/           # UseCaseConfig — explicit bean wiring
```

**Key rules:**
- Domain layer has zero framework dependencies.
- Application services only depend on port interfaces, never on adapters.
- All Spring wiring lives in `UseCaseConfig`; application services are plain Java classes (not `@Service`-annotated).

**Create Product flow:** `ProductController` → `CreateProductUseCase` → `CreateProductService` → `SaveProductPort` (MongoDB) + `EventPublisherPort` → `ProductEventListener` (async log).

## Technology Stack

- **Java 21**, **Spring Boot 3.4.5**, **Spring Data MongoDB**
- **Spock Framework 2.4 / Groovy 4.0** for tests (located in `src/test/groovy`)
- **Lombok** for boilerplate reduction
- **Docker + Mongo Express** for local dev (Mongo Express at `localhost:8081`)

## Configuration

`src/main/resources/application.yaml` — MongoDB defaults to `mongodb://localhost:27017/inventorydb`. Docker Compose overrides this to use the `mongo` service hostname.

## Testing Approach

Tests are written in **Spock** (Groovy BDD). New tests should go in `src/test/groovy/` following the existing `ProductControllerSpec` pattern using Spock mocks. The project currently has unit tests for the controller layer and a Spring context load test; no integration tests exist yet.
