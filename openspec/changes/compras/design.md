# Design: Compras / Purchase Recommendations POC

## Technical Approach

Create a monorepo with a React Native TypeScript mobile client and a Spring Boot Java 17+ REST API. The backend owns purchase recommendation calculation in domain/application layers using hexagonal architecture. The mobile app displays, reviews, and exports backend-generated recommendations.

## Recommended Tech Stack

| Layer | Choice |
|------|--------|
| Mobile | React Native, TypeScript, React Navigation, lightweight local state (`useState`/Context or Zustand only if needed) |
| API | Spring Boot 3, Java 17+, Maven or Gradle |
| Persistence | PostgreSQL, JPA/Hibernate, Flyway optional for migrations |
| Testing | JUnit 5, AssertJ, Mockito, Spring Boot Test, Testcontainers optional; React Native Testing Library |
| Docs | OpenSpec in `openspec/` |

## Architecture Decisions

| Decision | Choice | Tradeoff / Rationale |
|----------|--------|----------------------|
| Monorepo | `mobile/`, `api/`, `openspec/`, `README.md` | Keeps POC reviewable and consistent. |
| Backend architecture | Hexagonal / ports and adapters | Slightly more files, but protects business rules. |
| Calculation ownership | Domain service + application use case | Testable without HTTP or database. |
| Mobile state | Simple POC state | Avoids premature state complexity. |
| Persistence | PostgreSQL behind output ports | Production-like without leaking JPA into domain. |

## Data Model

| Concept | Key Fields |
|---------|------------|
| `SkuInput` | sku, description, family, mainProvider, currentStock, targetStock, estimatedMonthlyDemand, providerLeadDays, internalLeadDays, bundleUnit |
| `Recommendation` | sku, finalSuggestedQuantity, status(normal/warning), reason, generatedAt, groupReceiptNumber |
| `CalculationSupport` | dailyDemand, totalLeadDays, expectedConsumption, totalRequiredStock, baseSuggestedQuantity, lowerMultiple, upperMultiple, selectedMultiple, differencePercent, adjustmentType |
| `RecommendationGroup` | provider, family, generatedAt, receiptNumber, totalFinalQuantity, normalCount, warningCount, items |
| `ControlReportItem` | sku, validationStatus, nonRecommendationReason, missingOrInvalidField, receivedValue, suggestedAction |

## API Endpoints

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/api/recommendations/process` | Process uploaded/provided dataset and return recommendations, groups, and control report. |
| `GET` | `/api/recommendations/{runId}` | Retrieve a previous recommendation run. |
| `GET` | `/api/recommendations/{runId}/groups` | Retrieve provider + family grouped view. |
| `GET` | `/api/recommendations/{runId}/items/{sku}/explanation` | Retrieve calculation support and business explanation for one SKU. |
| `GET` | `/api/recommendations/{runId}/export.csv` | Export operational CSV with recommended SKUs only. |
| `GET` | `/api/recommendations/{runId}/control-report` | Retrieve non-recommended SKUs and reasons. |

## Backend File Changes

| Path | Action | Description |
|------|--------|-------------|
| `api/src/main/java/.../domain/` | Create | Entities, value objects, calculation service, domain exceptions. |
| `api/src/main/java/.../application/` | Create | Use cases, commands/queries, input/output ports. |
| `api/src/main/java/.../adapters/inbound/rest/` | Create | REST controllers and DTOs. |
| `api/src/main/java/.../adapters/outbound/persistence/` | Create | Persistence adapters and mappers. |
| `api/src/main/java/.../infrastructure/` | Create | JPA entities, repositories, database config. |
| `api/src/main/java/.../config/` | Create | Spring wiring. |

## Mobile File Changes

| Path | Action | Description |
|------|--------|-------------|
| `mobile/src/api/` | Create | API client and endpoint functions. |
| `mobile/src/screens/` | Create | Dataset, recommendations, grouped view, explanation, control report screens. |
| `mobile/src/components/` | Create | Reusable presentation components. |
| `mobile/src/navigation/` | Create | Navigation prepared for future screens. |
| `mobile/src/types/` | Create | Shared TypeScript models. |

## Data Flow

    Mobile screens -> API client -> REST controller -> use case -> domain calculation
                                               -> output port -> persistence adapter -> PostgreSQL

## Testing Strategy

| Layer | What to Test | Approach |
|-------|--------------|----------|
| Domain | RN-01 to RN-23 calculation/validation rules | Strict TDD unit tests first. |
| Application | Process dataset use case and grouping/export decisions | Use mocked output ports. |
| REST | Endpoint contracts and error/control report responses | Spring integration tests. |
| Persistence | Recommendation run storage/retrieval | Repository/integration tests. |
| Mobile | Rendering and API client boundary | Component/API-client tests after backend contract stabilizes. |

## Migration / Rollout

No production migration yet. Phase 1 creates structure and test infrastructure only.

## Open Questions

- [ ] Dataset input format: JSON upload first, CSV upload first, or both?
- [ ] Should recommendation runs be persisted in phase 1 or only calculated in-memory for the POC?
