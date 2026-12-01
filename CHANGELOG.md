# Changelog

## Unreleased

- Corrected Electrical registration and compilation against NeoForge 21.1.268, repaired the Charging Dock recipe, and improved blocked-job recovery, cable limits, switch operation and fuse persistence. Electrical equipment, energy interoperability and multi-client behavior require further review.

- Implemented Age II · Electrical, phases A–F. A connected cable run moves energy between the devices that offer it and the devices that ask for it, bounded by the narrowest cable in the run; the Dynamo, Coal Generator, Steam Boiler and Steam Engine supply charge, and the Battery Bank, Battery Cell, Portable Battery and Charging Dock store and move it. Diagnostics are an inline Power Meter, a Disconnect Switch and a Fuse Box with replaceable cartridges. [Electrical specification](docs/ages/02-electrical.md)
- Added the powered production line: Electric Press, Electric Furnace, Ore Crusher, Wire Mill and Electronics Workbench, all data-driven and all sharing one panel, sided inventory and job cycle. Ore doubling runs through the Crusher and either furnace path. [Electrical catalog](docs/catalog/02-electrical.md)
- Added the Engineer's rechargeable tools and armour with per-piece charge, wear, service at the Electronics Workbench, iron fallback when depleted, netherite-equivalent attributes while charged, and tooltips that report charge and condition.
- Added the water and steam branch: Steam Boiler, Steam Engine, Electric Pump, Steam Pipe, Water Pipe and boiler venting, with explicit stall states and no destructive overload.
- Extended JEI with Ore Crushing, Wire Drawing and Electronics Assembly categories and machine usage notes, and the guidebook with four Electrical chapters.
- Existing Workshop saves keep loading: the press job format is unchanged, `PressingRecipe` gained an optional `energy` field that defaults to 640 for older files, and the new machines only add blocks and items.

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
