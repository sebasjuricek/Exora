# Changelog

## Unreleased

- [Electrical B](docs/MANUFACTURING.md) adds a live load dial, moving reel and assembly tool, firing and heating chambers, cable and component art, spatial cues and keyboard port views. JEI shows minimum processing time. The guide walks through the first circuit board.
- Stale automation handles stop transferring. The workbench waits for a new selection if a pack removes its recipe. Paid batches retain their saved inputs, cost and output. Existing recipes, yields and generation rates remain unchanged.

- [Electrical A](docs/ELECTRICAL.md) adds direct iron and copper ingot pressing alongside Metal Blanks. One plate still costs 640 FE. Keep the Mechanical Press for startup and unpowered work.
- Rebuilt the Dynamo, Electric Press and Local Cable with marked rear ports, a working dial, a die that follows paid work, subtitled audio and keyboard port views. Cached ports reject stale transfers. Update clients and server together.

- Added Electrical and Mechanized navigation spreads to the Exora Guidebook. Find field surveying under Electrical and the six oil projects under Mechanized C. The [stage index](docs/PROGRESSION.md) links playable systems and design targets to their source and checks.

- [M3 Workshop · 04a](docs/WORKSHOP.md) adds direct batch forming. Hold ingots and equip the hammer in your offhand to load up to 16 blanks. Tap the crank for one stroke or hold to finish one blank. Release between plates. Recipes, yields and tool costs are unchanged.
- Sneak-use now unloads queued blanks. Only the job starter can return the reserved blank through the confirmation in the panel. The server checks the current machine and operator. **Back up the complete world and update both sides together.** Read the [press save boundary](docs/ARCHITECTURE.md#mechanical-press-contract--m3) before upgrading.
- Rebuilt the press, crank, hammer, blanks, plates, shaft, wire and insulator. Added a working wheel, revised die motion, five spatial cues with subtitles, a port view, native hints and illustrated help.

- Matched offline gas rate and port validation to the installed recipe codecs. Separated steel output from optional slag recovery. Installed costs and recipes are unchanged.
- Bound shared Assembly Bench changes to recipe IDs, the current viewer, menu session and machine. Preserved paused orders and queued inputs through reloads. Unsupported records are suspended for recovery. **Back up before updating clients and server together.** See [supported saves](docs/ARCHITECTURE.md#supported-saves-and-recovery).
- Added the [asset census](docs/ASSET_CENSUS.md), original machinery, interface and sound studies, and [in-game comparisons](docs/FOUNDATIONS.md). Study assets stay outside the release JAR.

- Established the [Exora 2.0 design](docs/README.md), [audit](docs/AUDIT.md) and [assignment roadmap](docs/ROADMAP.md). Preserved the original gameplay guides and proposals in [the baseline library](docs/baseline/README.md). Recorded [feature scope](docs/SCOPE.md), direct terminal crafting, scalable network rules and milestone delivery. Documentation only. The current game, assets and saves are unchanged.

- Added [Power District](docs/baseline/POWER_DISTRICT.md) for Mechanized B6. Craft a Turbine Rotor from two Carbon Inserts, build the Gas Turbine Hall and run two independently switched feeders on one Industrial Gas supply. The Reserve Relay calls a standby generator on usable bank charge. Includes governor integration, original animated and audio assets, JEI and Guidebook pages, metered commissioning and recovery tests. Earlier power still supplies the Age IV stock list. Back up worlds and update clients and servers together.

- Added [Conversion Works](docs/baseline/CONVERSION_WORKS.md) for Mechanized B5. Use Conversion Liners in Compression Blocks and a recoverable Bulk Head. Choose between two road blends and a matched Station Diesel and Gas Engine pair. Added three converter orders, Carbon Inserts, Station Oil with both pipe tiers, the Load Governor, original models and sounds, JEI recipes, guide pages and dispatch tests. Back up existing saves and update both sides together.

- Fixed intermittent electrical GameTest failures at chunk boundaries by keeping the equipment inside the test structure. Gameplay and saved data are unchanged.
- Added [Tower Yard](docs/baseline/TOWER_YARD.md) for Mechanized B4. Build a fixed Fractionating Tower, use Naphtha in three orders, meter Motor Fuel into cans or generate 192 FE/t. Added industrial wiring and protection, Level II cells, packs, banks and docks, recipe and guide integration, original art and recovery tests. Drain a Level II bank before moving it. Update clients and servers together.

- Implemented [Mechanized B3 · Gas House](docs/baseline/GAS_HOUSE.md). Added the Separator, Gas Dresser, Gas Engine, Blend Drum, Materials Processor, gas and settled-oil options for existing stills, five fluid grades, Header Pipe, Storage Silo, molded fittings and Isolation Pads. Added guide entries, JEI orders, section plans, animated machinery and first-seals regression tests.
- Implemented [Mechanized B2 · Gathering lines](docs/baseline/GATHERING_LINES.md). Added five Grease Mill jobs, Journal Bearings, Bitumen Lines and Bales, Asphalt, Transfer Stations, three valves, Line Crossings, Flow Meters and Tank Switches. Sending Storage Tanks can split long runs for free. Fixed cached pipe routes continuing across a chunk that had lost server access. Added in-game instructions, original models, operating panels and recovery tests. Back up existing worlds and update both sides together.

- Implemented [Mechanized B1 · First oil](docs/baseline/FIRST_OIL.md). Survey paired oil pockets in existing chunks, sample and smelt Bauxite, and assemble a Pumpjack and charcoal Field Still on earlier power. Transfer three grades with cans, lines and tanks. Supply up to 80 FE/t from Field Oil. Added original machinery, service panels, sealed recovery, JEI and guide entries, and dedicated tests. Use matching builds and back up a world before upgrading.

- Expanded the [Mechanized B proposal](docs/baseline/ages/03-mechanized.md#b--petroleum-and-industrial-power) into six survival projects, with [plant plans](docs/baseline/catalog/petroleum.md), processing and power budgets, asset direction and a [future test plan](docs/baseline/ROADMAP.md#mechanized-b-delivery-plan). Documentation only. No gameplay, assets or save changes.

- Prepared [Mechanized Phase B](docs/baseline/PRE_PHASE_B_REVIEW.md) without adding gameplay content. Existing pipes and conductors now use rated connections, tank exchanges and machine trays publish complete conversions, and large work costs and gauges retain their values. Keep clients and servers on matching builds. Added network measurements, save and menu regression tests, and reproducible petroleum design calculations.

- Implemented [Mechanized Phase A](docs/baseline/ages/03-mechanized.md#a--materials-and-foundry). Build a brick Industrial Furnace on Electrical power, recover optional slag, turn rods and axles, and assemble frames, actuators, controls and drivetrains. Belts, exact-match gates, crates with a reserve setting and local redstone controllers connect the stations. Added a live layout diagram, animated machinery, JEI categories, Patchouli instructions, saved orders and [validation results](docs/baseline/ROADMAP.md#mechanized-phase-a-validation).

- Prepared for Age III without adding gameplay. Fixed a reload crash when stored slot counts disagree with a machine layout. Shared the loaded-chunk lookup and defaulted new development servers to loopback. Added a [GeckoLib bench meter and editor workflow](docs/baseline/ASSETS.md), automated recipe and export checks, and a [technical review](docs/baseline/PRE_AGE_III_REVIEW.md).

- Refined the proposed eight-age design around petroleum, factory networks, abstract robot expeditions, collectible cars and accessible flight. Defined legacy-world resource behavior, linked later destinations to specific technology, and added an eight-age visual standard and design guide.

- Documented the proposed Mechanized and Applied Technology phases, civilian vehicle and robot applications, optional field systems, graded fuel and launch supply, seven storage levels, and distinct age presentation. Reviewed the external vehicle and combat architecture references.

- Implemented Electrical Phase F. Buffer 8,000 mB of water between the Electric Pump and Steam Boiler. Add local FE, operating-state and redstone lamps, and use Ash and Tailings in industrial construction. Workshop and Electrical panels share gauge and slot conventions, show more operating and connection details, and distinguish actual transfer from rated capacity. External FE pulls can combine multiple supplies within cable limits. Fluid pipes rotate delivery between valid destinations. Added guidebook diagrams, JEI utility information and regression coverage. [Electrical Phase F](docs/baseline/ages/02-electrical.md#phase-f-workshop-utilities)

- Implemented Electrical Phase E. Five Engineer’s tools and four armor pieces draw from individual cells. The Electric Press forms their iron fittings and the Electronics Workbench assembles and services their drives. Charge powers conventional netherite performance, with iron fallback below 20 FE. Added capacity wear, Unbreaking and Mending support, original gauge sprites and worn armor textures, JEI recipes and two Patchouli entries. [Manufacturing and servicing](docs/baseline/ages/02-electrical.md#engineers-equipment)

- Implemented Electrical Phase D. Build a water-fed Boiler and Steam Engine, drive an existing Dynamo, and automate a dual-output Ore Crusher. Typed water and steam pipes, a relief valve, and an electric pump support a continuous installation. Crushed raw ore yields two ingots after smelting, with Tailings for aggregate flooring. Added original models, active machine feedback, live tank panels, JEI processes and Patchouli wiring and recovery entries. [Electrical Phase D](docs/baseline/ages/02-electrical.md#phase-d-steam-drive-and-ore-production)

- Rated stationary storage and per-item portable charge separately. Battery Bank menus carry full-width capacities without changing earlier saves or Phase C rates.

- Implemented Electrical Phase C. Store power in a configurable Battery Bank, charge cells and portable packs, isolate and protect branches, and use rechargeable work lights and field meters. Includes original utility models, live panels, JEI recipes and Patchouli guides. [Electrical Phase C](docs/baseline/ages/02-electrical.md#phase-c-local-utility-and-storage)

- Implemented Electrical Phase B repeat production. Run a Coal Generator, Electric Furnace, Wire Mill and Electronics Workbench, form cases and contacts at the Electric Press, and meter flow through mixed Local and Reinforced Cable. Added component recipes, stocked trays, original models with working machinery, optional JEI recipes and Patchouli walkthroughs. [Electrical Phase B](docs/baseline/ages/02-electrical.md#phase-b-repeat-production)

- Implemented Electrical Phase A. Shape wire and ceramic insulators with the Workshop Hammer, then build a hand-cranked Dynamo, Local Cable and Electric Press. The press makes iron and copper plates with Forge Energy and keeps its in-flight work across interruptions. Includes optional JEI recipes and a Patchouli circuit guide. [Electrical Phase A](docs/baseline/ages/02-electrical.md#phase-a-first-local-circuit)

- Refined the proposed Electrical manufacturing, ore-doubling and Engineer’s rechargeable equipment design; reviewed applied technologies and removed artificial technology gates. No new gameplay is implemented.

- Added an inventory and progress panel, a visible ram and stock, local redstone pause, and comparator output to the Mechanical Press. Added the optional Patchouli guidebook and direct JEI recipe access. [Workshop controls](docs/baseline/ages/01-workshop.md)

- Removed the former Electrical grid and research progression. Workshop manufacturing remains available through physical inputs and equipment. The new Electrical approach is a [design proposal](docs/baseline/ages/02-electrical.md).

- Added two proposed Orbital projects. The Orbital Strike Gun uses a supplied station's exhibition service, and the premium Vector Lift Meridian adds road, hover and flight modes with an optional Aurora Lens Pod. [Orbital projects](docs/baseline/ages/07-orbital-and-planetary.md#signature-orbital-projects)

- Expanded the proposed applied product catalogs with individual vehicle builds, age-specific equipment sets, optional destinations and resources, industrial products, fictional range vehicles and Valkron save migration. [Applied catalogs](docs/baseline/CONTENT_CATALOG.md#applied-product-catalogs)

- Revised the proposed eight-age campaign around applied industry. Aerospace now plans the first Moon sortie, later expedition suits qualify the Cinder, Nacre and Prism routes, and the Exora Nexus combines power, travel, computing and freight in the finale. [Progression](docs/baseline/PROGRESSION.md) · [Applied content](docs/baseline/CONTENT_CATALOG.md)

- Implemented the Workshop Shaft Assembly and recoverable press reservations. The original saved inventory and job format remain supported. [Save compatibility](docs/baseline/SAVE_COMPATIBILITY.md)

- Implemented Workshop P2. Mount a Hand Crank on the press socket and stamp copper or iron blanks into matching plates. The press retains interrupted and output-blocked jobs, supports hoppers, and returns recoverable stock on dismantling. Added survival recipes, recipe-book discoveries, original models and textures, and creative tab entries. The press and both plate processes now load from the base mod instead of an opt-in development pack. [Recipes and costs](docs/baseline/catalog/01-workshop.md) · [Survival test](docs/baseline/ages/01-workshop.md)

- Animated the Hand Crank. Each accepted press stroke sends a block event that turns the arm and handle a quarter revolution over four ticks, using a vanilla block entity renderer and a side-loaded arm model. The mount and axle stay fixed, so holding use produces a continuous turn instead of swapping between two static poses. The crank now drives any `CrankReceiver`, with the press implementing that contract.

- Added optional JEI integration with a Mechanical Pressing category, the press as its workstation, and press usage info. The plugin loads only when JEI is present, and Exora continues to load and play without it.

- Added an Exora creative inventory tab containing the Workshop Hammer and both Metal Blanks.

- Implemented Workshop P1 manual crafting. Two iron ingots and two sticks make a reusable Workshop Hammer. Shaping one copper or iron ingot yields one matching Metal Blank and spends one of 64 uses. Added recipe-book unlocks, item names, original textures, and the Metal Blanks ingredient tag. [Workshop catalog and provisional costs](docs/baseline/catalog/01-workshop.md)

- Made all documented age technologies and projects part of the standard gameplay scope, with ordinary survival manufacturing and full-age delivery tracked in the roadmap.

- Expanded the proposed campaign across all eight ages, with detailed survival paths, content inventories, 13 system specifications, a dependency review, and staged development milestones.

- Established the NeoForge 1.21.1 development scaffold with Java 21, Gradle Wrapper, mod metadata, a load-only entry point, and GitHub Actions build checks.
- Documented the vision, confirmed decisions, module boundaries, dependency candidates, eight ages, and Workshop and Electrical development priorities.
- Specified the first Workshop gameplay loop and its acceptance criteria.
