# ADR-0004: Illegal state transitions throw exceptions

## Context
The workflow has many invalid moves: approving out of order, self-approval,
acting after rejection/cancellation/approval, acting after the deadline.

## Decision
Domain methods guard their own preconditions and throw
`IllegalStateException` (or `IllegalArgumentException` for invalid input)
without changing state. There are no status setters.

## Consequences
- Illegal states are unreachable from any caller, present or future.
- Tests assert behaviour with `assertThrows`, proving each illegal move.
- An API layer added later maps these exceptions to HTTP 409/400.
