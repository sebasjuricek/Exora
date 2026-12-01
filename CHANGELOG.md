# Changelog

## Unreleased

- Implemented Workshop P4. Rotary Drives unlocks Shaft Segments, a manually disengaged corner coupler and an animated Water Wheel. The Mechanical Press can batch plates from sustained work with explicit authorization, route feedback and recovery when flow, the route or output space changes. P3 progression and crank jobs continue to work. The next slice is the Mechanical Dynamo and first Electrical grid. [Workshop rotary walkthrough](docs/ages/01-workshop.md#p4-survival-walkthrough)

- Added two proposed Orbital projects. The Orbital Strike Gun uses a supplied station's exhibition service, and the premium Vector Lift Meridian adds road, hover and flight modes with an optional Aurora Lens Pod. [Orbital projects](docs/ages/07-orbital-and-planetary.md#signature-orbital-projects)

- Expanded the proposed applied product catalogs with individual vehicle builds, age-specific equipment sets, optional destinations and resources, industrial products, fictional range vehicles and Valkron save migration. [Applied catalogs](docs/CONTENT_CATALOG.md#applied-product-catalogs)

- Revised the proposed eight-age campaign around applied industry. Aerospace now plans the first Moon sortie, later expedition suits qualify the Cinder, Nacre and Prism routes, and the Exora Nexus combines power, travel, computing and freight in the finale. [Progression](docs/PROGRESSION.md) · [Applied content](docs/CONTENT_CATALOG.md)

- Implemented Workshop P3. The Research Bench teaches Mechanical Working, the Mechanical Press credits a delivered plate to its starting operator, and presenting a reusable Workshop Shaft Assembly opens Age II for that player. P2 saves retain their stock and unfinished jobs. [Survival path and save compatibility](docs/ages/01-workshop.md#p3-survival-walkthrough)

- Implemented Workshop P2. Mount a Hand Crank on the press socket and stamp copper or iron blanks into matching plates. The press retains interrupted and output-blocked jobs, supports hoppers, and returns recoverable stock on dismantling. Added survival recipes, recipe-book discoveries, original models and textures, and creative tab entries. The press and both plate processes now load from the base mod instead of an opt-in development pack. [Recipes and costs](docs/catalog/01-workshop.md#hand-pressing-p2) · [Survival test](docs/ages/01-workshop.md#p2-survival-test)

- Animated the Hand Crank. Each accepted press stroke sends a block event that turns the arm and handle a quarter revolution over four ticks, using a vanilla block entity renderer and a side-loaded arm model. The mount and axle stay fixed, so holding use produces a continuous turn instead of swapping between two static poses. The crank now drives any `CrankReceiver`, with the press implementing that contract.

- Added optional JEI integration with a Mechanical Pressing category, the press as its workstation, and press usage info. The plugin loads only when JEI is present, and Exora continues to load and play without it.

- Added an Exora creative inventory tab containing the Workshop Hammer and both Metal Blanks.

- Implemented Workshop P1 manual crafting. Two iron ingots and two sticks make a reusable Workshop Hammer. Shaping one copper or iron ingot yields one matching Metal Blank and spends one of 64 uses. Added recipe-book unlocks, item names, original textures, and the Metal Blanks ingredient tag. [Workshop catalog and provisional costs](docs/catalog/01-workshop.md#manual-crafting-p1)

- Made all documented age technologies and projects part of the standard gameplay scope, with normal survival unlocks and full-age delivery tracked in the roadmap.

- Expanded the proposed campaign across all eight ages, with detailed survival paths, content inventories, 13 system specifications, a dependency review, and staged development milestones.

- Established the NeoForge 1.21.1 development scaffold with Java 21, Gradle Wrapper, mod metadata, a load-only entry point, and GitHub Actions build checks.
- Documented the vision, confirmed decisions, module boundaries, dependency candidates, eight ages, and Workshop and Electrical development priorities.
- Specified the first Workshop gameplay loop and its acceptance criteria.
