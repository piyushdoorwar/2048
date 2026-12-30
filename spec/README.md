# Twofold specification

The Android app (package name Twofold) is the native version of this repo's web game. It is built
spec-first (SDD) with the BMAD method. This folder is the source of truth for what the app
does. Code follows the spec, never the other way round.

## BMAD phases and where each artifact lives

| BMAD phase | Role | Artifact |
|---|---|---|
| Analysis | Analyst | [00-brief.md](00-brief.md) product brief |
| Planning | PM | [01-prd.md](01-prd.md) requirements (FR and NFR IDs) |
| Planning | UX | [../DESIGN.md](../DESIGN.md) front-end spec and design tokens |
| Solutioning | Architect | [02-architecture.md](02-architecture.md) stack, modules, data flow |
| Solutioning | PO | [03-epics.md](03-epics.md) epics, story order, readiness checklist |
| Implementation | SM / Dev / QA | [stories/](stories/) one file per story, with acceptance criteria, tasks, dev record and QA notes |
| Release | PM / Dev | [04-release-and-play.md](04-release-and-play.md) CI, signing, versioning, Play Console |

## The loop

1. **Spec first.** New or changed behaviour starts as an edit here: requirement, acceptance
   criteria, story. Open questions go in [open-questions.md](open-questions.md); decisions
   with a reason go in [decisions.md](decisions.md).
2. **Commit the spec change on its own** (`spec: ...`), before any code for it.
3. **Implement one story at a time** against the requirement IDs. Code comments and test
   names cite IDs where it helps (`GM-03`).
4. **Tests prove the acceptance criteria.** Each criterion marked *(test)* has a unit test
   whose name starts with its ID (``fun `GM-03 merges each tile once per move`()``).
5. **If implementation shows the spec is wrong**, stop, fix the spec, log why in
   `decisions.md`, then continue. Spec and code never disagree on `main`.

## Status values

`Draft` (under discussion) -> `Approved` (ready to build) -> `Built` (code matches, tests
pass in CI) -> `Accepted` (checked on a real device). A spec edited after `Built` goes back
to `Approved` until the code catches up. The commit that builds a story updates its status
here and in the story file.

## Index

| # | File | Area | Status |
|---|---|---|---|
| 00 | [00-brief.md](00-brief.md) | Problem, goal, users, scope, success | Approved |
| 01 | [01-prd.md](01-prd.md) | Functional and non-functional requirements | Approved |
| 02 | [02-architecture.md](02-architecture.md) | Native Kotlin and Compose, modules, versions | Approved |
| 03 | [03-epics.md](03-epics.md) | Epics, stories, order | Approved |
| 04 | [04-release-and-play.md](04-release-and-play.md) | CI, release pipeline, signing, Play Console | Approved |
| 05 | [05-web.md](05-web.md) | The web game at 2048.piyushdoorwar.com | Built |
| -- | [stories/](stories/) | Story files | See [03-epics.md](03-epics.md) |
| -- | [open-questions.md](open-questions.md) | Questions waiting on an answer | -- |
| -- | [decisions.md](decisions.md) | Decision log | -- |
