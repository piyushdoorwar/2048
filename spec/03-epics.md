# 03 Epics and stories (BMAD: PO)

Status: Approved (2026-12-14)

Stories are built in this order. Each story file holds its acceptance criteria, tasks, dev
record and QA notes. A story is `Done` when its code is on `main` and CI is green, and
`Accepted` once checked on a real phone.

| Story | Title | Requirements | Status |
|---|---|---|---|
| [1.1](stories/1.1-project-and-ci.md) | Android project skeleton and CI | NF-01, NF-02, NF-04, NF-05, RL-01, RL-02, RL-06, RL-07 | Built |
| [2.1](stories/2.1-game-engine.md) | Game engine | GM-01..GM-09, GM-11, GM-12, IN-01, PS-04, NF-07 | Built |
| [2.2](stories/2.2-game-screen.md) | Game screen, input and animation | UI-01..UI-08, IN-01..IN-04, GM-10, GM-11 | Built |
| [2.3](stories/2.3-saved-game.md) | Saved game, best score and volume | PS-01..PS-05 | Built |
| [2.4](stories/2.4-sound-and-haptics.md) | Sound and haptics | AU-01..AU-05 | Built |
| [2.5](stories/2.5-accessibility.md) | Accessibility | A11Y-01..A11Y-04 | Built |
| [1.2](stories/1.2-release-pipeline.md) | Signed release pipeline | RL-03..RL-05, RL-08..RL-10 | Approved (Built once the first tag run passes) |
| [3.1](stories/3.1-play-readiness.md) | Store listing, privacy page and graphics | PL-01..PL-08 | Built |

## Epics

- **Epic 1, Foundation and pipeline:** a buildable app, CI on every push, a signed AAB from a
  tag.
- **Epic 2, The game:** the full game, native, at parity with the web version.
- **Epic 3, Play readiness:** everything Play Console asks for, ready to paste.

## Readiness checklist (PO)

- [x] Every PRD requirement maps to at least one story.
- [x] Architecture names a module for every requirement.
- [x] Versions pinned from official pages; no preview releases.
- [x] Steps that only Piyush can do are listed in [04](04-release-and-play.md#steps-only-piyush-can-do).
