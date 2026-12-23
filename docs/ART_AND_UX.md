# Art, sound and interaction standard

**Design target.** Build a shop a player could sketch from memory. Give each machine a visible path from source to work to result. A press has daylight between columns, a replaceable die and room for the ram. A turbine has a bearing at each end and a guard you can see through. The handle should look reachable, and the service cover should have room to open. Keep the large cubic masses, deliberate pixels and readable shadows of Minecraft.

## A family resemblance across eight ages

Use one recurring detail, a small recessed maker's plate with a cut corner, facing the service aisle. The cut corner orients icons, panel headers, plan thumbnails and machine fronts. Keep it out of port markings. Prototype these finishes side by side in one workshop before freezing a palette.

| Family | Form, finish and movement | Interface and audible character |
| --- | --- | --- |
| I · Workshop | Open hardwood bench, blackened iron shoes, bright worn die and long crank. A clamped blank stays visible. | Punched paper job card with four physical stroke marks. Ratchet, short impact and a separate release. |
| II · Electrical | Folded sage enamel case, cream ceramic feet, copper winding behind a vent and a real disconnect lever. | Moving-coil dial with numeric reading, relay flag and engraved terminal map. Low hum follows draw. One click on trip. |
| III-A · Foundry | Deep graphite bed, replaceable refractory bricks, machined rails and guarded ochre drives. | Work order clipped above two trays. Show spent heat separately. Feed, cut, withdraw and silence on hold. |
| III-B · Factory | Pale steel uprights, blue-green shelf tags, frosted glass reader, notched copper folio and visible parcel latch. Robot tools change silhouette. | Pinboard with destination tabs and a ticket stub that follows a delivery. Distinct latch and dock chime. No constant terminal chatter. |
| III-C · Works | Ribbed tanks, bolted flanges, chalk-white grade bands and a narrow orange service walk. Trace the shaft between independent feeders. | Piping diagram and per-outlet flags. Low engine loop, short valve transient and pressure relief tied to real changes. |
| III-D/E · Mobility and field | Stamped body panels over a visible chassis, functional suspension and modular hardpoints. Keep field markings removable. | Glanceable speed, reserve and service symbols. Rolling, motor and surface sounds take priority over status tones. |
| IV · Aerospace | Lightweight spars, white ceramic skins and cobalt seals. | Flight strip, attitude and return reserve. Airlock latch and restrained cabin cues. |
| V · Atomic | Shielded masonry, inset observation glass, numbered sample carriers. | Instrument trace with explicit units and exposure band. A soft sample detent. |
| VI · Fusion | Repeated cooled ribs, dark channels, small violet alignment marks. | Stable phase dial and heat balance. Narrow harmonic change with load. |
| VII · Orbital and Planetary | Dock collars, gold insulation patches and contrasting handholds. | Berth map and destination manifest. Contact and pressure confirmation. |
| VIII · Cosmic | Broad dark ceramic planes, split rings and aligned luminous apertures. | Two-site schematic with a visible local fallback. Spatial pulse only on a committed connection. |

**Material trials.** Use anchor swatches for graphite `#30383C`, planed iron `#879594`, porcelain `#E7DFC7`, copper `#B56B43`, enamel `#426462` and guarded motion `#E7A13E`. Sample nearby vanilla wood, stone and copper under identical light. Separate adjacent surfaces by value first. Give a finish three to five tones, a short bevel highlight, occlusion under fasteners and wear only where a hand, boot, heat source or moving part reaches it. Do not bake a fixed sunlight direction, photoreal noise or a permanent running glow into albedo.

## Read the yard from a distance

- **48 blocks** · Establish the process by silhouette. Stack, upright press, horizontal lathe, tall column and low wide generating hall must not read as identical boxes. Bake idle geometry. Omit distant moving internals, particles and inventory miniatures.
- **16 blocks** · Show service face, working axis and fault location. Use a ribbed boot and bolt for FE, square recessed mouth for items, round flange and droplet for liquid, twin keyed tabs for signal. Texture only actual connections. At a junction make straight, bend, branch and insulated crossing visibly different.
- **Four blocks** · Etch inward or outward arrows, port ID and a grade stripe plus symbol. A capped end looks closed. Mirror the same ID in panel, ghost, manual and recipe view. Show a physical flag for hold, an empty outline for shortage and a filled stop bar for blockage. If D is backed up, mark D on the machine.
- **In the hand** · Read an icon at 16 px. Individual components should have different outer profiles. A plate is a broad clipped square, a blank is a rounded billet and a contact has separated fingers. Distinguish material by edge treatment as well as hue. Check held, dropped, mounted and worn views, both hands, armor layers and the hotbar charge bar.

## Interaction grammar

Open the machine to **Work**. Keep name and state at the top, inputs on the left, process and accepted rate centrally, outputs on the right and inventory below. **Ports** always opens by click or keyboard at the same location. Add **Plan** for structures and **Orders** for automation. Preserve focus and a selected recipe across tabs unless the server invalidates it. For long lists provide search, category, pinned favorites, craftable filter and missing-part counts. Keep detailed diagnostics one action away so the main view remains legible.

| Situation | Primary view | Action on the same screen |
| --- | --- | --- |
| Workshop press paused | Blank held · stroke 3 of 4 | Highlight the copper socket and operator's recovery control. |
| Powered bench slow | 16 of 48 FE/t · 1,920 FE left | Show measured input, limiting cable or competing demand when known. Mark an unknown cause honestly. |
| Tower outlet blocked | D · Still Bottoms full · rear | Select D to light its face and trace the nearest stopped route. Keep pending products visible. |
| Ticket awaiting supplies | 2 shafts needed · 1 promised | Reveal the source and last transfer. Offer a smaller batch or return to pickup. |

Keep FE, FE/t, mB, mB/t, duration and item counts distinct. State which values are measured, reserved or estimates. Show the first actionable fault and the next remedy before technical detail. Reserve destructive controls for an explicit action with a preview of returned stock and sunk costs. Use translated text, normal-size numerals, a shape plus word for every condition, keyboard focus order, narration and an accessible alternative to hover or sound. Wrap or switch to a detail page under pressure. Test long translations and GUI scales with JEI docked. Keep player slots clear. Compare [old tank](images/electrical-phase-f-tank-panel.png), [foundry](images/mechanized-panel.png) and [tower](images/tower-plan.png) captures, particularly the layer legend competing with inventory space.

## Production and acceptance

1. **Inventory every family.** For every block, variant, component, tool, armor, cable, pipe, fluid, vehicle, fitting, world prop and test fixture record ID or glob, owner, source master, generated outputs, license and state. Include runtime poses, animations, panels, JEI, Patchouli diagrams, illustrations, icons, particles, light, sounds, subtitles and public captures. Track each as unreviewed, prototyped, accepted or retired with evidence. Historical captures stay historical. No implemented age gets an automatic exemption.
2. **Block out.** Start with a front, side and silhouette sheet. Use 16 model units per block, +Y up and front toward −Z in the export convention. Mark origin, grid, collision, selection, neighboring clearance, material IDs, pivot axes and reachable ports. Anchor multiblocks to plan cells. Use Blender for motion studies, swept clearance and reusable mechanical assemblies. Apply transforms and verify axis conversion with a marked corner. Use Blockbench for snapped cuboids, UV islands, item transforms and rig hierarchy. Choose one editable master per asset. Generated editor files are inspection outputs unless explicitly promoted.
3. **Paint and export.** Start at 16 texels per block face and 16 px icons. Use 32 for functional detail that survives a side-by-side test. Keep apparent pixel density consistent across mated parts. Align UVs to pixel edges, avoid coplanar surfaces and check seams, transparency and mip bleed. Use deterministic named groups and pivots. Generate blockstates, block/item models, atlases and clips under the correct namespace with stable paths. Keep editor projects, large studies and temporary captures outside runtime resources. Reproduce with a documented tool version and [clean export check](../CONTRIBUTING.md).
4. **Animate and mix.** Derive movement from accepted strokes, paid work, flow or actual output. Stop cleanly on stall. Interpolate on the client, bound corrections on rejoin and support a static pose at zero effects. Use the native path as the fallback for optional GeckoLib. Budget moving groups by distance. Emit short, capped, material-specific particles on events. Keep status readable with particles off. Record or synthesize original mono spatial cues with source, trim, loop points and subtitles. Share a nearby loop budget, fade on distance, mute or unload, respect sound controls and avoid overlapping start clicks.
5. **Review in context.** Gate production with one press, a charging dock, a lathe, mixed utility crossing and a blocked tower panel. Capture the same camera at day, night and torchlight, idle/run/stall, all facings, motion and audio off, grayscale, ordinary and expanded text, optional integrations present and absent. Check 1/16/64 instances for frame cost, allocations, active loops and server sync. Ask a fresh player to find the feed, diagnose the stop and recover the batch without a wiki. Record failed guesses and revise the design before multiplying variants.
