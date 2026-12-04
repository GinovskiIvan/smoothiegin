# Workflow: a lightweight take on BMAD

Inspired by the [BMAD Method](https://github.com/bmad-code-org/BMAD-METHOD) (Breakthrough Method
of Agile AI-Driven Development). We keep its core ideas and drop the installer, tooling and
ceremony:

- **Decisions are written down** (PRD, architecture, stories) so agents and humans share context.
- **Specialist roles** with clear outputs instead of one do-everything prompt.
- **Scale to the work**: small changes go straight to build; bigger ones get planning first.
- **Stories carry their own context**: a dev agent can implement a story file without the chat history.

## The two lanes

| Lane | Use when | Path |
|------|----------|------|
| Fast | Bug fix, copy tweak, one recipe, small refactor, under about 1 hour, no schema or API change | Dev builds, QA checks against the definition of done in `AGENTS.md` |
| Full | New feature, schema or API change, UX change, anything touching more than one of frontend / backend / data | Analyst, PM, Architect, then stories, then Dev, then QA |

## Full lane

| Step | Role | Output | Lives in |
|------|------|--------|----------|
| 1. Clarify | [Analyst](agents/analyst.md) | Short brief: problem, users, constraints, open questions | New section in `prd.md` or a `docs/briefs/<topic>.md` |
| 2. Specify | [PM](agents/pm.md) | Requirements, epic with goal and story list, priority | `prd.md`, `epics.md` |
| 3. Design | [Architect](agents/architect.md) | Design changes, API/schema sketch, risks | `architecture.md`, `database.md` |
| 4. Slice | PM (acting as scrum master) | Stories with acceptance criteria, using the template | `stories/<epic>.<n>-<slug>.md` |
| 5. Build | [Dev](agents/dev.md) | Code, tests, updated docs, story status `review` | Code, story file |
| 6. Verify | [QA](agents/qa.md) | Pass/fail against every acceptance criterion, bugs as findings | Story file `QA` section, PR review |

Invoke a role by reading its file first ("act as the architect in `docs/agents/architect.md`
and design Epic 2"). In Cursor, the `write-story` skill covers step 4.

## Story lifecycle

`draft` -> `ready` (acceptance criteria agreed, tasks listed) -> `in-progress` -> `review` (PR open,
checks green) -> `done` (merged). Update the `Status` line in the story file as it moves.

## Rules of thumb

1. One story = one PR, small enough to review in one sitting.
2. Acceptance criteria are testable statements (Given/When/Then or a checklist), never "works well".
3. Every story names the files and tests it expects to touch, so scope stays visible.
4. Docs are part of the change: update `prd.md` (built/not built), `epics.md` and the story status in the same PR.
5. If implementation disagrees with the story or architecture, stop and update the document first, then the code.
6. Stories use the design system in `DESIGN.md` (Calm Berry). Changing tokens, fonts or card patterns is a design-system story that updates `DESIGN.md` in the same PR.
