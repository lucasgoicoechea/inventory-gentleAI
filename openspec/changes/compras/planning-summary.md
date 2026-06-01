# Compras Planning Summary

## Functional Requirements

- Process SKU datasets for purchase recommendation calculation.
- Validate required fields and report missing/invalid data.
- Calculate final suggested quantity per SKU using stock, demand, replenishment days, and bundle unit.
- Classify recommendations as normal or warning; exclude not-recommended SKUs from the main view/CSV.
- Group recommendations by provider + family.
- Provide SKU-level explanation, operational CSV, and control report.
- Exclude division globally and never create/execute purchase orders.

## User Stories

- As a purchase user, I want to process a SKU dataset so I can review suggested purchase quantities.
- As a purchase user, I want grouped recommendations by provider + family so I can review operationally.
- As a purchase user, I want an explanation per SKU so I can trust or challenge the recommendation.
- As a purchase user, I want CSV export so I can continue operational review outside the app.
- As QA/business validator, I want a control report so I can detect missing data and non-recommended SKUs.

## Acceptance Criteria

Covered in `openspec/changes/compras/specs/purchase-recommendations/spec.md`, including: required fields, calculation formulas, nearest bundle multiple, tolerance thresholds, CSV exclusion rules, control report, grouped view, and explicit exclusion of division/purchase orders.

## Data Model

See `openspec/changes/compras/design.md`: `SkuInput`, `Recommendation`, `CalculationSupport`, `RecommendationGroup`, and `ControlReportItem`.

## API Endpoints

See `openspec/changes/compras/design.md`: `/api/recommendations/process`, `/{runId}`, `/{runId}/groups`, `/{runId}/items/{sku}/explanation`, `/{runId}/export.csv`, `/{runId}/control-report`.

## Tasks Checklist

See `openspec/changes/compras/tasks.md`.

## Recommended Tech Stack

React Native + TypeScript for `mobile/`; Spring Boot 3 + Java 17+ for `api/`; PostgreSQL + JPA/Hibernate; hexagonal architecture; JUnit/Spring Boot Test and React Native Testing Library.

## Implementation Status

STOPPED before coding. Next step requires review and an explicit decision on chained PR strategy because the workload forecast is high.
