# Working on one feature

Name the outcome. A machine name alone works. Add an age and stage if the name is ambiguous. Use the [stage index](PROGRESSION.md) to find the owning spec, then the [source map](ARCHITECTURE.md#find-a-feature) and [checks](../CONTRIBUTING.md). Include an existing branch or PR if work has started.

## Examples

> Age II, Phase D, Stage D2 — Steam Generation. Check whether the Boiler keeps its remaining burn when steam backs up across a restart. Fix a reproduced loss, add focused coverage and open a PR. Preserve rates and port faces.

Start at [II-D2](PROGRESSION.md#ii-d2--steam-generation). Check the water and fuel inputs, break downstream demand, reload, then reconnect the engine. Compare tank levels and paid burn. A change to the crusher is outside that request.

> Review the blocked D outlet in Age III, Phase C, Stage C4 — Tower Yard. Trace the on-screen explanation to the actual obstruction. Report findings with paths and a reproduction. Read only.

Start at [III-C4](PROGRESSION.md#iii-c4--tower-yard). Compare the column layout, panel, fluid grade, recipe and rotation tests. Leave other refinery stages unchanged.

## Resume unfinished work

Use the existing PR description as the handoff. If work is local, keep the same short note with the branch until review. Update it when the stopping point changes. Include only what another contributor needs.

- **Where** — branch, PR or local head, base and important files
- **Done** — observable changes, checks and tested configuration
- **Remaining** — known failure or missing proof, owner decision if any and next action

Read the note and compare it with Git and the current diff before continuing. Reuse evidence for unchanged behavior. Update the same PR and stop when the requested outcome is covered. Keep enduring decisions in the [decision log](README.md#decision-log).

[Historical prompts and card](https://github.com/sebasjuricek/Exora/blob/3b37b842e588576b6afb7e7e5d078b235a80692a/docs/ASSIGNMENTS.md) are preserved for interpreting earlier reviews.
