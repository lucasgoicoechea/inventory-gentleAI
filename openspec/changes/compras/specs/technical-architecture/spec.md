# Technical Architecture Specification

## Purpose

Define technical constraints that implementation MUST respect for the compras POC.

## Requirements

### Requirement: Monorepo Structure

The project MUST be a monorepo with `mobile/`, `api/`, `openspec/`, and `README.md` at the root.

#### Scenario: Root structure exists
- GIVEN phase 1 implementation runs
- WHEN project scaffolding is created
- THEN the root MUST contain `mobile/`, `api/`, `openspec/`, and `README.md`

### Requirement: Mobile Architecture

The mobile app MUST use React Native with TypeScript, a clean folder structure, navigation prepared for future screens, a separated API client layer, and simple POC state management.

#### Scenario: Mobile boundaries
- GIVEN a screen needs backend data
- WHEN it requests data
- THEN it MUST call the API client layer instead of embedding HTTP details in screens/components

### Requirement: Backend Hexagonal Architecture

The API MUST use Spring Boot, Java 17+, REST, PostgreSQL, JPA/Hibernate, and hexagonal architecture. Business logic MUST stay in domain/application layers. Controllers MUST only handle HTTP. Persistence MUST be behind output ports.

#### Scenario: Use case owns business logic
- GIVEN a purchase recommendation is generated
- WHEN the REST endpoint is called
- THEN the controller delegates to an application use case
- AND calculation rules live outside controllers and JPA entities

#### Scenario: Persistence adapter boundary
- GIVEN recommendation data must be stored or loaded
- WHEN the application needs persistence
- THEN it MUST depend on output ports implemented by infrastructure/adapters

### Requirement: Testing and TDD

Implementation MUST follow Strict TDD with unit tests for domain/application use cases and integration tests for REST endpoints and persistence where needed.

#### Scenario: Feature implementation starts
- GIVEN a feature task is selected
- WHEN implementation begins
- THEN failing tests MUST be written before production code
