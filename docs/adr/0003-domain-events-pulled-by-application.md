# ADR-0003: Aggregate records events; application pulls and publishes them

## Context
Other parts of the system (notifications today, audit/analytics later)
need to know what happened, without the domain depending on them.

## Decision
`ApprovalRequest` records domain events (`ApprovalSubmitted`,
`StepApproved`, `RequestApproved`, `RequestRejected`, `RequestCancelled`,
`RequestExpired`) in an internal list. After each command, the application
service calls `pullEvents()` and publishes them through `NotificationPort`.

## Consequences
- The domain stays free of messaging/notification dependencies.
- Events are only published after the command succeeds and is saved.
- Callers must remember to pull events; the service centralises this.
