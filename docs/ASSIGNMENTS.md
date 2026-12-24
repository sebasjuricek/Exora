# Commissioning a milestone with Codex

Choose a [roadmap milestone](ROADMAP.md) and paste one prompt. A milestone may span several related assignments, commits and test cycles in one conversation. The IDs are checkpoints for validation and handoff. Continue as long as the authorized outcome requires. If the user explicitly asks for one row or a review, honor that smaller scope.

## First implementation prompt

Historical M1 example. [PR #30](https://github.com/sebasjuricek/Exora/pull/30) has landed. Consult [milestone status](ROADMAP.md) before commissioning further work.

~~~text
Implement Exora 2.0 milestone M1, Engineering foundation, in sebasjuricek/Exora from the latest main containing the 2.0 guide. Use a dedicated branch. Read AGENTS.md, CONTRIBUTING.md, docs/README.md, docs/ROADMAP.md, docs/AUDIT.md and docs/ARCHITECTURE.md. Complete 02a, 02b and 02c together.

Align offline recipe checks with actual Java decoding for gas process rates and optional slag recovery. Exercise valid boundaries and invalid packs. Preserve default progression and petroleum bills. Prove a named Assembly Bench view and recipe-ID selection against existing behavior, including wide values, stale reloads and hopper use. Guard server actions against replacement, denial, replay and competing viewers. Preserve queued stock through restart and document the save support boundary.

Own necessary prerequisites, tests, fixes and documentation within M1. Adapt the internal order as justified and keep acceptance evidence by ID. Use coherent commits. Run the relevant Python checks, Java 21 build, targeted regressions, dedicated-server and client checks, and verify recovery. Report unavailable checks explicitly. Leave gameplay balance, art rollout, factory development and later milestones out of scope. Push the branch and open an unmerged PR against main with results, remaining risks and the next recommended milestone. Never merge.
~~~

## Reusable implementation prompt

Replace M6 with the authorized milestone. The example covers the entire factory and computing milestone.

~~~text
Complete Exora 2.0 milestone M6 in sebasjuricek/Exora. Use the latest main and a dedicated branch. Read AGENTS.md, CONTRIBUTING.md, docs/README.md, docs/SCOPE.md, docs/ROADMAP.md and the owning specifications. Resolve the milestone’s dependencies against actual source and tests. State the assignment card briefly, then proceed through all related steps. Implement necessary supporting work, make routine decisions, adjust the internal plan when justified, test, fix discovered issues and update the relevant documents and status.

Keep each acceptance case traceable to its ID and make coherent commits. Validate the complete player workflow, failure and recovery, compatibility and performance where applicable. Follow the escalation rules in AGENTS.md. Report actual checks, open risks, deferred cases and the next milestone. Push the branch and open an unmerged PR against main. Do not merge.
~~~

## Resume existing work

~~~text
Continue the authorized Exora milestone on the existing branch and open PR identified in this request. Reconstruct progress from AGENTS.md, the roadmap, Git history, the PR, current files and test evidence. Preserve unrelated changes. Verify completed checkpoints as needed and finish the remaining in-scope prerequisites, implementation, fixes, tests and documentation. Update that same PR with a concise evidence summary. Do not merge or start another milestone.
~~~

## Independent review prompt

~~~text
Review the current Exora milestone branch against its base, AGENTS.md, its roadmap steps and the owning specifications. Work read-only. Check dependency coverage and compare the integrated player workflow with the individual acceptance cases. Trace success, interruption and recovery. Report prioritized findings with file and line, impact, minimal reproduction and missing evidence. Separate observed failures from risks. Do not edit, publish or merge.
~~~

## Standard assignment card

| Field | What to record once for the milestone |
| --- | --- |
| Objective | Milestone ID, intended player result or engineering invariant and why it matters |
| Scope | Included steps, supporting work, affected owners and explicit exclusions |
| Dependencies | Starting revision and branch, prerequisite evidence, missing work to supply within scope and fallback route |
| Requirements | Owning specifications, player defaults, technical and artistic constraints, permissions and compatibility |
| Acceptance criteria | Per-ID checks and an integrated end-to-end proof with failure and recovery cases |
| Validation | Commands, fixtures, variants, measurements and evidence to retain |
| Stopping conditions | Finish the authorized outcome. Pause only affected work for a genuine blocker or a decision under [AGENTS.md](../AGENTS.md). Never mark missing evidence as passed. |
| Delivery | Requested branch or PR, coherent commits, documentation, verification, remaining risks and next milestone |

Keep the card in the plan or review. Update the roadmap when dependencies change. A status line can be as short as “02b verified at revision X · stale recipe rejected · restart covered by 02c.” Record exact remaining cases when resuming later. A milestone may use one review with multiple commits. Follow explicit local-only or existing-PR instructions over the example delivery language.
