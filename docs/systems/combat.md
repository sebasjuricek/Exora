# Combat and range operations

**Status: Proposed and elective.** [Age III Phase E](../ages/03-mechanized.md) adds a small game-balanced field branch once the player can produce mechanism parts, controls, and serviced vehicles. Its first loop is a marked practice range that can use built props, optional hostile-mob encounters, or a server-authorized team scenario. Industry, vehicles, robotics, and spaceflight remain independently playable.

## Field work order

Build a Range Console from standard factory controls and fit it to a marked range site. Fit a Range Bench fixture to the Assembly Bench to reuse its work-order and service flow. The fixture combines authored game part categories, such as a Steel Frame blank, an interface plate, and a Circuit, into a depicted tool or payload housing. It presses inert effect cards with a dyed Ceramic Tile and redstone, and assembles a stock of game rounds, practice charges, or tagged scenario payloads. The recipes should remain visibly fantastical and use a small shared stock list; they represent in-game effect selection.

Load available stock into a Range Locker or an authorized hull slot; check the scenario, capacity, and compatible effect on its panel. The console previews eligible targets and boundary, reservable stock, and the remaining action allowance. Run one manual action and display its score, support effect, or in-game damage result. Resupply or recover at the bay. Larger options consume more facility time and more payload allowance, occupying space that could otherwise carry crew or supplies.

## First equipment set

| Build | Minecraft role and tradeoff |
| --- | --- |
| Sidearm · M1911 reference | Compact backup slot with easy handling. Gives up sustained effect compared with the carbine. |
| Utility Carbine · M1 Carbine reference | General-purpose range and optional hostile-mob role. Uses shared stock steadily and gives up close-area coverage. |
| Scattergun · Remington 870 reference | Broad close-range effect on eligible game targets, with a slow action cadence. Inefficient at distant props. |
| Marksman Rifle · M1903 reference | Deliberate single-target effect on distant props. Slow repeat time and poor handling while moving. |
| Scout Tank | Manned tracked hull with independently controlled turret and equipped scenario payload slot. Crew can drive, turn the turret, change compatible payload at a bay, trigger a permitted effect, read its reserve, and recover the hull. Added protection and bolted fixtures cost cargo and mobility. |
| Marker Bomb | Consumed game payload for a declared range zone. A player places a Practice Charge or selects the tank's compatible zone fixture; the console previews the bounded effect before confirmation. Use for clearing tagged practice props or a short marker pulse. |
| Signal Missile | Consumed game payload for an eligible marked target. The compatible Scout Tank fixture dispatches a short-lived visual game marker and resolves the selected scenario effect only if the server still approves the target and boundary. Stronger effects cost more stock and a longer repeat interval. |

The firearm names above identify high-level real-world reference patterns. Use original Exora product names, art and effects in distribution; exact commercial branding can be considered separately under the [identity rules](../DEPENDENCIES.md#proposed-valkron-integration-and-vehicle-identity). Differences should read through action pacing, capacity, mobility, game effect and compatible scenario role. A shared interface shows replenishment, practice versus enabled scenario effect, and cooldown. There is no need to reproduce internal firearm construction or real-world performance to deliver distinct play.

Shield and recovery tank builds share the tracked chassis and service line. They carry a team support fixture or an authorized tow attachment. Treat a range configuration as a data-defined role on a durable vehicle rather than an unrelated hull with duplicated drive or cargo code. See [vehicle configurations](../catalog/vehicle-families.md#fictional-range-vehicles-and-payloads).

## Rules and technical boundaries

- Server modes: **Disabled** exposes no active effects. **Practice** is the default and uses score props, visual markers, or temporary shields inside the declared zone. An optional **Scenario** mode can authorize damage to whitelisted hostile mobs or consenting teams. Default settings preserve terrain and builds. A protected zone, unauthorized target, lost operator seat, unload, or expired action terminates the effect.
- A player chooses the role and confirms an action. Robots and automation may service lockers or bay stock through permitted interfaces. They do not select targets or dispatch effects.
- The server evaluates owner, operator and seat, stock, loaded boundary, target category and scenario rules at admission and again at completion. A unique action ID settles stock and the effect once. Cancellation releases uncommitted stock or keeps committed expenditure according to the action checkpoint. The client shows previews, camera view where applicable, and animation from server state.
- Data profiles declare compatible mount, effect class, target category, scenario cost, expiry, and maximum active instances. Add loaded-area limits and fair rate budgets per site and owner. Persist device reserve, fitting and stock. Ephemeral range markers expire on reload or lost authorization; they never force chunks to load.
- Training rewards can guide discovery, but never gate crafting or operating permissions. No campaign milestone, ore source, transport route or required spaceflight component depends on enabling damage.

## Advanced branches

Age IV adds a compatible game effect fixture at the Flight Hangar for elective rotorcraft and aircraft. The additional mass and reserve budget compete with ordinary flight cargo. Its first scenario tests a marked course and safe return before adding more payload profiles. Survey Rockets use separate launch infrastructure and do not inherit a combat mode.

Age V can prototype fictional containment and shield interactions in controlled scenarios. A proposed Age VII nuclear-themed missile can use that established game interface, a rated fictional effect buffer and an isolated scenario console, independently of civilian launch supply. Later scenarios may add observation, response and large-project effects with matching facility and reserve requirements. Each is a bounded authored effect under the same disabled-by-default damage rules and loaded-site policy. Age VII's optional Orbital Strike Gun and Age VIII's late defense content inherit the same admission, expiry and protected-zone rules. No real-world weapon mechanisms, materials, control systems, yields or build details belong in these designs.

## Validation targets

Verify a disabled world can finish all civilian steps. Test one practice run with each role, an active tank payload fixture, and a single stock settlement. Test simultaneous action and removal, repeated requests after disconnect, damage off, invalid owner or seat, protected targets, marked boundary exit, an unloaded endpoint, and unsupported payload fits. Service the original hull after a scenario and confirm cargo and fittings are conserved. [Vehicles](vehicles.md) · [Equipment](equipment.md) · [Technical references](../TECHNICAL_REFERENCES.md)
