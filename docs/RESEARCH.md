# Research

Research grants knowledge and reusable process improvements. The proposed model adds practical prerequisites and costs through materials, scientific samples, data, compute, electricity, and laboratory capability. A learned recipe still depends on a suitable production facility.

## Proposed graph

| Research domain | Typical first milestone link | Branch outcomes |
| --- | --- | --- |
| Mechanical and industrial engineering | Hand tooling → mechanical working → early electrical manufacturing | Better part production, assembly, recycling, process control |
| Electrical engineering | Workshop commissioning → fundamentals → basic circuits and grid commissioning | Storage, meters, substations, power protection |
| Materials science and chemistry | Basic metallurgy → electrical instrumentation → precision materials and process chemistry | Polymers, ceramics, composites, refining |
| Computer science and robotics | Basic circuits → controllers and machine networking → industrial automation | Storage networks, compute, robotic arms, remote operation |
| Aerospace engineering and cybernetics | Precision materials and controls → flight engineering and modular equipment | Lift, flight control, suit modules, drones |
| Atomic science and particle physics | Precision instruments and laboratory infrastructure → atomic and particle research | Abstract generation, advanced instruments, scientific data |
| Biotechnology and nanotechnology | Industrial chemistry and advanced instruments → habitat and fabrication research | Fictional closed-loop habitats, advanced materials, nanofabrication |
| Quantum computing and fusion research | Advanced compute and scientific data → fusion and space readiness | Simulation capacity, advanced fabrication, life support |
| Exotic and dimensional physics | Off-world manufacturing and exotic instruments → dimensional engineering | Teleportation, gravity control, replication, megaprojects |

Biotechnology here is a fictional gameplay discipline. Specific placements after the Workshop are proposals. [Progression](PROGRESSION.md)

## Proposed Workshop requirements

| Record | Requires | Unlocks or demonstrates |
| --- | --- | --- |
| Hand tooling | Gather vanilla wood, copper, iron, and stone and craft the basic tools | Manual blanks, the Research Bench, and Hand Crank |
| Mechanical Working | Research Bench and the server-validated sample cost | A recipe for the Mechanical Press and its first pressing process |
| Pressed Plate | Complete the pressing process with mechanical energy | Evidence of powered manufacturing, plus a plate for assembly |
| Workshop Commissioned | Mechanical Working, Pressed Plate evidence, and a shaft assembly | First age milestone and an entry point to future Electrical research |
| Optional material recovery | Hand tooling and a separate sample cost | Proposed post-slice recovery process with no effect on the Workshop gate |

The research node and operating capability form two separate requirements. Learning Mechanical Working lets players build the press. A valid source, available input, and room for output allow it to run. [Workshop playthrough](ages/01-workshop.md)

## Data model

A proposed node records a namespaced ID, age, discipline, prerequisite IDs, required capabilities, typed costs, grants, and localization keys. Grant types should describe specific gameplay behavior, such as access to a recipe. Validate duplicate IDs where applicable, missing references, prerequisite cycles, invalid costs, and references to unavailable capabilities when loading data. Reject invalid graphs with actionable IDs and diagnostics before activating them.

Research transactions should validate costs, requirements, and previous unlocks before debiting inputs. A repeated request must leave already completed work and inventories unchanged. Report unmet prerequisites through a server-supplied view. [Core](systems/core.md) · [Science](systems/science.md)
