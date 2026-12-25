# Art, sound and interaction standard

**Design target.** Build a shop a player could sketch from memory. Trace the stock through a press, the shaft through a turbine and the sample through a scientific instrument. Give the ram room to travel, support the shaft on bearings and leave space to open the sample chamber. Detail should explain how the object is built, where to stand and what to touch. Aim for clean, believable industrial and scientific equipment that feels at home beside Minecraft blocks.

**Creative direction.** The owner chooses significant changes to each family’s visual and sound identity. Within that direction, use original or explicitly licensed models, textures, motion, panels, illustrations and cues. Compare alternatives in the world. Judge them by character, physical credibility, clarity during play, family resemblance and measured cost. The examples below are starting points. An earlier asset, prototype or sample value sets no permanent constraint.

## Foundation study decision

Use the [inventory and trials](ASSET_CENSUS.md) and [production Workshop](WORKSHOP.md#art-and-interaction) as references. The Workshop uses oxidized enamel, graphite feet, bright working steel, brass collars and a narrow copper stock path. Keep the maker plate small. Reserve diagonal bands for pinch points. Let silhouette, level and text carry the signal in monochrome. Test movement against real stock and installed neighboring blocks before adopting a model.

Follow the [bench and tower studies](FOUNDATIONS.md#art-and-interaction) for hierarchy. Keep item and inventory positions stable. Show the result and the immediate obstacle together. Offer a separate Ports view with a keyboard equivalent. Structures may use a side sheet to keep the marked fitting visible. Wrap recovery text before positioning controls. Put limits, current contents and pending amounts on distinct lines. Confirm destructive operations separately. The prototype shortcut letters are local trials, subject to rebinding and localization.

Bake shells and static fittings into the chunk mesh. Spend live vertices on working links, gauges and held stock. Measure those passes separately with culling and effects disabled. Use the [measured study](FOUNDATIONS.md#cost) as a comparison, never as a guaranteed budget for a populated factory.

## A family resemblance across eight ages

Try a recurring detail such as a maker's plate with a cut corner. Repeat it on the service face, inventory icon and plan thumbnail so players can orient the machine. Give each age its own engineering character while keeping the meanings of familiar controls, connections and warnings consistent.

| Family | Form, finish and movement | Interface and audible character |
| --- | --- | --- |
| I · [Workshop production](WORKSHOP.md#art-and-interaction) | Oxidized enamel bridge, graphite shoes, working steel, copper flywheel and a red hand grip. Keep the die and stock visible. | Teal header and four marks echo the press. Warm input and mint output have text labels and flow arrows. Separate the ratchet, impact, completion ring and stop. |
| II · Electrical | Folded sage enamel case, cream ceramic feet, copper winding behind a vent and a real disconnect lever. | Moving-coil dial with numeric reading, relay flag and engraved terminal map. Low hum follows draw. One click on trip. |
| III-A · Foundry | Deep graphite bed, replaceable refractory bricks, machined rails and guarded ochre drives. | Work order clipped above two trays. Show spent heat separately. Feed, cut, withdraw and silence on hold. |
| III-B · Factory | Pale steel uprights, blue-green shelf tags, frosted glass readers and a visible parcel latch. Robot tools change silhouette. | A dispatch board tracks deliveries while the crafting grid stays available. Brief latch and dock chime. |
| III-C · Works | Ribbed tanks, bolted flanges, chalk-white grade bands and a narrow orange service walk. Trace the shaft between independent feeders. | Piping diagram and per-outlet flags. Low engine loop, short valve transient and pressure relief tied to real changes. |
| III-D/E · Mobility and field | Stamped body panels over a visible chassis, functional suspension and modular hardpoints. Keep field markings removable. | Glanceable speed, reserve and service symbols. Rolling, motor and surface sounds take priority over status tones. |
| IV · Aerospace | Lightweight spars, white ceramic skins and cobalt seals. | Flight strip, attitude and return reserve. Airlock latch and restrained cabin cues. |
| V · Atomic | Shielded masonry, inset observation glass, numbered sample carriers. | Instrument trace with explicit units and exposure band. A soft sample detent. |
| VI · Fusion | Repeated cooled ribs, dark channels, small violet alignment marks. | Stable phase dial and heat balance. Narrow harmonic change with load. |
| VII · Orbital and Planetary | Dock collars, gold insulation patches and contrasting handholds. | Berth map and destination manifest. Contact and pressure confirmation. |
| VIII · Cosmic | Broad dark ceramic planes, split rings and aligned luminous apertures. | Two-site schematic with a visible local fallback. Spatial pulse only on a committed connection. |

**Material trials.** An optional first study pairs graphite `#30383C`, porcelain `#E7DFC7` and oxidized enamel `#426462` with copper `#B56B43`. Compare finishes against vanilla wood, stone and copper in the same light. Separate working surfaces by value. Worn die edges, soot beside a burner and shadows under fasteners should have a physical cause. Keep instrument markings readable in a cave. Test whether an unpowered machine looks idle under bright light.

## Read the yard from a distance

Use these viewpoints to compare alternatives. Adjust distances for the size of the object. Keep a consistent answer to each question across connected equipment.

- **What does it do?** At 48 blocks, distinguish the upright press, horizontal lathe, tall column and low generating hall by silhouette. Suppress distant detail that adds cost without helping recognition.
- **Where do I connect it?** At 16 blocks, identify the service face and working axis. A bolt, recessed mouth, flange and keyed tabs could distinguish FE, items, liquid and signal. Make a branch visibly different from a crossing. Only join lines that actually connect.
- **What needs attention?** At four blocks, show port direction, identity and medium. Match the ID in the panel, preview, guide and recipe view. Distinguish hold, shortage and blockage by shape as well as color. If D is backed up, mark D on the machine.
- **What am I holding?** Check components at inventory size. A plate, blank and contact should read by profile even in grayscale. Test held, dropped, mounted and worn views, both hands, armor layers and the hotbar charge bar.

## Interaction grammar

**First use.** Open on the ordinary survival task. Show the input, result, next action and any immediate obstacle. A hand press can show the blank, handle and remaining strokes. An instrument can put the sample and reading together. Give each machine its own layout. Keep familiar actions predictable, including a consistent way to open **Ports** by click or keyboard and **Plan** on structures. Teach essential operations in the game with JEI and Patchouli absent.

**Everyday storage.** Connect ordinary storage by wire to one [crafting terminal](FACTORY.md). Open it, search available stock, deposit an item, withdraw a stack or craft directly using connected ingredients. Keep the search while crafting and show what is missing or where a return will fit. No ticket, route or delivery setup enters this flow.

**More control when needed.** Reveal tuning, detailed measurements and causes on demand. Offer tickets when the player chooses logistics or advanced production. Keep dispatch, route editing and machine orders out of routine crafting. Preserve keyboard focus, selection and search across views. Explain when a server change invalidates a choice.

| Situation | Primary view | Action on the same screen |
| --- | --- | --- |
| Workshop press paused | Blank held · one stroke left | Highlight the handle and operator's recovery control. |
| Terminal craft missing an ingredient | One more iron plate needed | Highlight the ingredient and keep the selected recipe open. |
| Powered bench slow | 16 of 48 FE/t · 1,920 FE left | Show measured input, limiting cable or competing demand when known. Mark an unknown cause honestly. |
| Tower outlet blocked | D · Still Bottoms full · rear | Select D to light its face and trace the nearest stopped route. Keep pending products visible. |
| Ticket awaiting supplies | 2 shafts needed · 1 promised | Reveal the source and last transfer. Offer a smaller batch or return to pickup. |

Keep FE, FE/t, mB, mB/t, duration and item counts distinct. Identify measurements, reservations and estimates. Show the first actionable fault and remedy before technical detail. Preview returned stock and sunk costs before a destructive action.

Use translated text, legible numerals, shape and words for each condition, keyboard navigation, narration and alternatives to hover or sound. Wrap or open details before shrinking text. Keep player slots clear at supported GUI scales with long translations and JEI docked. Compare the [old tank](images/electrical-phase-f-tank-panel.png), [foundry](images/mechanized-panel.png) and [tower](images/tower-plan.png) captures, particularly the layer legend competing with inventory space.

## Production and acceptance

1. **Inventory every family.** For every block, variant, component, tool, armor, cable, pipe, fluid, vehicle, fitting, world prop and test fixture record ID or glob, owner, source master, generated outputs, license and state. Include runtime poses, animations, panels, JEI, Patchouli diagrams, illustrations, icons, particles, light, sounds, subtitles and public captures. Track each as unreviewed, prototyped, accepted or retired with evidence. Historical captures stay historical. No implemented age gets an automatic exemption.
2. **Block out.** Choose an editable master and tools suited to the family. Blender can test swept clearance and assemblies. Blockbench can check UVs, item transforms and rig hierarchy. A script can derive variants from shared geometry. Record units, facing, pivots and axis conversion. Verify an asymmetric detail in the game. Match selection, collision, service reach, neighboring clearance and multiblock plan cells in every rotation.
3. **Paint and export.** Choose resolution and detail for the viewing distance and hardware cost. Compare adjacent parts in the same scene. Check seams, transparency, overlapping faces and mip bleed. Keep stable runtime names and paths under the mod namespace. Store masters and intermediate studies outside runtime resources. Document tool and plugin versions, inputs, export settings and a [clean reproduction check](../CONTRIBUTING.md).
4. **Animate and mix.** Let the mechanism suggest the motion and sound. Tie operating cues to accepted strokes, actual flow and committed work. A coasting wheel must still communicate a stop. Interpolate on the client and restore the current pose on rejoin. Provide a static reduced-motion view, readable status with effects off and a native fallback for optional GeckoLib. Record source, processing, loop points and subtitles for audio. Respect volume controls. Bound nearby loops, moving parts and particles by distance and activity. Stop sounds on unload.
5. **Review in context.** Before rollout compare a press, charging dock, lathe, mixed utility crossing and blocked tower D panel. Repeat the same camera in daylight, darkness and torchlight across idle, working and stalled states. Test all facings, grayscale, expanded text, motion and sound off, and optional integrations present and absent. Compare frame time, allocations, active loops and server sync for 1, 16 and 64 visible instances against a static scene. Record hardware, settings and regressions. Ask a new player to find the feed, diagnose a stop and recover the batch without a wiki. When storage arrives, repeat with a deposit, search, withdrawal and direct craft before introducing dispatch. Record wrong turns and resolve them before multiplying variants.
