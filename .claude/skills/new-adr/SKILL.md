---
name: new-adr
description: Record an architecture, library or convention decision as a new ADR in docs/adr/. Use when a change introduces or changes a technical decision, or when asked to write an ADR.
---

# Create a new ADR

1. **Find the next number.** List `docs/adr/` and take the highest `NNNN` plus one, zero-padded to four digits.
2. **Name the file** `docs/adr/NNNN-short-kebab-case-title.md`, using a title that states the decision (e.g. `0007-claude-code-rules-and-skills.md`).
3. **Copy the structure** of `docs/adr/0000-template.md` exactly: title line `# ADR-NNNN: <title>`, Status, Date (today, `YYYY-MM-DD`), Context, Decision, Alternatives considered, Consequences, References.
4. **Fill it in:**
   - Context: the problem and the constraints, without the solution.
   - Decision: one or two sentences, stated affirmatively.
   - Alternatives considered: at least two real options and why each was not chosen.
   - Consequences: benefits (✅) and costs or risks to monitor (⚠️).
   - References: official documentation and related ADRs.
   - Status is `Accepted` once the PR that introduces it is merged; use `Proposed` while it is under discussion.
5. **Superseding a decision:** never edit or delete the old ADR's content. Set its status to `Superseded by ADR-NNNN` and explain the change in the new ADR.
6. **Link it:** reference the ADR from the PR description and, when it affects the plan, from `docs/roadmap.md` or `docs/architecture.md`.

Follow the repository conventions: English, neutral professional tone.
