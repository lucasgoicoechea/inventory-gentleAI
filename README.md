# Compras

Compras is a monorepo POC for purchase recommendation management.

The system generates **purchase recommendations**, not purchase orders. It does not emit, approve, version, or execute purchases.

## Repository structure

```text
.
??? api/        # Spring Boot Java API using hexagonal architecture boundaries
??? mobile/     # React Native TypeScript mobile app scaffold
??? openspec/   # SDD/OpenSpec product, design, and task artifacts
??? README.md
```

## SDD/OpenSpec workflow

The source of truth for the current change is under:

```text
openspec/changes/compras/
```

Implementation is split using a feature-branch chain:

```text
feature/compras
??? feature/compras-phase-1-foundation
    ??? feature/compras-phase-2-backend-core
        ??? feature/compras-phase-3-rest-persistence
            ??? feature/compras-phase-4-mobile
                ??? feature/compras-phase-5-export-control
```

## Phase 1 scope

Phase 1 creates only the foundation:

- monorepo structure;
- Spring Boot API scaffold;
- React Native TypeScript scaffold;
- backend hexagonal package boundaries;
- mobile clean folder boundaries;
- basic test runner configuration.

## Explicitly not implemented yet

- recommendation calculation;
- dataset processing;
- REST endpoints;
- PostgreSQL persistence;
- mobile screens with real behavior;
- CSV export;
- control report logic.


## Prerequisites

- Java 17 or higher for `api/` (Spring Boot 3 requires it).
- Maven 3.9+ for backend commands.
- Node.js for the Phase 1 mobile foundation test.

## Commands

### API

```bash
cd api
mvn test
```

### Mobile

```bash
cd mobile
npm test
```

The mobile scaffold intentionally uses Node's built-in test runner for Phase 1 so the folder structure can be verified without installing React Native dependencies yet.
