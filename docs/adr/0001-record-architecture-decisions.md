# ADR-0001: Record architecture decisions

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

Code shows *what* was done, but not *why* one option was chosen over others. Without that context, decisions get questioned or reverted without knowing their rationale.

## Decision

Every relevant decision (architecture, library, convention, infrastructure) is recorded as a numbered ADR in `docs/adr/`, following [`0000-template.md`](0000-template.md). ADRs are never deleted: when a decision changes, a new ADR supersedes the previous one.

## Alternatives considered

- **Explaining decisions only in PRs:** hard to find from the code and tied to GitHub.
- **A single design document:** grows without structure and hides how decisions evolved over time.

## Consequences

- ✅ A traceable history of decisions.
- ✅ Alternatives are considered explicitly before deciding.
- ⚠️ Requires discipline; `CLAUDE.md` makes it mandatory.

## References

- Michael Nygard, *Documenting Architecture Decisions* (2011).
- https://adr.github.io/
