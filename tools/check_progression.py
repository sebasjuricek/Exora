"""Smoke-test the default manufacturing route through the hand-fed foundry and local handling."""
import json
from pathlib import Path

RECIPES = Path(__file__).resolve().parents[1] / "src/main/resources/data/exora/recipe"
# Include the machine itself. A plate recipe cannot bootstrap its own press.
STATIONS = {
    "minecraft:crafting_shapeless": set(),
    "minecraft:crafting_shaped": set(),
    "minecraft:smelting": set(),
    "exora:pressing": {"exora:mechanical_press", "exora:hand_crank"},
    "exora:electric_pressing": {"exora:electric_press", "FE"},
    "exora:wire_drawing": {"exora:wire_mill", "FE"},
    "exora:electronics_assembly": {"exora:electronics_workbench", "FE"},
    "exora:ore_crushing": {"exora:ore_crusher", "FE"},
    "exora:steelmaking": {"exora:furnace_controller", "exora:refractory_casing", "exora:fuel_hatch",
                          "exora:item_port", "FE"},
    "exora:turning": {"exora:power_lathe", "FE"},
    "exora:mechanized_assembly": {"exora:assembly_bench", "FE"},
}
VANILLA_TAGS = {"minecraft:planks", "minecraft:coals", "c:rods/wooden", "c:cobblestones", "c:nuggets/iron",
                "c:ingots/iron", "c:ingots/copper"}
STEEL_TAGS = {"c:ingots/steel", "c:rods/steel"}
HAND_FED = {"furnace_controller", "refractory_casing", "fuel_hatch", "item_port", "power_lathe",
            "assembly_bench", "steel_ingot", "steel_rod", "steel_frame", "linear_actuator",
            "driven_axle", "control_assembly", "drivetrain_assembly"}
OPTIONAL = {"furnace_slag", "belt_conveyor", "filter_gate", "buffer_crate", "industrial_controller"}
HANDOFF = {"basic_circuit", "battery_cell", "control_relay", "electric_motor", "wound_coil",
           "workshop_shaft_assembly", "copper_wire", "iron_pressed_plate", "copper_pressed_plate",
           "electric_press", "coal_generator", "power_meter", "battery_bank", "reinforced_cable",
           "electric_pump", "water_pipe", "steam_boiler", "steam_pipe", "steam_engine"} | HAND_FED | OPTIONAL


def requirements(recipe):
    needed = STATIONS[recipe["type"]].copy()
    inputs = list(recipe.get("key", {}).values()) + recipe.get("ingredients", [])
    inputs.extend(recipe[key] for key in ("ingredient", "fitting") if key in recipe)
    inputs.extend(part["ingredient"] for part in recipe.get("parts", []))
    for ingredient in inputs:
        if "tag" in ingredient and ingredient["tag"] in VANILLA_TAGS:
            continue
        if ingredient.get("tag") in STEEL_TAGS:
            needed.add("#" + ingredient["tag"])
            continue
        if ingredient.get("type") == "neoforge:components" and ingredient["components"] == {"exora:charge": 0}:
            item = ingredient["items"]  # New cells and packs are empty.
        elif "item" in ingredient:
            item = ingredient["item"]
        else:
            raise ValueError(f"Unmodelled ingredient {ingredient}")
        if not item.startswith("minecraft:"):
            needed.add(item)
    return needed


def reachable(rules, exclude):
    known = set()
    while True:
        before = len(known)
        for inputs, outputs in rules:
            if inputs <= known:
                known.update(outputs - exclude)
        if len(known) == before:
            return known


def require(rules, targets, excluded=frozenset(), label="default survival route"):
    """Facts can include stations, #tags and distinct resources such as fluid:mod:name or heat:source."""
    known = reachable(rules, excluded)
    missing = set(targets) - known
    if not missing:
        return known
    # Trace an example obstruction after the fixed point. Alternatives that work are already resolved.
    trail = []
    fact = min(missing)
    while fact not in trail:
        trail.append(fact)
        if fact in excluded:
            reason = "excluded"
            break
        producers = [inputs - known for inputs, outputs in rules if fact in outputs]
        if not producers:
            reason = "no source"
            break
        pending = min(producers, key=lambda deps: (len(deps), sorted(deps)))
        fact = min(pending)
    else:
        reason = "cycle"
        trail.append(fact)
    raise SystemExit(f"Unreachable in {label} ({reason}): {' needs '.join(trail)}. Missing: {', '.join(sorted(missing))}")


def default_rules():
    rules = [
        ({"exora:dynamo", "exora:hand_crank", "exora:local_cable"}, {"FE"}),
        ({"exora:coal_generator"}, {"exora:ash"}),
    ]
    # Common steel tags have no vanilla source. Prove the mod can fill each one on its own.
    for tag in STEEL_TAGS:
        namespace, name = tag.split(":")
        path = RECIPES.parents[1] / namespace / "tags/item" / (name + ".json")
        for item in json.loads(path.read_bytes())["values"]:
            rules.append(({item}, {"#" + tag}))
    builtins = len(rules)
    for path in sorted(RECIPES.rglob("*.json")):
        recipe = json.loads(path.read_bytes())
        # A service returns the supplied item. The optional guide cannot unlock a machine.
        if recipe.get("service") or recipe["result"]["id"] == "patchouli:guide_book":
            continue
        outputs = {recipe[key]["id"] for key in ("result", "secondary") if key in recipe}
        rules.append((requirements(recipe), outputs))

    return rules, len(rules) - builtins


def check():
    rules, count = default_rules()
    require(rules, {"exora:" + item for item in HAND_FED}, {"exora:" + item for item in OPTIONAL},
            "hand-fed route without handling or slag")
    targets = {"exora:" + item for item in HANDOFF}
    for inputs, outputs in rules:
        targets.update(inputs | outputs)
    require(rules, targets)
    print(f"Reachable: {count} recipes and {len(HANDOFF)} industrial prerequisites")


if __name__ == "__main__":
    check()
