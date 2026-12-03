# Repository conventions

## Language and tone

- Everything in the repository is written in English: code, comments, Javadoc, documentation, ADRs, commit messages and PR descriptions (ADR-0004).
- Use a neutral, professional tone. No tutorial-style sections or conversational wording in repository content.

## Naming

- Root package: `com.hospitalcare.<module>.<service>` (e.g. `com.hospitalcare.emergency.arrival`).
- Maven `artifactId`: `<module>-<service>-service` (e.g. `emergency-arrival-service`).
- Use FHIR and clinical vocabulary in English (`Patient`, `Encounter`, `Observation`, `Condition`).

## Commits and pull requests

- Commits follow Conventional Commits: `feat:`, `fix:`, `test:`, `refactor:`, `docs:`, `build:`, `chore:`.
- Each PR addresses a single concern and is small enough to review in a few minutes.
- PR descriptions use the sections Summary, Changes and Testing, and link the related ADR when there is one.

## Decisions

- Every architectural, library or convention decision is recorded as an ADR in `docs/adr/` (use the `new-adr` skill).
- Work that belongs to a later phase is noted in `docs/roadmap.md`, not implemented early.

## Data

- Patient data is always synthetic. Never commit real names, identifiers or clinical records.
- Never commit secrets: API keys and credentials come from environment variables.
