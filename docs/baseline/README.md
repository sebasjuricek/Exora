# Exora design guide

> **Archive · 1e3ce30.** This page uses the original phases and may include unbuilt proposals. Use the [2.0 guide](../README.md) for design and development.

Playable content spans Workshop, Electrical A–F, Mechanized A, [First oil](FIRST_OIL.md), [Gathering lines](GATHERING_LINES.md), [Gas House](GAS_HOUSE.md), [Tower Yard](TOWER_YARD.md), [Conversion Works](CONVERSION_WORKS.md) and [Power District](POWER_DISTRICT.md). The rest of Mechanized and Ages IV–VIII remain proposals. The [changelog](../../CHANGELOG.md) records shipped changes. The [roadmap](ROADMAP.md) separates implementation priorities from the larger design.

| If you want to… | Start here |
| --- | --- |
| Understand what the game is about | [Vision](VISION.md), then [game design](GAME_DESIGN.md) and [confirmed decisions](DECISIONS.md) |
| Follow survival and see what each age adds | [Survival progression](PROGRESSION.md) and the [eight age specifications](ages/README.md) |
| Work on the next release | [Phase B design](ages/03-mechanized.md#b--petroleum-and-industrial-power), [works inventory](catalog/petroleum.md), [delivery plan](ROADMAP.md#mechanized-b-delivery-plan) and [design review](DESIGN_REVIEW.md). Historical [pre-B](PRE_PHASE_B_REVIEW.md) and [pre-A](PRE_AGE_III_REVIEW.md) evidence |
| Design a system used by several ages | [System specifications](systems/README.md). The resource, petroleum, energy, storage, robotics and vehicle pages own their shared rules |
| Look up parts, vehicles, or destinations | [Content catalog](CONTENT_CATALOG.md) and its cross-age product catalogs |
| Implement or test a system | [Architecture](ARCHITECTURE.md), [save compatibility](SAVE_COMPATIBILITY.md), [dependencies](DEPENDENCIES.md), [contributor guide](../../CONTRIBUTING.md) and [technical references](TECHNICAL_REFERENCES.md) |
| Design models, interfaces, or effects | [Asset workflow](ASSETS.md), [visual language by age](systems/visual-language.md) and [machine interaction](systems/machine-interaction.md) |

Keep shared rules and provisional ratings in the owning system page, operating order and dependencies in the age spec, and individual entries and variants in the catalog. Decide whether a concept is approved direction or a tuning proposal before writing it into the decision record. Avoid repeating a numeric spec in several documents unless it is a worked example. Keep acceptance criteria in the roadmap and record new shipped behavior in the changelog.
