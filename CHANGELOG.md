# Changelog

## Unreleased

- Implemented Electrical Phase B repeat production. Burn coal or charcoal in a rear-output 24 FE/t Coal Generator, smelt vanilla recipes in an Electric Furnace, draw six wire per copper plate at a Wire Mill, and assemble six components with exact tray matching in an Electronics Workbench. Reinforced Cable and the inline Power Meter join the 128 FE/t tier. The meter shows actual flow, a 20-tick average, ingress direction and peak. The Phase A press gains a fitting slot and preserves saved work. Machines accept rear FE, top input and bottom output, persist reserved jobs, stop on full output, and recover stock when broken. Added Phase B GameTests, JEI categories including a dedicated Electric Smelting category with the 800 FE cost, Patchouli generation, processing and component pages, original assets, crafting recipes and block recipe unlocks. [Electrical Phase B](docs/ages/02-electrical.md#phase-b-repeat-production) · [Content catalog](docs/catalog/02-electrical.md)

- Implemented Electrical Phase A. Shape wire and ceramic insulators with the Workshop Hammer, then build a hand-cranked Dynamo, Local Cable and Electric Press. The press makes iron and copper plates with Forge Energy and keeps its in-flight work across interruptions. Includes optional JEI recipes and a Patchouli circuit guide. [Electrical Phase A](docs/ages/02-electrical.md#phase-a-first-local-circuit)

- Refined the proposed Electrical manufacturing, ore-doubling and Engineer’s rechargeable equipment design; reviewed applied technologies and removed artificial technology gates. No new gameplay is implemented.

- Added an inventory and progress panel, a visible ram and stock, local redstone pause, and comparator output to the Mechanical Press. Added the optional Patchouli guidebook and direct JEI recipe access. [Workshop controls](docs/ages/01-workshop.md)

- Removed the former Electrical grid and research progression. Workshop manufacturing remains available through physical inputs and equipment. The new Electrical approach is a [design proposal](docs/ages/02-electrical.md).

- Added two proposed Orbital projects. The Orbital Strike Gun uses a supplied station's exhibition service, and the premium Vector Lift Meridian adds road, hover and flight modes with an optional Aurora Lens Pod. [Orbital projects](docs/ages/07-orbital-and-planetary.md#signature-orbital-projects)

- Expanded the proposed applied product catalogs with individual vehicle builds, age-specific equipment sets, optional destinations and resources, industrial products, fictional range vehicles and Valkron save migration. [Applied catalogs](docs/CONTENT_CATALOG.md#applied-product-catalogs)

- Revised the proposed eight-age campaign around applied industry. Aerospace now plans the first Moon sortie, later expedition suits qualify the Cinder, Nacre and Prism routes, and the Exora Nexus combines power, travel, computing and freight in the finale. [Progression](docs/PROGRESSION.md) · [Applied content](docs/CONTENT_CATALOG.md)

- Implemented the Workshop Shaft Assembly and recoverable press reservations. The original saved inventory and job format remain supported. [Save compatibility](docs/SAVE_COMPATIBILITY.md)

- Implemented Workshop P2. Mount a Hand Crank on the press socket and stamp copper or iron blanks into matching plates. The press retains interrupted and output-blocked jobs, supports hoppers, and returns recoverable stock on dismantling. Added survival recipes, recipe-book discoveries, original models and textures, and creative tab entries. The press and both plate processes now load from the base mod instead of an opt-in development pack. [Recipes and costs](docs/catalog/01-workshop.md) · [Survival test](docs/ages/01-workshop.md)

- Animated the Hand Crank. Each accepted press stroke sends a block event that turns the arm and handle a quarter revolution over four ticks, using a vanilla block entity renderer and a side-loaded arm model. The mount and axle stay fixed, so holding use produces a continuous turn instead of swapping between two static poses. The crank now drives any `CrankReceiver`, with the press implementing that contract.

- Added optional JEI integration with a Mechanical Pressing category, the press as its workstation, and press usage info. The plugin loads only when JEI is present, and Exora continues to load and play without it.

- Added an Exora creative inventory tab containing the Workshop Hammer and both Metal Blanks.

- Implemented Workshop P1 manual crafting. Two iron ingots and two sticks make a reusable Workshop Hammer. Shaping one copper or iron ingot yields one matching Metal Blank and spends one of 64 uses. Added recipe-book unlocks, item names, original textures, and the Metal Blanks ingredient tag. [Workshop catalog and provisional costs](docs/catalog/01-workshop.md)

- Made all documented age technologies and projects part of the standard gameplay scope, with ordinary survival manufacturing and full-age delivery tracked in the roadmap.

- Expanded the proposed campaign across all eight ages, with detailed survival paths, content inventories, 13 system specifications, a dependency review, and staged development milestones.

- Established the NeoForge 1.21.1 development scaffold with Java 21, Gradle Wrapper, mod metadata, a load-only entry point, and GitHub Actions build checks.
- Documented the vision, confirmed decisions, module boundaries, dependency candidates, eight ages, and Workshop and Electrical development priorities.
- Specified the first Workshop gameplay loop and its acceptance criteria.
