# Approval Workflow — Domain Model, Layer Boundaries & Architecture Decisions

A non-trivial approval workflow in Java 17, with domain rules kept
independent from frameworks and persistence.

An employee submits a request (e.g. a ₹50,000 laptop). It passes ordered
approval steps — Manager, then Finance. It can be approved, rejected,
cancelled by the requester, or expire after its deadline. Illegal moves
(out-of-order approval, self-approval, acting after a final decision or
after the deadline) are refused by the domain itself.

## Run

```bash
mvn test
```

Optional demo (after `mvn install -DskipTests`):

```bash
mvn -pl app exec:java -Dexec.mainClass=com.example.approval.app.Main
```

(Or run `com.example.approval.app.Main` from your IDE.)

## Model extracted from the brief

| Kind | Types |
|---|---|
| Entities / aggregate | `ApprovalRequest` (aggregate root), `ApprovalStep` |
| Value objects | `ApprovalRequestId`, `EmployeeId`, `Money` |
| Commands | `SubmitApprovalRequestCommand`, `ApproveStepCommand`, `RejectStepCommand`, `CancelApprovalRequestCommand`, `ExpireApprovalRequestCommand` |
| Events | `ApprovalSubmitted`, `StepApproved`, `RequestApproved`, `RequestRejected`, `RequestCancelled`, `RequestExpired` |
| Invalid transitions | approve/reject out of step order; self-approval; act after APPROVED/REJECTED/CANCELLED; act after deadline; cancel by non-requester; submit with no steps or a past deadline |

## Layers (multi-module Maven)

```text
approval-workflow/
├── domain/          Pure Java 17. Entities, value objects, events, rules.
│                    Only dependency: JUnit (test scope). No Spring, no JPA.
├── application/     Commands, outbound ports, ApprovalWorkflowService.
│                    Depends on domain only.
├── infrastructure/  Adapters: in-memory repository, recording/console
│                    notifications, fixed/system clocks. Depends on application.
├── app/             Composition root (Main) wiring ports to adapters.
└── docs/adr/        Architecture decision records.
```

Dependency rule: dependencies point inward.
`app -> infrastructure -> application -> domain`.
The domain knows nothing about HTTP, JSON, Spring, SQL, email, or the
system clock (time is passed in, supplied via `ClockPort`).

## Ports and test adapters

| Port | Test adapter | Production adapter (future) |
|---|---|---|
| `ApprovalRequestRepository` | `InMemoryApprovalRequestRepository` | JPA/PostgreSQL repository |
| `NotificationPort` | `RecordingNotificationAdapter` | Email/Slack sender |
| `ClockPort` | `FixedClockAdapter` | `SystemClockAdapter` (included) |

## Tests

- `domain/.../ApprovalRequestTest` — legal flow plus every illegal
  transition, event recording, and value-object validation. Pure unit
  tests, no setup, milliseconds.
- `infrastructure/.../ApprovalWorkflowServiceTest` — full flow through
  commands + ports with in-memory adapters, notification assertions, and
  expiry driven by the fixed clock.

## Architecture decisions

See `docs/adr/`:
1. Framework-free domain module
2. Ports and adapters for persistence, notifications, and time
3. Aggregate records events; application pulls and publishes them
4. Illegal state transitions throw exceptions
