# Equipment

**Status** — The Workshop Hammer, Electrical field tools and Engineer’s set are implemented. Suit modules and later work tools remain proposed. Slot counts, consumption rates, and wear thresholds are provisional.

## Tools and platforms

A tool earns a place in Exora when it changes what the player can do at a worksite. The Workshop Hammer establishes manual manufacture and remains useful for repairs and remote staging. Suit diagnostics report machine conditions. The portable Survey Instrument reports deposits and local hazards. A powered service tool can inspect multiple accessible ports from one position and perform approved service recipes. Tool readouts report the block, side, and owner-visible condition so players can diagnose a problem on site.

The [Engineer’s equipment](../ages/02-electrical.md#engineers-equipment) provides rechargeable netherite-equivalent conventional tools and armor in Age II Phase E, with iron-equivalent depleted operation and separately serviced capacity. Aerospace introduces the reusable Exploration Suit. Steel Rods, Composite Panels, wool and standard cells form its chassis. Basic seals and life support are manufactured for a lunar sortie. The Atomic program defines Shield, Expedition and Phase frames with physical protection profiles. Atomic supplies the Cinder Shield fitting. Orbital fabricates the other two with earlier precision work and destination materials. Each uses the same fitting, air and charge services. [Suit progression](../ages/05-atomic.md#suit-engineering-and-cinder)

| Equipment or station | Inputs and role | Player interaction |
| --- | --- | --- |
| Workshop Hammer | Vanilla starter materials make a manual work tool for Age I Metal Blank production | Use the manual manufacturing recipe. Later field service recipes can use the same tool to stage replacement parts. |
| Survey Instrument | Sensor Module, housing and stored power support targeted sampling or navigation | Point at a surface or map marker. View the deposit grade, position, and local environmental warnings before committing a vehicle or rig. |
| Suit Fitting Station | Composite Panel, Basic Circuit and mechanical fittings make a powered service bench | Insert a suit and compatible modules. Compare fit, available charge, and protection before confirming a server-side change. Removed modules go back to a designated output slot. |
| Charge Bay | LV power supplies compatible Flight Batteries, suit cells, jetpacks, and vehicle docks. The Suit Fitting Station also accepts a compatible LV connection. | See per-port charge, allocation and draw. Set reserve for critical loads such as a settlement airlock. |
| Seal Kit | Advanced fabrication makes replaceable seals for suit and habitat service | Install at the Suit Fitting Station. The UI shows the hazards the fitted suit can handle and any outstanding inspection. |
| Life Support Module | Advanced fabrication combines environmental sensors, Field Ceramic insulation, seals, and capacity for consumable supply | Provide air in rated environments while the fitted suit remains sealed and charged. Swap an Air Cartridge at a safe service point. |
| Air Service Rack | Clean, breathable Overworld air or an upgraded off-world water intake, power, and refillable Air Cartridges | Fill and exchange cartridges. A powered local refill option uses Selenite Glass from the first lunar industry. |
| Life Support Test Chamber | A powered controlled test simulates a known hazardous environmental profile | Optionally test the equipped configuration; the chamber grants no access. Interrupted tests retain diagnostics and can be rerun after service. |

## Loadouts and resources

The suit has a reusable frame with environment, mobility, utility, power, and back-slot roles. Modules in the same role can compete for a slot. Compatibility is data-defined by platform, interface, and hazard rating. The environmental role has a dedicated seal and life support interface so a utility tool can be removed without disassembling protection. The fitting preview shows the resulting ratings and expected service needs before applying changes.

| Loadout | Typical work | Tradeoff and dependency |
| --- | --- | --- |
| Industrial | Inspect machinery, perform service, place or recover heavy components | Service and handling modules share carried charge. Routine operation is possible with Workshop tools. |
| Survey | Locate deposits, tag routes, and read environmental conditions | Sensor sweeps spend charge. Waypoints remain useful when a scanner has no charge. |
| Flight utility | Short controlled movement bursts from a Survey Jetpack fitted at the back-slot interface | Travel uses charge or an approved pack resource and leaves room for a mobility reserve rather than large utility storage. The Survey Plane remains the campaign flight path. |
| Extraterrestrial | Suit seals, rated environmental protection, charged Life Support Module, and supply reserve | Exposure consumes resources based on site conditions. The Air Service Rack and dedicated test chamber support safe refilling and preparation. |
| Frontier service | Gravity assistance, survey overlays, or higher reserves in late-game builds | Controlled fields and installed equipment improve the rate and reach of work. A basic physically rated off-world loadout can operate inside rated environments. |

Charge, life-support supply, and seal condition are distinct readouts. Environmental equipment should display its expected duration for the selected environment and the reserve that persists after the planned excursion. Consumption responds to exposure and enabled functions. Flight or utility mode can throttle when reserve is reached. Life support keeps its priority under the proposed default power policy.

## Service and failure

For Engineer’s tools and armor, charge and wear travel with each piece. Use a Dock or the Battery Bank trays for charge. At the Electronics Workbench select Equipment Service, then load the worn piece, a Contact Strip and an Iron Pressed Plate. The 640 FE order restores the original capacity and returns the named and enchanted item with its stored FE. A full-condition item stays in the player’s inventory. The bench locks the selected order while it has reserved inputs.

A player leaves a safe room through an airlock after checking the local rating, protection, supply, and return reserve. Stations reuse compatible inventory and energy ports so a factory can stock seals and cartridges. Equipped alterations require the player to be in a safe fitting context. The server checks compatibility, bench access and available output before replacing anything. Ordinary servicing restores usable equipment while preserving installed components and supported reserves. Intentionally venting a proposed pressurized room follows the protective rules in Worlds.

Chamber tests are optional diagnostics and grant no player permission. Each actual suit needs a valid fit and resource reserve in a hazardous environment. Damage, lost charge, low supply and unsuitable protection report separate causes. Low-resource and boundary alerts precede exposure penalties wherever possible. After loading or dimension transfer, inspect protection and local conditions before applying an effect. Required protective gear must be equipped in dangerous areas, including unprotected space. A safe airlock interior or protected vehicle cabin lets the player recover supplies and check faults. [Worlds](worlds.md) · [Aerospace](aerospace.md)

## Authority and verification

Worlds reports the local environment. Equipment evaluates actual fitted modules, active configuration, charge, and supply on the server. Guidance, HUD animations, and range overlays are client presentation. Equipment records persist across relog and dimension transfers. Station changes and refills commit once, including when a player disconnects at confirmation. Passive readouts use bounded polling or dirty-state updates.

Tests should exercise safe and hazardous zones, loss of power during fitting, an interrupted diagnostic, two players sharing a bench, a suit removed at a boundary, and emergency return with low supplies. Check that swapping modules cannot copy a charge or report an invalid configuration as safe. Track exact slot and resource tuning in playtests. [Aerospace Age](../ages/04-aerospace.md) · [Fusion Age](../ages/06-fusion.md) · [Dependency evaluation](../DEPENDENCIES.md)

## Material-specific sets

Engineer’s tools and armor contain individually charged cells and use low-voltage charging. They have conventional single-target actions. Foundry steel offers passive durability and utility in remote places. Nacre equipment provides cold-rated work and field shielding through compatible liners, with a higher mass and charge budget. Matching sets share components but individual pieces stay useful. Show passive rating, active modes and energy draw on each part. [Electrical set](../catalog/02-electrical.md#handheld-and-service-parts) · [Mechanized sets](../catalog/03-mechanized.md#applied-vehicles-and-worksites) · [Orbital gear](../catalog/07-orbital-and-planetary.md#deep-routes-and-local-mobility)

## Equipment profiles and retrofit

The [set catalog](../catalog/tool-and-armor-sets.md) specifies the full slot coverage, manufacturing order and trade-offs. The station previews passive protection, motion effect, active draw and socket eligibility for the assembled piece. A repair returns the same named item, installed modules and reserve within the new capacity. A swap returns removed modules. A changed loadout rechecks its pressure and hazard requirements before booking travel.

## Orbital Strike Gun

The device holds a station pairing, an operator permission and a visible availability readout. The station owns pass status and the separate effect charge. One approved arena request reserves an allocation and resolves to a bounded visual and scoring event. The server rechecks the station, beacon and scenario before confirming. Cancel an expired or revoked reservation and restore unspent charge once. Respect the server availability and effects presets. [Orbital project](../ages/07-orbital-and-planetary.md#orbital-strike-gun)
