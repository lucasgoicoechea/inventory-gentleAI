# Apply Progress: Compras

## Current Work Unit

Feature Branch Chain slice: PR 2 ? Backend calculation core.

## Completed Tasks

- [x] 1.1 Create root `README.md` describing monorepo, SDD workflow, and no purchase-order scope.
- [x] 1.2 Create `api/` Spring Boot Java 17+ project skeleton with test runner configured.
- [x] 1.3 Create backend package structure: `domain/`, `application/`, `infrastructure/`, `adapters/`, `config/`.
- [x] 1.4 Create `mobile/` React Native TypeScript skeleton with test runner configured.
- [x] 1.5 Create mobile folders: `src/api`, `src/screens`, `src/components`, `src/navigation`, `src/types`.
- [x] 2.1 RED: add domain tests for required-field validation and missing bundle unit.
- [x] 2.2 GREEN: implement domain validation objects/services.
- [x] 2.3 RED: add calculation tests for RN-01 to RN-05 and examples 1, 2, 6.
- [x] 2.4 GREEN: implement recommendation calculation use case.
- [x] 2.5 RED/GREEN: add bundle adjustment tests for normal, warning, >35%, selected multiple 0, bundle 1 explicit.

## TDD Cycle Evidence

| Task | RED | GREEN | REFACTOR |
|------|-----|-------|----------|
| 2.1 | `PurchaseRecommendationServiceTest` failed on missing domain classes. | Validation objects/service implemented. | Kept validation in domain only. |
| 2.2 | Same RED suite covered required fields and bundle unit. | Missing/invalid outcomes and control report items passed. | Used records/enums for immutable domain outputs. |
| 2.3 | Calculation tests failed until service existed. | RN-01 to RN-05 and examples 1, 2, 6 passed. | BigDecimal normalization kept assertions stable. |
| 2.4 | Application use case test failed on missing use case/command/result. | Use case delegates to domain service and separates recommendations/control report. | No REST or persistence dependency introduced. |
| 2.5 | Bundle tests covered normal, warning, >35%, selected multiple 0, explicit bundle 1. | Bundle adjustment/classification passed. | Corrected one test input to target tolerance instead of selected-zero. |

## Commands

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cd api
mvn -q test
```

## Result

`mvn -q test`: PASS.

## Deviations

None for Phase 2 scope. REST, persistence, CSV, grouped view APIs, and mobile behavior remain intentionally unimplemented.

## Remaining Tasks

- [ ] Phase 3: Backend REST/Persistence.
- [ ] Phase 4: Mobile POC.
- [ ] Phase 5: Verification / Documentation.


## Phase 3A: REST API In-Memory

### Completed Tasks

- [x] 3A.1 Define DTOs and mapper for `POST /api/recommendations/process` request/response.
- [x] 3A.2 Add in-memory REST controller for `POST /api/recommendations/process` with controller-only HTTP logic.
- [x] 3A.3 Add integration tests for process response, grouped recommendations, and control report.

### TDD Cycle Evidence

| Task | Test File | Layer | Safety Net | RED | GREEN | TRIANGULATE | REFACTOR |
|------|-----------|-------|------------|-----|-------|-------------|----------|
| 3A.1 | `PurchaseRecommendationControllerTest.java` | Integration | ? Existing backend tests passed before Phase 3A in prior verify | ? Written first; endpoint expected DTO contract | ? Passed after DTO/mapper implementation | ? Recommended + non-recommended cases | ? Mapper keeps HTTP DTOs outside domain/application |
| 3A.2 | `PurchaseRecommendationControllerTest.java` | Integration | ? Existing backend tests protected domain/application behavior | ? 404 before controller existed | ? `POST /api/recommendations/process` returned 200 | ? Empty recommendations/group path covered | ? Controller delegates only to use case + mapper |
| 3A.3 | `PurchaseRecommendationControllerTest.java` | Integration | N/A (new test file) | ? Tests failed against missing endpoint | ? Integration tests pass | ? Control report only scenario added | ? No persistence/CSV/mobile behavior introduced |

### Commands

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot'
$env:Path="$env:JAVA_HOMEin;$env:Path"
cd api
mvn -q -Dtest=PurchaseRecommendationControllerTest test
mvn -q test
```

```powershell
cd mobile
npm test
```

### Result

- `mvn -q -Dtest=PurchaseRecommendationControllerTest test`: PASS
- `mvn -q test`: PASS
- `npm test`: PASS

### Scope Guard

No persistence, run retrieval, CSV endpoint, standalone control-report endpoint, or mobile behavior was implemented in Phase 3A.
