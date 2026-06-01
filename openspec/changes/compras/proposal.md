# Proposal: Compras / Purchase Recommendations POC

## Intent

Build a purchases management POC that calculates reviewable purchase recommendations per SKU. The source of truth is the attached functional PDF plus the technical architecture constraints provided in chat.

## Scope

### In Scope
- Load/process a SKU dataset with required purchase recommendation inputs.
- Validate required fields and report missing/invalid data.
- Calculate final suggested purchase quantity per SKU.
- Classify recommendations as normal or warning based on bundle adjustment tolerance.
- Group valid recommendations by provider + family.
- Show SKU detail, grouped view, minimum explanation, operational CSV, and control report.
- Create monorepo structure with `mobile/`, `api/`, `openspec/`, and `README.md` in implementation.

### Out of Scope
- Purchase order creation, approval, versioning, issuing, or execution.
- ERP/POS/WMS full integration.
- Advanced demand forecasting, sales-history demand calculation, financial optimization, scenarios.
- Multiple warehouses, transfers, store replenishment, automatic supplier selection.
- Any functional use of division.

## Capabilities

### New Capabilities
- `purchase-recommendations`: Dataset validation, calculation, classification, grouping, explanation, CSV export, and control reporting for SKU purchase recommendations.
- `technical-architecture`: Monorepo, React Native mobile app, Spring Boot API, PostgreSQL, strict TDD, and hexagonal backend constraints.

### Modified Capabilities
- None.

## Approach

Use an OpenSpec-first workflow. Define functional behavior before code. Implement later as a monorepo: React Native TypeScript mobile app plus Spring Boot Java 17+ backend with hexagonal architecture and PostgreSQL persistence.

## Affected Areas

| Area | Impact | Description |
|------|--------|-------------|
| `openspec/changes/compras/` | New | SDD artifacts for proposal, specs, design, and tasks. |
| `mobile/` | New | Future React Native app. |
| `api/` | New | Future Spring Boot backend. |
| `README.md` | New | Future project onboarding. |

## Risks

| Risk | Likelihood | Mitigation |
|------|------------|------------|
| Treating recommendations as purchase orders | High | Use only ?purchase recommendation? language and exclude PO workflows. |
| Leaking business logic into controllers/JPA | Medium | Enforce domain/application ownership and ports/adapters boundaries. |
| Misreading bundle adjustment as always round-up | High | Use nearest multiple, up or down, with tolerance classification. |

## Rollback Plan

Before implementation, rollback is file deletion under `openspec/changes/compras/`. After implementation, each task phase must remain separately revertible.

## Dependencies

- Java 17+, Spring Boot, PostgreSQL.
- React Native + TypeScript.
- Test tooling must be configured before feature code due Strict TDD.

## Success Criteria

- [ ] Functional requirements, stories, acceptance criteria, data model, endpoints, tasks, and stack are documented.
- [ ] Technical architecture constraints are explicit before coding.
- [ ] No implementation starts until the plan is reviewed.
