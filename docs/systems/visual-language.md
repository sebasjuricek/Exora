# Visual language by age

**Status:** Ages I and II describe the direction of the current assets. The palette values are art references for new work. Ages III–VIII are proposed. The same slot positions, machine states, control vocabulary and accessibility conventions carry between ages.

## Palettes and signatures

| Age | Primary | Secondary | Accent | Emissive | Shape, finish and identifying motif |
| --- | --- | --- | --- | --- | --- |
| I · Workshop | Dark iron `#3D3B39` | Oiled timber `#70503B` | Worn bronze `#B08149` | Hearth amber `#FFB069` | Timber frames, hand-cut joints, square anvils and exposed shafts. Hammered faces and worn edges. Hearth glow is local; ordinary Workshop components do not emit light. |
| II · Electrical | Charcoal iron `#33383A` | Cream ceramic `#E0D2AE` | Copper `#B66A40` | Warm amber `#FFC658` | Riveted boxes, copper windings, recessed gauges and ceramic terminals. Retain blue water markings and pale steam fittings, the current port vocabulary and existing assets. |
| III · Mechanized | Gunmetal `#363E45` | Brushed steel `#929DA3` | Industrial orange `#E27532` | Signal orange `#FFAB64` | Welded beams, guard rails, numbered valve plates and faceted steel housings. Use soot or oil at serviceable edges and controlled highlights on moving assemblies. |
| IV · Aerospace | Aluminum silver `#AEBBC3` | Ceramic white `#EAF0EF` | Aviation blue `#315EA8` | Ice blue `#83DEFF` | Smooth composite skins, swept fairings, flush fasteners and modular instrument racks. Layer seams and airflow lines give equipment direction. |
| V · Atomic | Graphite `#272C2E` | Shield ceramic `#E4E4D5` | Moss green `#52764B` | Luminous green `#A9ED70` | Dense square shields, keyed clamps, thick sight glass and segmented lab trays. Use a short, labeled interlock signal alongside containment gauges. |
| VI · Fusion | Titanium `#74818D` | Deep navy `#17253D` | Electric blue `#4088CD` | Cyan `#6DF4FF` | Continuous rings and precision ribs around removable service cartridges. Smoother metal and tight geometric lines, with a narrow active trace. |
| VII · Orbital and Planetary | Pearl `#E5E5F2` | Indigo `#353958` | Violet `#8C67D6` | Orchid violet `#C3A4FF` | Rounded pressure shells, segmented berth collars, hardpoints and clean replaceable panels. Exterior viewing lights mark orientation or confirmed service. |
| VIII · Cosmic Engineering | Obsidian `#1C1725` | Iridescent alloy `#756884` | Magenta `#C04BA6` | Prismatic pink `#FF7CE3` | Open lattices, offset rings and floating field elements with visible supports. Prismatic effects stay associated with active fields, with a clear resting silhouette. |

Color values are a material palette, not exact status colors. Use shared icons and labels for ready, no input, connection missing, output blocked, service and unsafe. Make palettes distinguishable in grayscale and under cave light. Paint changes on cars or aircraft do not recolor charge/service fittings, warning glyphs or instruments. Model recognizable vehicle types with original bodywork, lighting, interiors and proportions.

## Asset and interaction rules

| Surface | Apply the age visually | Preserve usable cues |
| --- | --- | --- |
| Machinery | Carry primary and secondary materials into housing, panel seams and movable parts. Give large assemblies an identifiable controller, working body and visible service side. | Shape and label each port. Show what moves and why. Energy, material input, output, byproduct and fluid grades need distinct icons and roles. |
| Tools, armor and components | Repeat a small shape motif and material finish on grips, plates, connectors and cartridge bodies. Add emissive material only to a visible powered or active feature. Use distinct silhouettes at inventory size. | Do not obscure hands, crosshair, armor outline, wear, tier or charge. Use labeled electrical level plates and rated mating connectors. |
| Cables and pipes | Use the origin age's sleeve and mounting style. Make an industrial feeder visibly more substantial than a local wire. | Endpoint shape, stripes and labels identify media and connection type. Do not use one hue as the only way to identify a compatible fluid or link. |
| Interfaces | Use the age palette in bezels, graphs, active accents and diagrams. Workshop favors physical work indicators, Mechanized numbered ports and compact line maps, Aerospace instruments, and Cosmic local/remote views. | Preserve text contrast, slots, tab order, unit formatting, keyboard hints and actual values. Show reserve, limit, current flow and status as distinct fields. |
| Texture and light | Mix a clear material base, directional wear and low-noise shading. Keep small lights local and let occupied bays or trusted endpoints communicate state. | Assets must read by day and night without relying on shaders. Avoid full-bright noise and do not animate danger using flashes alone. |
| Motion, sound and particles | A pumpjack rocks per accepted batch, a filter gate signals its chosen lane, an arm follows a committed transfer, and a reactor ring changes state with actual operation. Show latency with a small transition rather than simulating every hidden part. | Drive animation from approved state or events. Use sound cues for start, rhythm, stop and failure with a bounded nearby range. Cap particles and distant effects; offer reduced motion and flashing. |

For cross-age builds, preserve a visually distinct service face and shared interaction conventions. A texture or recolor alone does not justify a new tier. Screen captures should show idle, active and blocked states, mixed-age factories, representative tools and vehicles, daylight and darkness, and multiple GUI scales. Compare moving machines in a loaded dedicated-server fixture before scaling the number of effects.

[Machine interaction](machine-interaction.md) · [Storage grades](energy-storage.md) · [Vehicle families](../catalog/vehicle-families.md)
