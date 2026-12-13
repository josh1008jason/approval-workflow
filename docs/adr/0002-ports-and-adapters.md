# ADR-0002: Ports and adapters for persistence, notifications, and time

## Context
The workflow needs storage, notifications, and the current time, but the
domain and application layers must not depend on a database, an email
provider, or the system clock.

## Decision
The application layer declares outbound ports:
`ApprovalRequestRepository`, `NotificationPort`, and `ClockPort`.
The infrastructure module provides adapters: in-memory repository,
recording/console notifications, fixed/system clocks.

## Consequences
- Tests use in-memory adapters and a fixed clock: fast and deterministic,
  including deadline/expiry tests that would otherwise wait real days.
- A JPA repository or real email sender can replace the adapters with
  zero changes to domain or application code.
- One extra interface per external concern to maintain.
