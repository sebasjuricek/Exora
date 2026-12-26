# Exora documentation

[Find a technology](PROGRESSION.md) → open its specification → follow the source, recipe and test links → [validate the change](../CONTRIBUTING.md#choose-evidence-for-the-change).

## Where should I start?

| Question | Owner |
| --- | --- |
| What is Exora and how do I run it? | [Project overview](../README.md) and [build instructions](../CONTRIBUTING.md) |
| What experience are we building? | [Vision](VISION.md) |
| What works, and what supplies the next machine? | [Progression and implementation status](PROGRESSION.md) |
| What should we deliver next? | [Roadmap](ROADMAP.md) |
| Is a feature required, elective, deferred or excluded? | [Scope](SCOPE.md) |
| Where can I find a particular product? | [Catalog](CATALOG.md) |
| Why did we choose this direction? | [Decisions](DECISIONS.md) |
| Where does the code live and what must survive an upgrade? | [Architecture and saves](ARCHITECTURE.md) |
| Which versions, libraries and tools do we use? | [Dependencies](DEPENDENCIES.md) |
| How do I make an asset or check a screen? | [Art and UX](ART_AND_UX.md) and [generated asset inventory](asset-census.csv) |
| What changed, and how should I contribute? | [Changelog](../CHANGELOG.md), [contributor workflow](../CONTRIBUTING.md) and [agent instructions](../AGENTS.md) |

## Which specification owns my change?

| Project | Read |
| --- | --- |
| Make the first plate or recover a blank | [I · Workshop](WORKSHOP.md) |
| Generate power, manufacture components, charge tools or survey a site | [II · Electrical](ELECTRICAL.md) |
| Run the steel shop, turn an axle or sort a conveyor | [III · Mechanized](MECHANIZED.md) |
| Connect inventory, craft at a terminal or schedule production | [Factory Networks](FACTORY.md) |
| Start a well, make fuel or commission a power district | [Petroleum and industrial power](PETROLEUM.md) |
| Drive, park and service a chassis | [Vehicles](VEHICLES.md) |
| Secure a gate, operate a patrol or configure defense | [Field Systems](FIELD_SYSTEMS.md) |
| Recall a scout or design a mobile task | [Robotics](ROBOTICS.md) |
| Preview, diagnose or place a structure | [Construction](CONSTRUCTION.md) |
| Fly and return from the Moon | [IV · Aerospace](AEROSPACE.md) |
| Calibrate a laboratory and prepare for Cinder | [V · Atomic](ATOMIC.md) |
| Build precision equipment and a deep-range refit | [VI · Fusion](FUSION.md) |
| Supply habitats and explore Nacre and Prism | [VII · Orbital and Planetary](ORBITAL_AND_PLANETARY.md) |
| Operate phase links and the Exora Nexus | [VIII · Cosmic Engineering](COSMIC_ENGINEERING.md) |

## How to Update Documentation

1. Edit the existing owner in place. Use stable uppercase subject names with underscores. Keep prior versions in Git. Never create archive folders, dated copies or replacement editions.
2. Update [stage status](PROGRESSION.md) and affected links. Change the [roadmap](ROADMAP.md) only when priorities, dependencies or delivery change.
3. Record meaningful player changes in the [changelog](../CHANGELOG.md) and consequential choices in [decisions](DECISIONS.md). Include the reason, affected systems and compatibility impact.
4. Link new subjects here and run `python -B tools/check_docs.py`. Verify behavior against code and tests. An open PR proposes changes until merged into the default branch.
