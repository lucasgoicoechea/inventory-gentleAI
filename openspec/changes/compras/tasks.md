# Tasks: Compras / Purchase Recommendations POC

## Review Workload Forecast

| Field | Value |
|-------|-------|
| Estimated changed lines | 1,500?3,000 across scaffolding, API, mobile, tests, docs |
| 400-line budget risk | High |
| Chained PRs recommended | Yes |
| Suggested split | PR 1 foundation -> PR 2 backend domain/use cases -> PR 3 REST/persistence -> PR 4 mobile screens/API -> PR 5 export/control polish |
| Delivery strategy | ask-on-risk |
| Chain strategy | feature-branch-chain |

Decision needed before apply: Yes
Chained PRs recommended: Yes
Chain strategy: feature-branch-chain
400-line budget risk: High

### Suggested Work Units

| Unit | Goal | Likely PR | Notes |
|------|------|-----------|-------|
| 1 | Monorepo + test foundation | PR 1 | No business feature beyond structure. |
| 2 | Backend calculation core | PR 2 | Domain/application TDD. |
| 3 | Backend REST + persistence | PR 3 | API contracts and storage. |
| 4 | Mobile POC screens | PR 4 | API client separated from UI. |
| 5 | CSV/control report polish | PR 5 | Export and validation UX. |

## Phase 1: Foundation / Project Structure

- [x] 1.1 Create root `README.md` describing monorepo, SDD workflow, and no purchase-order scope.
- [x] 1.2 Create `api/` Spring Boot Java 17+ project skeleton with test runner configured.
- [x] 1.3 Create backend package structure: `domain/`, `application/`, `infrastructure/`, `adapters/`, `config/`.
- [x] 1.4 Create `mobile/` React Native TypeScript skeleton with test runner configured.
- [x] 1.5 Create mobile folders: `src/api`, `src/screens`, `src/components`, `src/navigation`, `src/types`.

## Phase 2: Backend Domain/Application TDD

- [x] 2.1 RED: add domain tests for required-field validation and missing bundle unit.
- [x] 2.2 GREEN: implement domain validation objects/services.
- [x] 2.3 RED: add calculation tests for RN-01 to RN-05 and examples 1, 2, 6.
- [x] 2.4 GREEN: implement recommendation calculation use case.
- [x] 2.5 RED/GREEN: add bundle adjustment tests for normal, warning, >35%, selected multiple 0, bundle 1 explicit.

## Phase 3: Backend REST/Persistence

- [ ] 3.1 Define DTOs and mappers for dataset input, recommendation output, groups, explanation, and control report.
- [ ] 3.2 Add REST endpoints under `/api/recommendations` with controller-only HTTP logic.
- [ ] 3.3 Add output ports and persistence adapters for recommendation runs if persistence is kept in scope.
- [ ] 3.4 Add integration tests for process, groups, explanation, CSV, and control report endpoints.

## Phase 3A: REST API In-Memory

- [x] 3A.1 Define DTOs and mapper for `POST /api/recommendations/process` request/response.
- [x] 3A.2 Add in-memory REST controller for `POST /api/recommendations/process` with controller-only HTTP logic.
- [x] 3A.3 Add integration tests for process response, grouped recommendations, and control report.
- [ ] 3B.1 Add persistence or run retrieval endpoints after persistence decision.
- [ ] 3B.2 Add CSV/export and standalone control-report endpoints.

## Phase 4: Mobile POC

- [ ] 4.1 Create API client functions matching documented endpoints.
- [ ] 4.2 Create screens for dataset processing, SKU recommendations, grouped view, explanation, and control report.
- [ ] 4.3 Keep state local/simple and avoid HTTP logic inside screens/components.

## Phase 5: Verification / Documentation

- [ ] 5.1 Verify acceptance criteria from the PDF examples and edge cases.
- [ ] 5.2 Document how to run backend/mobile tests.
- [ ] 5.3 Confirm CSV excludes all non-recommended SKUs.
