# Field Systems

[Progression and gaps](PROGRESSION.md#iii-e--field-systems) · [Build order](ROADMAP.md#phase-e) · [Shared controls](ARCHITECTURE.md#mechanized-integration) · [Art sheet](ART_AND_UX.md#mechanized-production)

**Elective design.** Protect an oil camp, lend out a motor pool, run a radar exercise or defend a working shift. Every civilian product through the Nexus remains obtainable with this entire branch disabled. These are original Minecraft effects and proposed game costs. No real weapon construction, guidance, explosive materials or physical performance simulation.

**Continuity.** [Closed PR #37](https://github.com/sebasjuricek/Exora/pull/37) and its [eight-stage yard](https://github.com/sebasjuricek/Exora/blob/63a2c721ae3f12b2644a684ac460cd4ea550cda7/docs/FIELD_SYSTEMS.md) establish the Security Gate, Watch Post, Pulse Sentry, Pulse Tiles, Patrol Dock, adjacent Command Post, Bastion and manual yard trial. Preserve their intent and [restricted server policy](https://github.com/sebasjuricek/Exora/blob/63a2c721ae3f12b2644a684ac460cd4ea550cda7/src/main/java/exora/security/DefensePolicy.java). The code and study assets stayed off main. The fleet, artillery, armor, network and recovery specifications here extend that trial.

## Rules that protect multiplayer worlds

[III-E1 Fortification & Access Security](#iii-e1--fortification--access-security) · [III-E2 Surveillance, Detection & Early Warning](#iii-e2--surveillance-detection--early-warning) · [III-E3 Automated Defensive Platforms](#iii-e3--automated-defensive-platforms) · [III-E4 Conventional Ordnance & Missile Systems](#iii-e4--conventional-ordnance--missile-systems) · [III-E5 Reconnaissance & Military Robotics](#iii-e5--reconnaissance--military-robotics) · [III-E6 Command, Control & Defense Networking](#iii-e6--command-control--defense-networking) · [III-E7 Ground Combat Equipment & Armored Warfare](#iii-e7--ground-combat-equipment--armored-warfare) · [III-E8 Military Infrastructure & Field Operations](#iii-e8--military-infrastructure--field-operations)

| Server mode | What works | Hard boundary |
| --- | --- | --- |
| Disabled | Civilian world. Security-only ACLs, barriers, observations and maintenance can be enabled separately. | No game effects, scoring or loading. Collections, surveillance and scenarios have separate switches. |
| Practice, default when range play is permitted | Inert marked props, optional score, flags and modeled shields at a registered local range. | No damage, movement of other players, terrain changes or live stock use. Works in Peaceful. |
| Scenario | Explicitly enabled supervised zone and current operator. Fictional hostile effects require `exoraDefense` enabled and non-Peaceful difficulty. | Rule defaults false. No player damage even with team enrollment. No griefing, friendly fire, area damage or inherited targeting rights. |

Initial hostile eligibility is exact ordinary unnamed zombie, plus ordinary skeleton only by local opt-in. Reject allies, named mobs, riders, mounts, pets, players, vehicles, unknown types and protected positions. Team consent permits scoring on enrolled props only. Server caps may reduce reach, stock, concurrent devices and duration. Block modification remains zero. A later pack may only select reviewed effect kinds within server bounds. Never load scripts or arbitrary entity effects from a card.

**One action contract.** Require current server actor, active hand or seat, authorized site and fitting, instance revision, loaded cells, clear permitted path, matching stock, full resource quote, cooldown and eligible subject. Validate at admission and at effect time. Honor event cancellation, world borders and claim denials. Fail closed for an unverified protection integration. Require live supervisor in dimension for autonomous work. A mode change or lost grant invalidates pending commands immediately. Stand down on loss of owner, unloading, hold, Peaceful or rule change. On restart re-arm locally.

~~~text
safe → inspect → permitted → reserve → accepted release → resolved / intercepted / expired
  ↑      ↘ deny with reason       ↘ return before release            ↓
  └────────────────────── cool and reconcile one receipt ──────────┘
~~~

A reservation excludes stock from every loader. Direct pulse commits on an accepted game hit. A launched token commits on spawn. A canceled pre-release returns held resources. A missed or expired launch never refunds spent stock. Persist nonce, item components, paid FE, cooldown, site generation and last result. Record an unresolved release before exposing its effect. On ambiguous restart retire it without replay, hold disputed custody for review and report the affected receipt. Never retry damage. Cosmetically interpolate an approved trace. Disable flash, rumble and camera kick independently. Provide captions and steady high-contrast mode symbols.

## Build and run a scenario

Except where specified, bench bills in this chapter are **proposed** 2,880 FE orders at up to 48 FE/t with no fluid or waste. Each yields one fitting. Use established plate, frame, circuit, rod, actuator, control, Ceramic Insulator, Lined Case, seal and contact families. A **Guard Plate** is two fitted panels and Polymer at 1,920 FE. A **sealed pod** is a Guard Plate, glass and control. Match the actual Steel Frame, Iron Pressed Plate, Basic Circuit, Linear Actuator, Control Assembly, Seal Ring and Electrical Contact for the shortened names above. A **range fixture** is a rail-compatible jig from actuator, control, frame and dye. A **profile card** uses paper, dye and a contact at the grid. It carries a reviewed profile ID. Setting the card cannot grant permission. Fit it at a Range Console (glass, control, relay and frame, no Factory Desk required). Station-owned trays display allowed fittings, role, stock, policy, duration, limits and reason for denial. A Range Locker combines an E1 locker with a card in the fixture. Keep a fitted drawer for that card. The console opens a practice session only after validating the zone, exit and props. For a two-person drill, place four painted flags and a shelter marker on the inside of a closed boundary. Assign one operator per station. Verify an unobstructed exit, then choose **Start practice**. Trial a 200-tick round. Count one point per distinct flipped flag per side and one for a successful shield or intercept. A tied score stays tied. At expiry, freeze the score, disarm stations and reset only registered props. Closing early never rolls material back or grants resources.

**Dependency order.** The gate, Watch Post and adjacent status console run on dry parts. A3 sheets and C3 molds add Guard Plates, powered armor and sealed equipment. One E4 fixture makes a practice line before any active platform. Build a pedestal or wear a kit without Vehicle Works. The mobile artillery socket requires the stationary table first. The command line and industrial network can both be absent during local practice. Inspect, confirm, spend, cool, recover. Reconcile all remaining stock on close.

## III-E1 · Fortification & Access Security

Build a safe exit before automating entry. Place an unpowered gate, claim locally, crouch-use to toggle online team access and test an outsider. Use a printed visitor pass for the next delivery. A pass references an issuer, zone, role, holder, expiry and revision. Copying the item confers no new grant. Team membership is checked live. Removing a user invalidates all matching sessions.

| Installation | Bill and operation | Failure or escape |
| --- | --- | --- |
| Riveted wall, viewing slit, mesh fence | Four wall segments from a frame and two plates. Swap one plate for glass or grating in separate orders. Passive cover and sight lines. | Blocks obey normal mining and claim rules. No invisible protected region. |
| Security Gate, blast shutter | Frame + actuator + Control Relay. Add Guard Plate pair for shutter. Gate opens for 60 ticks. Shutter accepts a paid 40 FE cycle. | Defer closing on occupancy. Interior release opens manually, including on brownout. Tailgating remains possible. |
| Electric fence | Mesh, Insulator and relay, 2 FE/t while enabled. A crossing increments a warning and flashes a striped post. | No contact damage. A dead circuit becomes an ordinary fence. |
| Checkpoint and credential press | Control, plate and two contacts. Paper pass or reusable keyed badge from plate and contact. | Display holder, scope and expiry. Local owner may revoke or issue replacements. |
| Protected locker and service hatch | Buffer Crate, control and Guard Plate. Exterior intake is deposit-only. Owner separately exposes a restock face. | Refuse unauthorized opening, break, hopper and network reads. Seal contents under one ID on approved removal. |

Keep access control separate from build rights. Break, rotation and relocation invalidate bindings. Show a raised bolt for denied access, recessed bolt for open, diagonal stripe on obstruction, local override handle on the safe side and paired mechanical sounds. Check entry from both sides during outage, passage with a vehicle, revocation mid-cycle and two users reaching for one locker stack.

## III-E2 · Surveillance, Detection & Early Warning

Fit a Watch Post (glass, circuit, rod and relay) above the gate. Its lens samples visible authorized space within ten blocks every ten ticks for 2 FE. Ring once on acquisition. Use a status pin and ordinary redstone for the gatehouse bell. Mark stale coordinates with age. Wire alarms independently because a redstone signal inhibits an E3 platform.

| Upgrade | Build and trial | Information and tradeoff |
| --- | --- | --- |
| Motion strip, proximity puck, perimeter pair | Contact and relay with grating, glass or two rods respectively. 1 FE/sample. Pair posts by hand over ≤16 loaded blocks. | Report change, occupancy or crossed segment. No private names. Machinery traffic can be filtered by owner-issued passes. |
| Yard camera, monitoring terminal | Sealed pod + actuator, or control + glass + two contacts. 4 FE/sample. | Authorized sector diagram with silhouettes and timestamps. Select one feed, step between four bookmarks. Occlusion and private zones mask cells. No remote world rendering or raw chunk transfer. |
| Sweep radar | Post + motor + coil + frame, 16 FE/sweep, range 32, interval 40 ticks. | Coarse sector and confidence for enrolled drones, vehicles and practice tokens. No wall-penetrating player tracking. Sacrifice refresh for coverage. |
| Annunciator and beacon | Relay, glass and redstone. One pulse per transition. | Distinct lamp shapes for crossing, confirmed contact and lost link. Acknowledge silence locally without clearing evidence. |

Classify **unknown → observed → confirmed → stale → clear**. Two consecutive eligible samples of the same ID confirm. A missed sample immediately withdraws engagement eligibility. Retain last observation for 100 ticks, then clear. Show owner-authorized friendly device, practice prop, permitted hostile or unknown. Unknown cannot promote to hostile by a client label. Deduplicate nearby reports by site and observed ID. Limit each query to 24 candidates, rotate sectors and cap visibility rays. Flag saturation. A live platform must perform its own final check. Restrict history to 32 events per zone and erase private detail on revocation.

## III-E3 · Automated Defensive Platforms

Build a stationary cradle from a Watch Post, two actuators, Guard Plate and control at 4,800 FE. Fit one reviewed module while safe. It owns power buffer, stock, setting, supervisor, wear, cooldown and inhibit flag. A local authorized player inserts compatible stock and arms in person. Redstone, command stop and local stop all override fire. Removing a module requires safe state, a clear return slot and a stopped session.

| Mount | Fitting and per-action trial | Gameplay choice |
| --- | --- | --- |
| Pulse Sentry | Cradle + sealed pod. One Pulse Tile, 120 FE, seven-block envelope, five game damage before modifiers, three service intervals cooling. | One eligible mob after two sightings. The bright lens shows clear sight to both sides. Blocked view means no debit. |
| Turnwheel rotary | Drivetrain and control. One Tile and 80 FE per authorized beat, three beats maximum, two points each. | Pressure on practice waves, longer six-interval cool. Recheck each beat. Faster stock draw. |
| Anvil heavy emplacement | Two Guard Plates and matched drive. One Crest token, 360 FE, one stronger prop break or six points, eight intervals. | Slow exposed charge animation. Losing permission stops it before release. |
| Lantern specialist | Glass and capacitor. One Chalk counter and 40 FE. | Marks a practice prop or signals a safe corridor. No hostile action. |
| Catchlight interceptor | Radar and relay. One Veil token and 240 FE, six intervals. | Cancels one eligible incoming scenario entity. Cannot touch ordinary arrows, players or civilian flight. |

Use a ten-tick service interval, maximum 64 compatible units in a magazine. Display **Safe / Inhibited / Dry / Tracking / Cooling / Service** via physical flag, text and distinct motor states. Empty stock, cover, cooldown and visible limits give counterplay. After 64 accepted cycles inspect bushings at the stopped cradle. Service with Bearing Grease for continued rated cadence. Overdue service doubles cooldown. Failure never increases damage. No unattended loading from a public bus.

## III-E4 · Conventional Ordnance & Missile Systems

The range fixture stamps abstract game pieces. Equipment selects compatible pieces by authored type. Preview the zone and stock count before loading a compatible fixture. **Chalk** works everywhere in practice and cannot convert to live stock.

| Order | Inputs and result | Allowed use |
| --- | --- | --- |
| Chalk counters | Paper, dye and a blank card → 16 at 960 FE | Score, timing and harmless flag lanes. Reusable painted targets use a plate and dye. |
| Pulse Tiles | Ceramic Insulator, Copper Wire and Polymer → 12 at 1,920 FE | Sidearms, longarms and sentries. One unit per accepted use unless explicitly priced. |
| Crest, Veil or Echo counters | Guard Plate, card and two Tiles → four of the chosen kind at 2,880 FE | Heavy single-target, defensive cancellation or temporary prop signal. No physical explosive. |
| Carrier token | Sealed pod, card and Polymer → two at 3,840 FE | Consume one with one compatible counter at accepted launch. Keep counter and carrier separately countable up to then. |
| Marker Bomb | Two Echo and a card → one at 1,920 FE | Ground range prop or IV bay. Turn up to four marked flags within three blocks for 60 ticks. Never edits terrain. |

**Shared fixtures.** Fit a range pedestal (frame, control and actuator) with one launch socket (sealed pod + relay) or artillery table (two panels + actuator + control). A vehicle or authorized IV bay uses the same fitting interface and stock drawer. Large silhouettes show loaded, locked, released and cooling positions. A compatible profile card selects the family and never adds damage by itself. One operator reviews the authored prop, game range, expiry and protected boundary. These are discrete arena actions without ballistics or real targeting systems.

| Family | Fictional play and limits | Cost and response |
| --- | --- | --- |
| Ribbon rocket | Race a visible streak between painted hoops within 16 blocks. Score the last permitted hoop. | Carrier + Echo, 80 FE. Stops on blocked lane. |
| Signal Missile | Tag a selected eligible range beacon within 32 blocks. A pulsing arrival ring gives defenders time to answer. | Carrier + Echo, 240 FE. Intercept or expire within 60 ticks. |
| Glasswing missile | Carry a single shield-break mark to an enrolled prop. No damage outside the prop score. | Carrier + Crest, 320 FE. Counter with Catchlight or spend one shield. |
| Haven missile | Restore one guard pip to an enrolled convoy prop. | Carrier + Veil, 240 FE. Competes with interception supplies. |
| Bellfounder field artillery | A stationary table plays a delayed chime over a declared arena tile. Score up to four painted flags if still active. | Two Echo, 200 FE, 40-tick warning and 100-tick cool. Vacate or shield the prop. |
| Cairn self-propelled artillery | Same table on a parked heavy chassis. Trade cargo and mobility during a range turn for a second selectable lane. | Two Crest, 320 FE. Cancel before release on movement. No shot while driving. |
| Frostline support artillery | Place a short-lived luminous shelter over one friendly prop. | Two Veil, 180 FE. Occupies the table while active, one shelter per zone. |

A server-owned token carries action ID, fixture ID, expiry, policy revision, effect kind and eligible prop. Simulate only bounded authored animation states. Cap eight active tokens/site, 32/level, four props/effect and one accepted heavy action/fixture per 40 ticks or its longer cooldown. Reserve interceptor stock only against a live token. In the same tick process policy changes, expiry, accepted interceptions then arrivals in stable ID order. Only the first eligible interception pays. Unload, restart or invalid boundary retires active tokens as spent with no world effect. A quiet outline and caption replace trails at reduced effects. The ledger must balance through simultaneous launch, denial, interception and break.

## III-E5 · Reconnaissance & Military Robotics

Use the [shared dock and return model](ROBOTICS.md#dock-and-travel). Upgrade a dry dock with a Watch Post and relay for a Patrol Dock. Trial local movement within its normal home radius and reserve. Carry the same loaded-path, seat and receipt restrictions into a supervised pilot window. The observer can move a camera within approved stops without commanding a sentry.

| Field kit | Chassis and duty | Limitation |
| --- | --- | --- |
| Kite recon drone | Scout cradle, Watch Post and coil. Hover over a clear marked lane and return with a contact card. | Low lift only, 4 FE/block plus one scan. No free flight or cargo camera outside authorized view. |
| Treadlight patrol robot | Ground chassis and proximity puck. Visit crossings and log one occupancy event per stop. | Ordinary wheel clearance. Shares path with yard traffic. |
| Ibex quadruped | Ground chassis, two actuators and Guard Plate. Step a one-block obstruction to inspect perimeter posts. | Double travel draw. Slower than a flat-lane patrol. |
| Mote mobile radar | Cargo chassis with Sweep radar. Park and publish permitted sectors. | No scans while moving. Spends radar cost in addition to travel. |
| Warden support robot | Cargo tray, sealed pod and service fitting. Bring one sealed stock case or replace a marked practice shield. | Service receipt only. Cannot choose a target, arm a device or open a restricted drawer. |

Issue **Observe**, **Patrol once**, **Hold**, **Return** or **Recover here**. A manual pilot lease displaces route commands, times out on disconnect and triggers safe return or landing. Recall dominates old input. Keep device ID, last safe cell, fitting and data retention at dock. No inventory on the client proxy. A civilian courier cannot gain a sensor grant by swapping cargo. Rotate propellers, stride and wheels from confirmed motion. Show low reserve via descending chevrons and a dock chime.

## III-E6 · Command, Control & Defense Networking

Install a Command Post (control, relay, glass and frame). The first poll costs 4 FE and lists same-owner adjacent devices. Commission a zone by touching permitted posts and its corners with a credential. The powered command line uses dedicated endpoints (two contacts + Insulated Cable → four links, grid). Named groups may overlap. Apply the most restrictive site and owner permissions. Trial 32 members per zone and four feeds per console. Add a repeater from relay, coil and frame for another loaded segment. A severed line disables remote control.

~~~text
NORTH YARD     practice    3 current / 1 stale       [Stand down]
[West gate] open  2s      [Kite] returning      [Recall]
[Watch 2]  lost link      [Sentry] inhibited    external hold
[Map] [Feeds] [Zones] [Crew] [Supplies] [Audit]
event 028    unknown crossing     6 t ago        [Acknowledge]
~~~

| Grant | Permitted intent | Never implied |
| --- | --- | --- |
| Observer | View permitted reports, cameras and alarm age | Recall, service or arming |
| Quartermaster | Deposit sealed cases, repair safe devices, publish aggregate shortages | Read contact history or engage |
| Pilot / crew | Lease a named drone or occupied fitting in its zone | Change policy or transfer hull |
| Duty officer | Group, silence alarm, stand down, recall, open practice | Remote re-arm or bypass a local inhibit |
| Site custodian | Issue and revoke scoped credentials, retire devices, inspect receipts | Bypass server rules or claim denial |

Each command names actor, session, zone revision, device generation, sequence and expiry (trial 40 ticks). Recheck rights and state per member. Return partial receipts and explicit denials, never queue stale commands for offline nodes. A stand-down latches locally until fresh physical confirmation. Local stop works without power. A B6 board may see authorized service counts and low-power alerts through a one-way publication. A factory owner, machine, remote template or delivery receipt gains **zero** sensor, pilot, defense or crew authority.

## III-E7 · Ground Combat Equipment & Armored Warfare

### Personal kits

Make a field harness at the range fixture from wool, Guard Plate, contact and control. Fit one helmet, chest, leggings and boots through the service jig. Each piece uses one harness, one Guard Plate and its set material at 2,880 FE. Mix sets by slot. Helmet controls readout, chest carries the set tool, leggings determine burden, boots handle footing. A complete matched set adds a cosmetic stripe only. No mandatory four-piece bonus or life support rating.

| New military armor | Material, cues and role | Cost and wear |
| --- | --- | --- |
| Wayfinder scout | Glass, slim visor, short coat, map pocket and cleated soles. Observer age display. | One guard pip at chest, normal pace. Light service. |
| Rampart infantry | Extra Guard Plate, squared shoulders, divided knee caps and broad toe. | Two pips, 5% slower sprint. Restore at the locker. |
| Bulwark heavy | Two sheets, deep collar, layered apron, ribbed greaves and rigid boots. | Three pips, 15% slower sprint. No seat entry in tight cockpits. |
| Linekeeper engineer | Synthetic Rubber, raised ear cups, service vest, insulated cuffs and tread. | One pip and a repair slot. No immunity to ordinary hazards. |
| Nightglass recon | Control Assembly, slit visor, smooth pack, articulated knees and quiet-step soles. | Two pips. Powered report overlay costs 2 FE/t from a fitted pack. Visibility rights unchanged. |

A guard pip absorbs one enrolled practice tag or reduces an allowed mob hit by two points under server policy, consuming the pip once. No PvP modifier or stacking beyond three. Replace spent lining with one Polymer per pip at the service jig. Broken armor remains removable. Field binoculars (glass, two rods, relay) zoom approved sight only. A repair roll (wool, plate, shaft) patches one light fault. A rally pennant (rod and dye) marks an extraction prop, costs no territory and expires with the scenario.

### Handheld catalog

Use the range fixture to bind a sealed pod, profile card and the listed fitting at 3,840 FE. Bind identity, loaded counters, remaining delay and wear to the actual stack. No loose real-world parts. Equip, inspect policy, select a compatible exercise, reload from inventory, confirm, cool. Unload remaining counters into free space before changing a profile. Prevent firing across swap, logout or re-equip cooldown. Trial reach in **Minecraft blocks**, repeat delay in **ticks** and capacity in **game counters**. Practice uses Chalk. Where explicitly allowed use Pulse Tiles against eligible mobs, two points per pip, capped at six. No head or body multipliers.

| Class and model | Fitting | Reach / delay / capacity | Choice |
| --- | --- | --- | --- |
| Compact Sidearm · Wink | Contact | 7/9/8 | One pip. Quick tool swap for a worker with a full kit. |
| Service sidearm · Ember | Ceramic Insulator | 9/18/5 | Two pips, louder readiness cue and slower reset. |
| Utility Carbine · Laurel | Relay | 12/12/12 | General longarm. One pip, stable moving indicator. |
| Scattergun · Briar | Guard Plate | 6/30/4 | Two counters. Flip two adjacent practice flags or hit one eligible mob for two pips. |
| Support longarm · Bellows | Capacitor | 10/8/16 | One pip, heat lock after four uses. Long cooling tone. |
| Marksman rifle · Rangeglass | Glass | 18/28/6 | Two pips. Steady view after a short pause, slow movement while focused. |
| Sniper rifle · Farbell | Watch Post | 24/48/3 | Three pips after stationary focus. Visible glint, limited field and long reset. |
| Sniper spotter · Snowline | Control Assembly | 28/40/4 | Practice only. Score one distant tagged prop and relay its color to an authorized observer. |

Use an original low-poly silhouette per role, visible ready flag and legible capacity notch. A focus ring replaces mandatory zoom. A denied use shows the exact failing rule without revealing hidden contacts. Trial a service check every 64 paid uses with a Ceramic Insulator to reset doubled cooldown. No destructive failure or stat changes from skins.

### Ground fleet

Fit [Vehicle Works](VEHICLES.md#iii-d2--vehicle-manufacturing) hulls at a stopped armored bay with a field cradle (two frames, control and two actuators, 4,800 FE). Pay one 9,600 FE integration pass plus indicated Guard Plates and module. Keep normal steering, chassis collision, ownership, fuel and cargo receipts. Track shoes add tracked steering. Modules compete for one visible ring. The base plate count sets a collision wear reduction of 5% each, capped at 30%. Practice armor pips equal half the plate count rounded down. No invulnerability or road damage.

| Hull | Base and add-ons | Seats / cargo | Useful distinction |
| --- | --- | ---: | --- |
| Bastion armored utility | M F, four plates, service locker | 2/10 | Slower than Juniper. Deliver crew kits behind a split windshield. |
| Reedcat recon | M E, two plates, Mote radar | 2/6 | Low mast, quiet approach, high sensor draw. |
| Longhouse APC | H F, six plates, second cabin | 6/6 | Rear ramp, six safe exits to validate. Carries crew instead of freight. |
| Pebble Scout Tank | T F, four plates, launch socket | 2/4 | Compact turret, fast pivot, limited stock. Replace ring with a shield or recovery tray. |
| Cairn heavy tank | T F, eight plates, Anvil fitting | 3/3 | Tall skirt and wide ring. Half normal tracked turn rate. Requires a heavy bay. |
| Cairn field carriage | H F, four plates, artillery table | 3/4 | Fold-out supports and parked-only range scoring. |
| Hearth recovery carrier | H F, four plates, skid | 2/12 | Amber boom and repair stock. Tow one damaged hull, no active range socket. |
| Lark air watch | H E, four plates, Catchlight | 2/4 | Folding mast. Protect a convoy prop, reserve FE for the drive home. |

Driver controls movement, operator controls an authorized fitting, commander can mark props and inhibit. One occupied seat per player. Solo use requires parking and changing seats. Reject simultaneous ownership, revoked roles and action packets from the previous seat. Disable live fittings during tow, service, loss of supervisor or low reserve. Track, plate and drive wear are distinct. Replace panels and shoes at the bay, unload blocked stock by hand and use the same hull recovery. Render crew through hatches, tracks from actual travel and ring orientation from accepted pose. Maintain clearance at full turn.

## III-E8 · Military Infrastructure & Field Operations

**Build the Night Shift yard.** Connect the civilian bench, a small materials line and a garage to a gated stockroom. Make a separate security spur. Fit a Range Locker, a Command Post, training flags, a Patrol Dock and a turnaround for Bastion. Keep a manual exit, breaker and supply hatch accessible from the civilian side. Add a depot (locker, control, grating and relay), armored maintenance bay (D4 repair bay with two extra stands and a field cradle) and forward post (Command Post, portable bank and beacon). Use the range fixture for defense manufacturing. Forward stock moves in counted cases by hand, courier or truck. A remote view moves nothing.

1. **Train in daylight.** With hostile effects off, issue a guest badge, run a delivery, spot a marked cart, silence one bell and recall Kite. Drive the APC to the gate and demonstrate a blocked dismount, then a safe exit. Score the flags with Chalk and place a Haven shield against a Signal round. Confirm no terrain changes.
2. **Supply a shift.** Put 24 Tiles at the depot and 12 at the supervised sentry. Set a local minimum of 12, refill to 24 from real bench lots. A sealed case contains exactly one lot. On authorized service a stopped cradle may accept a case from its locked hatch. Empty or rejected cases stay with their owner. A B5 rule can replenish the depot, never arm or unlock the cradle.
3. **Respond.** In a disposable, permitted scenario isolate a crossing, observe the warning and inhibit locally. Allow one valid supervised hostile pulse. Stop the command line, cut the feeder, block a co-product, revoke a pilot and reload. Restore power locally. Clear the affected tray, inspect receipts and only then re-arm in person.
4. **Prove sustained operation.** Run two supply cycles under active staffing from local steel and polymer inputs. Budget one 12-Tile bench order per 12 accepted pulses plus 1,440 FE for those pulses, sensor and board overhead separately. Exercise one repaired hull and a forward resupply return. Reconcile free, sealed, loaded and spent units. No free respawns, infinite ammo, mandatory alarms or offline combat. The same factory must still deliver the civilian [IV manifest](PETROLEUM.md#independent-age-iv-manifest) with every field service switched off.

## Later optional services

Carry the authority, effect receipts, maintenance and separate reserve into [aviation](AEROSPACE.md#optional-defense), [strategic response](ATOMIC.md#optional-defense), [high-energy defense](FUSION.md#optional-defense), [fleet operations](ORBITAL_AND_PLANETARY.md#optional-defense) and [stellar infrastructure](COSMIC_ENGINEERING.md#optional-defense). The station exhibition remains governed by the [Orbital Strike Gun](ORBITAL_AND_PLANETARY.md#orbital-strike-gun) service. Civilian return and habitat budgets always win.
