# Worlds

**Status** — Proposed. Start with one survival-ready extraterrestrial destination and add new destinations after its expedition, shelter, resupply, and return loops work.

## Environmental profile

An environmental profile describes ambient breathability, pressure class, local hazard tags, temperature band, gravity behavior, available resources, protected spawn or arrival sites, and eligible routes. Data packs can declare profiles and deposit rules. The server treats an unspecified environment according to its configured compatibility default. Operators can see missing location references and choose a compatible override. Built-in destinations define valid arrivals and recovery locations with their assets.

| Query | Who uses it | Gameplay effect |
| --- | --- | --- |
| Atmosphere and pressure | Equipment, habitat controls, craft | An equipped and rated powersuit with its required supply is needed in exposed hazardous locations. A protected cabin or pressurized room can be entered to recover. |
| Temperature and exposure | Equipment, machinery, generation | Specific profiles limit habitat equipment, suit service interval, or generator output. Heat-Shield Tile and Field Ceramic carry forward from advanced fabrication to suitable locations and devices. |
| Gravity and movement | Vehicles, Equipment, Frontier devices | A local movement profile affects jumps, drops, and traction. The HUD and machine readouts display controlled field boundaries. |
| Deposit and recovery site | Players, survey tools, missions | Survey a site before deployment. Establish a marked landing or servicing area and connect local extraction and storage. |

Worlds reports state and surface profiles to other modules. Each consumer decides how it handles them within its own contract. Habitat certification is a local readiness record, separate from enduring progression evidence. Losing habitat operation updates current safety even when the colony earned its milestone.

## The first off-world destination

The Moon is accessible by the Survey Rocket and Pressurized Lander built from Overworld parts. The first expedition carries portable power, Air Cartridges, Pressure Hull, an Airlock, an Atmosphere Controller and return supplies. Players can return to the Overworld before building a habitat. In a sustained settlement, a Solar Mast and earlier electrical storage supply life support and basic fabrication. The local ore or deposit is visible from surface surveying and can be sampled with an earlier tool. The starter landing site has an accessible deposit so the first survival expedition can finish without searching multiple regions. [Orbital and Planetary Age](../ages/07-orbital-and-planetary.md)

| Resource or block | Acquisition or prerequisite | Gameplay uses |
| --- | --- | --- |
| Selenite Regolith | Accessible Moon deposits, mineable with preflight tools | Feed a powered Field Furnace to make Selenite Glass. Powered extraction later uses compatible routes and tools. |
| Field Furnace | Portable electrical supply and Field Ceramic for its lining | Process the first Selenite Glass off-world. Early machinery can supply compatible services and replacement parts. |
| Selenite Glass | Processed from local regolith | Make a Pressure Window for the local Air Service Rack refill upgrade and a Lens Stack for instruments and beacons. A supplied Overworld workshop can use it in later Field Lattice production. |
| Pressure Hull | Earlier structural materials, available at launch | Build a bounded enclosed volume around an Atmosphere Controller. Connect to an Airlock and service routes. |
| Airlock | Pressure Hull-compatible casing and controls | Place a controlled entry. Cycle one side at a time while checking its interior and suit status. |
| Atmosphere Controller | Prior components, power, an enclosed volume and initial Air Cartridge | Commission a bounded habitation volume. Report pressure, leaks, power and supply to local controls. |
| Solar Mast | Electrical parts and compatible mounting, first Moon surface site | Supply exposed sites where the profile supports generation. Batteries buffer site interruptions and reserve power for critical habitat loads. |

## Habitation and pressure recovery

Place the enclosure and mark the proposed room in the Atmosphere Controller. The controller validates enclosure and bounded size and indicates boundary faults. When powered and supplied, the enclosed protected room charges its atmosphere and activates the connected Airlock. Its status appears on local controls, the player HUD, and available monitoring interfaces. The player can grow the settlement with separate modules and shared stores. Monitoring reports air, power, and access independently.

Changes to casing, doors, power or supply invalidate part of the verified state. The controller updates local exposure and presents visible warnings. Sealing faults or restoring service recovers the room without moving all supplies. A closing airlock can finish in a safe state, or a configured manual procedure can let a protected player retrieve supplies. Small backup stores of Air Cartridges and power help life support recover. The lander is a fallback shelter on the first expedition.

Use capped, queued boundary validation. Cache enclosure and habitat membership and invalidate them on relevant block or chunk changes. A habitat spanning unloaded boundaries cannot claim new valid space or silently recharge that space. Give staff a readable degraded status and the reason an area could not be checked. On chunk reload, sample the profile and actual local state before opening a protected transition. Persist stable volumes, settlement links, profile version, and controller state. Unknown or migrated dimension IDs must leave routes recoverable from a known control location. [Equipment](equipment.md) · [Core](core.md)

## Planetary engineering

A protected settlement is the smallest example of planetary engineering. Planetary Engineering adds artificial habitat modules, temperature-rated industrial plots, containment and recovery around small enclosed biomes, a limited local environmental conditioner, and support for routing energy or air to distant work zones. Environmental changes apply to measured volumes or registered districts with visible resource needs. Several independent districts can be restored or expanded in parallel. Terraforming is a standard Planetary Engineering project requiring established power, ongoing maintenance and manufactured environmental infrastructure, with boundaries and measurable effects. It can support future settlement play after the campaign.

Test the first landing and safe habitat from prior-age items, losing and restoring service, relog at airlock transition, chunk unload and shape changes, protected players outside a deactivated enclosure, and receiving supplies when the local manufacturing chain is full. Check that waiting, protected return, and bounded recovery work under failure. [Aerospace](aerospace.md) · [Frontiers](frontiers.md)
