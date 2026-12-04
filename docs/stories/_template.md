# Story <epic>.<n>: <short imperative title>

- **Status**: draft | ready | in-progress | review | done
- **Epic**: <epic name> (see `docs/epics.md`)
- **Role owners**: PM <name or agent>, Dev <name or agent>
- **Size**: S | M

## Story

As a <persona from the PRD>, I want <capability>, so that <outcome>.

## Context

Why now, what exists already (link files), what decisions were made. A dev agent should be able to
start from this section without any chat history.

## Acceptance criteria

1. Given <state>, when <action>, then <observable result>.
2. ...

## Out of scope

- <thing that is tempting but not part of this story>

## Technical notes

- Files expected to change: `<path>`, `<path>`
- API / schema / dataset impact: <none | describe>
- Tests to add: <unit | API | component | dataset validator>

## Tasks

- [ ] <small step>
- [ ] Tests
- [ ] Docs updated (`docs/prd.md` built list, `README.md`, `docs/epics.md`, this file)

## Definition of done

Everything in `AGENTS.md` "Definition of done", plus every acceptance criterion above checked.

## Dev notes

<filled in by the dev: what changed, deviations, follow-ups>

## QA

<filled in by QA: per-criterion pass/fail with evidence, findings>
