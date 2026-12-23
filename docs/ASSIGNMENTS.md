# Working with Codex

Use one new conversation per [roadmap row](ROADMAP.md). Paste the prompt for 02a after this documentation lands on main. If it is still under review, use its head for **planning** or explicitly request a stacked branch. Never assume that another chat's workspace or test result exists.

## First implementation prompt

~~~text
Work in sebasjuricek/Exora from the latest main containing the 2.0 design guide. Read AGENTS.md, docs/README.md, docs/ROADMAP.md row 02a, docs/AUDIT.md and CONTRIBUTING.md. Take only 02a on a dedicated branch. Compare tools/check_progression.py with the actual GasRecipe.Order validation and the furnace recovery rules. Add small positive and negative fixtures covering valid rates, dressing at 25 FE/t, molding at 17 FE/t, and steel with and without the extra slag port. Require a useful explanation for failures. Preserve default survival reachability, petroleum construction costs and installed recipe balance. Test the affected validation paths and record exact results, limitations and the next eligible ID. Do not redesign gameplay or start 02b. Commit, push and open an unmerged PR against main with the evidence. Stop there.
~~~

## Reusable prompt for any active row

Replace `07e` with one eligible ID. This example commissions multistep production.

~~~text
Take Exora 2.0 assignment 07e only in sebasjuricek/Exora. Start on current main and read AGENTS.md, docs/README.md, docs/ROADMAP.md and the owning specification. Verify the prerequisites in source and tests. Use docs/ASSIGNMENTS.md to state the assignment in eight fields, then implement it on a dedicated branch without waiting for routine approval. Exercise each acceptance case, one interruption and one recovery. Update the affected documentation, status and changelog. Report exact checks, evidence, uncertainties and the next eligible row. If a prerequisite is absent, identify the smallest missing dependency and stop before dependent edits. Commit, push and open an unmerged PR against main. Do not merge or continue into a second row.
~~~

## Art prototype prompt

~~~text
Take Exora 2.0 assignment 03b only. Use sebasjuricek/Exora, current main, AGENTS.md and the 03a inventory. Confirm 02b and 03a are present. Follow docs/ART_AND_UX.md. Prove the press, dock, lathe, mixed utility crossing and blocked tower D panel in a small review scene. Compare the chosen finishes, motion off, optional rendering paths and interface readability in repeatable captures. Report any unavailable editor or runtime checks separately. Include editable masters, export commands, evidence and the decision that should govern rollout. Stop before mass replacement. Commit on a dedicated branch, push and open an unmerged PR against main.
~~~

## Independent review prompt

~~~text
Review the current Exora assignment branch against its merge base, AGENTS.md and its single docs/ROADMAP.md row. Work read-only. Trace an ordinary survival path, a failed or interrupted operation and the recovery. Check the applicable recipe, permissions, inventory, energy, chunk, rendering and help requirements. Report findings by severity with file and line, user impact, minimal reproduction and missing evidence. Separate observed failures from risks. Do not edit, publish, merge or begin another assignment.
~~~

## Standard assignment card

| Field | Required content |
| --- | --- |
| Objective | ID, player result or engineering invariant and why it matters |
| Scope | One vertical slice, affected owners and explicit exclusions |
| Dependencies | Starting SHA, required accepted rows, existing behavior and fallback route |
| Requirements | Owning specification, data and UI contract, rights, compatibility and failure policy |
| Acceptance criteria | Observable success, denial, interruption and recovery as applicable, with quantities or evidence |
| Validation | Exact commands or play steps, variants, comparison fixture and evidence to retain |
| Stopping conditions | Done at this row's proof. Stop earlier for a real missing dependency, unsafe loss, contradictory constraints or inaccessible required evidence after reasonable recovery. Report what remains. |
| Delivery | Requested branch and review destination, change summary, links, checks run and skipped, known limitations, status update and next eligible row |

State this card briefly in the working plan or PR. Do not create a parallel backlog. If a row needs several PRs, name the current device or case, list the remaining acceptance cases under the same ID and keep dependent work pending. Local-only requests override publishing language in these examples.
