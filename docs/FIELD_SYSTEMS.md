# Field Systems

[Eight stages](PROGRESSION.md#iii-e--field-systems) · [Outpost](../src/main/java/exora/security/Outpost.java) · [Defense policy](../src/main/java/exora/security/DefensePolicy.java) · [Access and shutdown tests](../src/gameTest/java/exora/security/OutpostTest.java) · [Assembly bills](../src/main/resources/data/exora/recipe/mechanized_assembly)

This elective specialization protects a working industrial yard. The civilian path needs no kill, defense equipment, event or combat setting. All effects below are Minecraft game effects. The server game rule `exoraDefense` defaults to false. In Peaceful difficulty or with the rule off, a Pulse Sentry rejects loading and arming. It clears targeting and disarms on its next service tick. It spends no ammunition or FE. Other infrastructure remains useful.

## Operate a secured yard

![Sentry, command, watch, rack and workstation in the test yard](images/age-iii-floor.png)

### III-E1 — Fortification and Access Security

Fit a Steel Frame, Linear Actuator and Control Relay at the bench. Line an opening with a Security Gate. Its owner or an operator can crouch-use empty-handed to toggle online team access. An authorized use lowers the barrier for about three seconds. Keep a manual exit. This is a physical barrier, so others can follow an authorized player.

**Check** a stranger, an ally with access revoked, an operator and a restart while open. Check local claim protection separately. Gates confer no block-break protection on surrounding property.

### III-E2 — Surveillance, Detection, and Early Warning

Place a Watch Post with a clear view above its lens. Supply 2 FE per half-second sample. Use it for the last observed coordinates. Crouch-use to include ordinary skeletons alongside ordinary zombies. The lamp and redstone output signal a current contact. A bell marks acquisition. Keep alarm wiring separate from sentry power.

**Check** a visible mob inside ten blocks, an opaque obstruction, a named mob and loss of power. An old location can remain in the report after the alarm clears. Cameras and remote video are planned.

### III-E3 — Automated Defensive Platforms

Fit a Watch Post, actuators, Guard Plates and control electronics. Place the Pulse Sentry under an authorized owner's supervision. On an enabled server, load Pulse Tiles, optionally use redstone dust to include skeletons, then crouch-use empty-handed to arm. Use again to stand down. External redstone inhibits fire. A neighboring alarm can therefore create a safe lane.

**Check** a powered unit beside an active alarm. No debit is allowed. Clear the redstone, maintain two consecutive sightings of the same eligible mob within seven blocks, and verify one hit. Check an offline owner, revoked authority, disabled rule and protected target.

### III-E4 — Conventional Ordnance and Missile Systems

The bench turns ceramics, wire and polymer into 12 fictional Pulse Tiles. A sentry holds 64. An accepted pulse costs one tile and 120 FE, draws a brief luminous trace and applies five points of magic damage before target modifiers. Three service intervals of cooling follow. No terrain effect, area damage or player targeting exists.

**Check** loss of sight before discharge, rejected damage, dry storage and reload after a hit. Break the unit and count remaining tiles. **Planned** Signal Missile fixtures use authored marker effects and visible, interceptable game entities. Require an inert practice profile and a protected boundary before enabling any effect.

### III-E5 — Reconnaissance and Military Robotics

Assemble the [Patrol Dock](ROBOTICS.md#installed-scout) from a Watch Post and dry shop components. Supply the dock, launch a scout over a clear lane and recall it for a contact report. A robot can observe while the sentry is disabled.

**Check** recall, blocked return, pilot disconnect and reload. Confirm a single return credit. Future patrol modules must retain separate permissions for movement and any defensive action.

### III-E6 — Command, Control, and Defense Networking

Install a Command Post next to same-owner units. Supply 4 FE per poll. Use it to print authorized status in chat. Crouch-use with an empty hand to disarm adjacent units and recall scouts. Re-arm locally. A missing or unpowered console leaves local controls available.

**Check** a mixed-owner perimeter, including access from a shared Factory Desk. No industrial action can arm a platform or control a patrol. A tactical map, policy zones and long-range commands remain planned.

### III-E7 — Ground Combat Equipment and Armored Warfare

Use [Vehicle Works](VEHICLES.md#drive-the-installed-fleet) with a Road Chassis and four Guard Plates. The Bastion trades speed for reduced collision and damage wear. Carry tiles, fuel and spare steel to the yard. Its owner can unload and pack it like a civilian truck.

**Check** equal impacts against Juniper, restart with cargo and an empty-hold recovery. Crew roles, active mounts, protective suits and tracked vehicles remain proposals.

### III-E8 — Military Infrastructure and Field Operations

Combine the gate, a separately wired alarm, an inhibited sentry, a dock, command and a turnaround for the Bastion. Maintain a local crate of tiles and repair steel. A desk may replenish stock at a bench. The authorized operator still loads the sentry. Keep a posted manual shutdown route.

**Check** the whole yard without players as targets. In a disposable world, try observation with defense off. Then opt into the controlled hostile test, inhibit, resume, stand down, remove power and recover. Confirm civilian manufacturing continues throughout. A formal training range and automatic ammunition depot remain planned.

## Server boundary

Commands require local use and owner or operator authority. The patrol pilot must be the owner. Monitoring requires an available owner in the same dimension. Detection considers at most 24 nearby monsters per query, with a clear path and a loaded neighborhood. Exact ordinary zombie and skeleton types only. Allies, named mobs, riders, mounts, players, pets and vehicles are excluded. The defense policy checks interaction permissions, posts an attack event and honors failed damage. No service force-loads remote terrain. Claim plugins differ. Keep defense off until the installed protection rules pass the denial tests. Station blocks restrict player breaking to the owner or an operator. They do not replace claim enforcement.

## Proposed range extensions

The following concepts extend the eight stages and later ages. Their consoles, projectiles, loadouts and scenarios are design targets.

## Build and run a scenario

A **Range Bench fixture** fits the existing Assembly Bench. Recipes use fabricated housings, controls and authored game stock such as dye-marked effect cards, modular steel shells and fictional payload tokens. Keep the stock families small and the choices legible. There are no real weapon construction recipes or real explosives materials. At a **Range Console**, the player selects a mode, previews permissions, target class, stock, expiry and scenario boundaries. Load the stock in a compatible equipment slot or Range Locker. A valid player action spends reserved stock once, applies its Minecraft effect and reports the outcome. Use the Vehicle Works or Hangar to remove and return fitted items without duplicating cargo or charge.

| Build | Minecraft role and tradeoff |
| --- | --- |
| **Compact Sidearm** | Short-range backup using the common practice stock. Quick handling, low sustained output. |
| **Utility Carbine** | Easy general-purpose option for props or authorized enemies. Moderate pace and range, modest game effect per use. |
| **Scattergun** | Slow close-area tag or damage effect on eligible entities. Gives up reach and repeat speed. |
| **Marksman** | Deliberate single-target role on distant tagged props. Lower handling while moving and long repeat time. |
| **Scout Tank** | Shares the tracked service and motion rules. Basic crew seat drives while a separate valid operator can traverse and use a fictional game turret at an authorized site. Optional shield or recovery fit occupies the same space. |
| **Marker Bomb** | Invented game stock that marks or temporarily clears eligible props inside the declared zone. The placement mode or compatible tank or aircraft fixture previews one bounded effect. |
| **Signal Missile** | A short-lived projectile display and one effect on an eligible marked target. Stock, fit, site and policy are checked by the server. Uses the same rules from ground or air. |

Use recognizable civilian sporting and game military archetypes for silhouettes, with original geometry, names, models and textures. Gameplay values are project-owned and chosen for the arena. Distinguish equipment by range, score, pace, mobility, stock and role, rather than reproducing ballistics, engineering or actual weapon performance.

## Rules that protect multiplayer worlds

- **Disabled** makes all effect profiles unavailable. **Practice** is the default and permits harmless markers, score and modeled shields on approved actors. **Scenario** may enable effects against allowlisted hostile mobs or consenting teams. Terrain and build impact are disabled by default, with any server exception restricted to explicitly marked areas and allowed blocks. No effect crosses protected builds or a private claim. Player consent is an additional check, never a bypass.
- Require a live authorized player, the currently equipped item or validated operator seat, permission, compatible fitting, available stock, eligible target, range and loaded boundaries. The server rechecks the relevant state when the effect resolves. A unique action ID settles stock once. Reject replay, stale selections, missing actors, protected areas and unauthorized passenger requests. The client handles aim presentation, VFX, animation and warnings from accepted state.
- Cap visible effect count, active duration, per-site rate, and affected entity and block counts. Scope initial profiles to loaded areas. No projectile, beam indicator or practice effect requests a chunk ticket. Expired or invalid actions end promptly, with reserved stock reconciled by the appropriate commit point. Persist fittings and remaining stock. Transient markers may expire on reload.
- Robots and digital networks can fill permitted service inventories and show their stock. The shared robot and industrial systems do not select targets or run combat actions. Keep electronics, transport and assessment networks useful regardless of the server's combat preferences.

## Validation

Verify disabling combat leaves factory, car, drone and rocket loops intact. Test a harmless round with each role and a manually operated, recoverable Scout Tank profile. Test incompatible fittings, overlapping transfers, full removal output, disconnect, competing crew commands, changed permissions, invalid targets, entering a protected area, limits, unload, stock conservation and restart. Exercise the same bounded effect through an aircraft after the first road and aircraft loops are stable.

## Fictional range vehicles and payloads

The optional field system uses original game parts, eligible sites and bounded effects. Support one verified tracked build and one compatible aircraft before expanding the range set. The same yards, clearance and recovery rules apply to all equipped hulls.

| Model or item | In-game build | Operation and use |
| --- | --- | --- |
| **Scout Tank** | III tracked chassis, composite-free steel panels, standard controls and game mount. | Drive, steer, brake and traverse a turret from the assigned crew seat. Select a compatible bounded range effect. Fit a shield or recovery tray as optional roles on the same hull. |
| **Marker Bomb** and **Signal Missile** | III authored game payload cards and compatible mount slots. | Apply a brief Minecraft zone or tagged-target effect under active range rules. An inert practice profile is the default. |
| **Peregrine Fighter** | IV heat-rated lightweight jet with elective range socket. | Agile course runs, an optional marked-target effect and little freight room. |
| **Harrier Vale Rotorcraft** | IV cooled rotor drive, reinforced shell and optional support pod. | Hover along a marked practice course and apply an authorized marker or shield effect. Reduced range when fitted. |
| **Nightjar Bomber** | IV larger reinforced airframe, Flight Fuel drive and elective range bay. | Carry virtual marker payloads through a practice event. Its larger nominal handling envelope comes from the cargo class. Default effects preserve terrain. |

A range fitting needs an eligible site, operator, loaded boundary, stock and server policy when it is used. Flight, driving, service, and campaign access are independent of the range settings. Later fictional shields and visual beam events should change the scenario's available effects without introducing new copies of the flight or vehicle framework.

## Later optional services

A supplied Station Hub can offer a timed exhibition service through a service satellite. The Flight Console displays an eligible window, authorized operators and the reserve of the optional scenario fixture. Keep that reserve separate from habitat and civilian mission budgets. A pending request expires with site policy, unload, or scenario close and has a single settlement receipt. See the [Orbital exhibition proposal](ORBITAL_AND_PLANETARY.md#orbital-strike-gun).
