"""Smoke-test default Workshop and Electrical reachability. No proposed recipes or runtime rules."""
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
}
VANILLA_TAGS = {"minecraft:planks", "c:rods/wooden", "c:cobblestones", "c:nuggets/iron",
                "c:ingots/iron", "c:ingots/copper"}
HANDOFF = {"basic_circuit", "battery_cell", "control_relay", "electric_motor", "wound_coil",
           "workshop_shaft_assembly", "copper_wire", "iron_pressed_plate", "copper_pressed_plate",
           "electric_press", "coal_generator", "power_meter", "battery_bank", "reinforced_cable",
           "electric_pump", "water_pipe", "steam_boiler", "steam_pipe", "steam_engine"}


def requirements(recipe):
    needed = STATIONS[recipe["type"]].copy()
    inputs = list(recipe.get("key", {}).values()) + recipe.get("ingredients", [])
    inputs.extend(recipe[key] for key in ("ingredient", "fitting") if key in recipe)
    inputs.extend(part["ingredient"] for part in recipe.get("parts", []))
    for ingredient in inputs:
        if "tag" in ingredient and ingredient["tag"] in VANILLA_TAGS:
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


def check():
    rules = [
        ({"exora:dynamo", "exora:hand_crank", "exora:local_cable"}, {"FE"}),
        ({"exora:coal_generator"}, {"exora:ash"}),
    ]
    for path in sorted(RECIPES.rglob("*.json")):
        recipe = json.loads(path.read_bytes())
        # A service returns the supplied item. The optional guide cannot unlock a machine.
        if recipe.get("service") or recipe["result"]["id"] == "patchouli:guide_book":
            continue
        outputs = {recipe[key]["id"] for key in ("result", "secondary") if key in recipe}
        rules.append((requirements(recipe), outputs))

    known = set()
    while True:
        before = len(known)
        for inputs, outputs in rules:
            if inputs <= known:
                known.update(outputs)
        if len(known) == before:
            break

    missing = {"exora:" + item for item in HANDOFF} - known
    for inputs, outputs in rules:
        missing.update((inputs | outputs) - known)
    if missing:
        raise SystemExit("Unreachable in the default survival route: " + ", ".join(sorted(missing)))
    print(f"Reachable: {len(rules) - 2} recipes and {len(HANDOFF)} industrial prerequisites")


if __name__ == "__main__":
    check()
