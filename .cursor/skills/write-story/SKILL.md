---
name: write-story
description: Write a BMAD-style story (with context, acceptance criteria, tasks, technical notes) in docs/stories/ from an idea or epic item. Use before building any feature, API, schema or UX change.
---

# Write a story (BMAD style)

1. Read `docs/prd.md` (what is built, personas), `docs/epics.md` (the epic and numbering) and
   `docs/workflow.md`. Adopt the PM role from `docs/agents/pm.md`; for schema or API work also
   apply `docs/agents/architect.md` for the technical notes.
2. Decide the id and file name: `<epic>.<n>-<kebab-title>.md`, e.g. `docs/stories/2.1-add-to-list.md`.
   Copy `docs/stories/_template.md`.
3. Fill in:
   - **Story**: "As a <PRD persona>, I want ..., so that ...".
   - **Context**: why, what exists (link real files), decisions already made. Self-contained: a dev
     agent must be able to implement from this file alone.
   - **Acceptance criteria**: 3 to 8 numbered, testable, observable statements (Given/When/Then or
     precise checks, including error and empty states).
   - **Out of scope**: the tempting extras.
   - **Technical notes**: files to change, API/schema/dataset impact, tests to add, risks.
   - **Tasks**: small ticks including tests and docs.
4. Keep it to one PR of work. If it needs more, split into several stories; keep frontend, backend
   and data in separate stories unless they cannot ship apart.
5. For UI stories name the `DESIGN.md` tokens and components used (and the whole-card link
   pattern for cards); a new colour, font or card pattern means the story also updates `DESIGN.md`.
   Check open PRs (`gh pr list`) for overlap: today #5 (design), #7 (dataset) and #8 (sorting).
6. Set `Status: ready` once criteria are agreed, add a row to `docs/stories/README.md`, and make
   sure the epic in `docs/epics.md` lists the story.
7. Hand off to the dev role (`docs/agents/dev.md`); after the build, QA fills the `QA` section.
