# ADR-0001: Domain module has zero framework dependencies

## Context
Approval rules must be testable in isolation and must survive framework
and persistence changes. The brief explicitly requires domain rules to be
independent from frameworks and persistence.

## Decision
The `domain` module is plain Java 17. No Spring, JPA, or JSON libraries.
Its only dependency is JUnit, test-scoped. Time is passed into domain
methods as `Instant` instead of being read from the system clock.

## Consequences
- Domain tests run in milliseconds with no container or database setup.
- Persistence and frameworks can change without touching business rules.
- Mapping code is needed between domain objects and DTOs/entities at the edges.
