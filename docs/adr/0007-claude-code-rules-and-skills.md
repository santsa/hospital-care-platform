# ADR-0007: Claude Code rules and skills for repository guidelines

- **Status:** Accepted
- **Date:** 2026-12-04

## Context

The repository is developed with the help of an AI coding assistant (Claude Code). Its guidelines (hexagonal architecture, strict TDD in the domain, English-only content, Conventional Commits, ADRs) were all kept in a single `CLAUDE.md` file. As the platform grows:

- A single file loaded in every session mixes concerns and becomes long, so individual rules are easier to overlook.
- Some guidelines only matter for specific files (architecture rules for production Java code, TDD rules for domain, application and test code).
- Some tasks recur with the same steps (writing an ADR, adding a clinical module or service) and should be performed consistently.

## Decision

Repository guidelines for Claude Code are split into topic-based rules in `.claude/rules/`, scoped with `paths` frontmatter where they apply only to certain files, and recurring tasks are described as skills in `.claude/skills/<name>/SKILL.md`. `CLAUDE.md` keeps only the project overview, the workflow and the commands, and points to the rules.

## Alternatives considered

- **Keep everything in `CLAUDE.md`:** simplest option, but the file grows with every module and all guidelines are loaded regardless of the task.
- **Nested `CLAUDE.md` files per directory:** scopes guidelines by location, but rules such as TDD cut across directories and would be duplicated in every service.
- **Document recurring tasks only in `docs/`:** useful for human contributors, but the assistant would not apply them automatically and the steps would drift from the actual practice.

## Consequences

- ✅ Each rule is short and focused on one topic, and path-scoped rules are only loaded when relevant.
- ✅ Recurring tasks (new ADR, new clinical module) follow the same steps every time, which supports extending the platform with new modules.
- ✅ The configuration is versioned with the code, so every contributor using Claude Code shares it.
- ⚠️ Rules and skills must be kept in sync with `docs/architecture.md`, the ADRs and the ArchUnit tests. ArchUnit remains the enforcement mechanism; rules only guide.
- ⚠️ The files are specific to Claude Code; other assistants would need equivalent configuration.

## References

- Claude Code memory and rules: https://code.claude.com/docs/en/memory
- Claude Code skills: https://code.claude.com/docs/en/skills
- [ADR-0001](0001-record-architecture-decisions.md), [ADR-0002](0002-hexagonal-architecture.md), [ADR-0004](0004-english-as-repository-language.md).
