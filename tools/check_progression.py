"""Smoke-test the default manufacturing route through the hand-fed foundry, local handling, all six petroleum projects."""
import json
from pathlib import Path

RECIPES = Path(__file__).resolve().parents[1] / "src/main/resources/data/exora/recipe"
# Include the machine itself. A plate recipe cannot bootstrap its own press.
STATIONS = {
    "minecraft:crafting_shapeless": set(),
    "minecraft:crafting_shaped": set(),
    "minecraft:smelting": set(),
    "minecraft:stonecutting": set(),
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
        if ingredient.get("type") == "neoforge:components" and (ingredient["components"] == {"exora:charge": 0} or
                ingredient.get("strict") and not ingredient["components"]):
            item = ingredient["items"]  # Require unused stock for cells, packs and valves.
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


# This small test manifest is also checked against every GasRecipe.Order by the Java codec fixture.
GAS = json.loads((RECIPES.parents[4] / "gameTest/resources/exora/gas_orders.json").read_bytes())
RECOVERY = "furnace:second_item_port"


def validate_gas(path, recipe):
    order = recipe.get("order")
    spec = GAS.get(order)
    if not spec or path.relative_to(RECIPES).with_suffix("").as_posix() != spec["id"]:
        raise ValueError(f"{path}: no installed machine lookup for {order!r}")
    for key, maximum in (("rate", spec["max_rate"]), ("energy", 2**31 - 1)):
        value = recipe.get(key)
        if type(value) is not int or not 1 <= value <= maximum:
            raise ValueError(f"{spec['id']}: {key} {value!r} outside 1..{maximum}")
    ports = recipe.get("ports")
    if not isinstance(ports, list) or len(ports) != len(spec["ports"]):
        raise ValueError(f"{order}: expected {len(spec['ports'])} ports")
    net = {"carbon": 50, "liner": 250, "rigid": 100, "resilient": 100}.get(order, 0)
    for i, (port, expected) in enumerate(zip(ports, spec["ports"])):
        delta = port.get("delta") if isinstance(port, dict) else None
        if (type(delta) is not int or not -2000 <= delta <= 4000 or not delta
                or ("+" if delta > 0 else "-") != expected[0] or port.get("grade") != expected[1:]):
            raise ValueError(f"{order}: expected {expected} at port {i} with delta in -2000..4000")
        net += delta
    if net:
        raise ValueError(f"{order}: unbalanced fluids ({net:+d} mB)")


def check_gas_boundaries():
    for spec in GAS.values():
        path = RECIPES / (spec["id"] + ".json")
        data = json.loads(path.read_bytes())
        validate_gas(path, dict(data, rate=spec["max_rate"]))
        for invalid in (dict(data, rate=spec["max_rate"] + 1), dict(data, energy=0),
                        dict(data, ports=list(reversed(data["ports"])) if len(data["ports"]) > 1 else []),
                        dict(data, ports=[dict(data["ports"][0], delta=0), *data["ports"][1:]])):
            try:
                validate_gas(path, invalid)
            except ValueError:
                continue
            raise AssertionError(f"Accepted invalid gas recipe {invalid}")


def default_rules():
    rules = [
        ({"exora:charging_dock", "FE", "exora:geological_scanner"}, {"survey"}),
        ({"survey", "exora:sample_canister", "exora:workshop_hammer"}, {"exora:bauxite_sample"}),
        ({"exora:bauxite_sample"}, {"exora:bauxite"}),
        ({"survey", "FE", "exora:works_section", "exora:pumpjack"}, {"fluid:crude_oil"}),
        ({"exora:heater_box"}, {"heat:charcoal"}),
        ({"exora:heater_box", "fluid:industrial_gas"}, {"heat:gas"}),
        ({"exora:gas_turbine_hall", "exora:turbine_rotor", "exora:works_section", "fluid:industrial_gas"},
         {"turbine power"}),
        ({"exora:reserve_relay", "exora:battery_bank", "field power"}, {"automatic standby"}),
        ({"exora:load_governor", "turbine power", "station power"}, {"district dispatch"}),
        ({"exora:station_diesel", "exora:works_section", "fluid:station_oil"}, {"station power"}),
        ({"exora:load_governor", "gas power", "station power"}, {"paired dispatch"}),
        ({"exora:motor_generator","exora:works_section","fluid:motor_fuel"},{"motor power"}),
        ({"exora:fuel_service_port","exora:service_can","fluid:motor_fuel"},{"depot fill"}),
        ({"exora:gas_engine", "exora:works_section", "fluid:industrial_gas"}, {"gas power"}),
        ({"exora:field_engine", "fluid:field_oil"}, {"field power"}),
        ({"exora:dynamo", "exora:hand_crank"}, {"FE"}),
        ({"exora:coal_generator"}, {"exora:ash"}),
    ]
    # Common steel tags have no vanilla source. Prove the mod can fill each one on its own.
    for tag in STEEL_TAGS:
        namespace, name = tag.split(":")
        path = RECIPES.parents[1] / namespace / "tags/item" / (name + ".json")
        for item in json.loads(path.read_bytes())["values"]:
            rules.append(({item}, {"#" + tag}))
    rules.append(({"exora:item_port", "exora:furnace_controller"}, {RECOVERY}))
    count = 0
    for path in sorted(RECIPES.rglob("*.json")):
        count += 1
        recipe = json.loads(path.read_bytes())
        if recipe["type"] == "exora:gas_processing":
            validate_gas(path, recipe)
            order = recipe["order"]
            station = {"separate": "separator", "dress": "gas_dresser", "blend": "blend_drum",
                       "tower":"fractionating_tower","road":"blend_drum","materials":"blend_drum","liner":"materials_processor",
                       "return": "residue_converter", "gas_order": "residue_converter",
                       "carbon": "residue_converter", "station_blend": "blend_drum",
                       "rigid": "materials_processor", "resilient": "materials_processor"}[order]
            ports = recipe["ports"]
            needs = {"exora:" + station, "FE", "exora:service_can"}
            if order == "station_blend":
                needs.add("exora:bulk_head")
            if order in ("separate", "dress") or station == "residue_converter":
                needs.add("exora:works_section")
            products = set()
            for port in ports:
                (needs if port["delta"] < 0 else products).add("fluid:" + port["grade"])
            if order == "carbon":
                products.add("exora:carbon_insert")
            if order == "tower":
                needs.update({"exora:works_section","exora:tray_bundle"})
                rules.append((needs|{"heat:gas"},products))
                needs.add("heat:charcoal")
            if order == "liner":
                needs.add("exora:polymer")
                products.add("exora:conversion_liner")
            if order in ("rigid", "resilient"):
                products.add("exora:polymer" if order == "rigid" else "exora:synthetic_rubber")
            rules.append((needs, products))
            continue
        if recipe["type"] == "exora:grease_milling":
            assert path.stem == recipe["order"] and 0 < recipe["rate"] <= 16 and recipe["energy"] > 0
            source, products = {
                "bearings": ("fluid:still_bottoms", {"exora:bearing_grease", "fluid:bitumen"}),
                "paving": ("fluid:still_bottoms", {"fluid:bitumen"}),
                "road": ("fluid:bitumen", {"exora:asphalt"}),
                "pack": ("fluid:bitumen", {"exora:bitumen_bale"}),
                "unpack": ("exora:bitumen_bale", {"fluid:bitumen"}),
            }[recipe["order"]]
            rules.append(({"exora:grease_mill", "FE", source}, products))
            continue
        if recipe["type"] == "exora:field_distillation":
            assert recipe["field_oil"] + recipe["still_bottoms"] == recipe["crude_oil"] <= 2000
            assert recipe["rate"] <= 24
            assert min(recipe[k] for k in ("energy", "rate", "field_oil", "still_bottoms")) > 0
            for heat in ("heat:charcoal", "heat:gas"):
                rules.append(({"fluid:" + recipe.get("input", "crude_oil"), "exora:service_can", heat, "FE",
                               "exora:field_still", "exora:works_section"}, {"fluid:field_oil", "fluid:still_bottoms"}))
            continue
        # A service returns the supplied item. The optional guide cannot unlock a machine.
        if recipe.get("service") or recipe["result"]["id"] == "patchouli:guide_book":
            count -= 1
            continue
        outputs = {recipe[key]["id"] for key in ("result", "secondary") if key in recipe}
        inputs = requirements(recipe)
        if recipe["type"] == "exora:steelmaking" and "secondary" in recipe:
            slag = recipe["secondary"]["id"]
            outputs.discard(slag)
            rules.append((inputs | {RECOVERY}, {slag}))
        rules.append((inputs, outputs))

    return rules, count


def check():
    rules, count = default_rules()
    check_gas_boundaries()
    # The first pair can run back-to-back, but cannot make its own starting plates.
    pair = {"exora:dynamo", "exora:electric_press", "FE"}
    require(rules, pair, {"exora:local_cable", "exora:coal_generator"}, "direct hand-powered pair")
    if reachable(rules, {"exora:mechanical_press"}) & pair:
        raise SystemExit("Powered feed bypassed Workshop plates")
    require(rules, {"exora:construction_setter", "exora:charging_dock", "FE"},
            {"exora:steel_ingot", "exora:furnace_controller", "exora:level_ii_charging_dock"},
            "Level I Setter before steel")
    require(rules, {"exora:steel_ingot", "exora:furnace_slag"}, {"exora:construction_setter"},
            "both furnaces by hand")
    bypass = require(rules, {"exora:steel_ingot"}, {RECOVERY}, "steel without the second item port")
    if "exora:furnace_slag" in bypass:
        raise SystemExit("Slag reachable with the second item port disabled")
    require(rules, {"exora:furnace_slag"}, label="fitted slag recovery")
    # MAT-01. Neither recovery, handling nor any surveyed or fluid product may bootstrap dry stock.
    bridge = {"iron_metal_blank", "copper_metal_blank", "iron_pressed_plate", "copper_pressed_plate",
              "metal_grating", "workshop_shaft_assembly", "formed_case", "wound_coil", "electric_motor",
              "electrical_contact", "basic_circuit", "control_relay", "copper_wire"}
    late = {"service_can", "pumpjack", "bearing_grease", "journal_bearing", "polymer", "lined_case",
            "seal_ring", "industrial_trunk", "construction_setter"}
    excluded = {"exora:" + name for name in OPTIONAL | late} | {"survey", RECOVERY}
    excluded.update(fact for _, products in rules for fact in products if fact.startswith("fluid:"))
    require(rules, {"exora:" + name for name in HAND_FED | bridge} | {"#" + tag for tag in STEEL_TAGS},
            excluded, "dry Workshop to first assembly")
    floor = {"exora:industrial_flooring"}
    require(rules, floor, excluded, "aggregate flooring without slag")
    require(rules, floor, {"exora:tailings_aggregate"}, "recovered slag flooring without aggregate")
    if reachable(rules, {RECOVERY, "exora:tailings_aggregate"}) & floor:
        raise SystemExit("Flooring bypasses both documented bills")
    targets = {"exora:" + item for item in HANDOFF}
    for inputs, outputs in rules:
        targets.update(inputs | outputs)
    require(rules, targets)
    field = {"field power", "fluid:still_bottoms", "exora:aluminum_stock", "exora:storage_tank"}
    require(rules, field, {"exora:line_pipe"}, "manual first oil")
    for gate in ("heat:charcoal", "survey", "exora:linear_actuator", "exora:service_can"):
        assert not field <= reachable(rules, {gate}), gate
    # Guard both ways of silently moving III-C1 behind a later build.
    for output, extra in (("fluid:crude_oil", "level_ii"), ("heat:charcoal", "industrial_gas")):
        gated = [(inputs | {extra} if output in products else inputs, products) for inputs, products in rules]
        assert not field <= reachable(gated, set()), extra
    line = {"exora:" + name for name in ("journal_bearing", "grease_mill", "transfer_station", "stop_valve",
            "priority_valve", "check_valve", "flow_meter", "tank_switch", "line_crossing", "bitumen_line",
            "bitumen_bale", "asphalt")}
    require(rules, line, {"exora:aluminum_stock"}, "gathering lines from III-C1")
    for gate in ("exora:journal_bearing", "exora:bearing_grease", "fluid:still_bottoms"):
        assert "exora:transfer_station" not in reachable(rules, {gate}), gate
    assert "exora:bitumen_bale" not in reachable(rules, {"fluid:still_bottoms"})
    seals = {"heat:gas", "gas power", "exora:polymer", "exora:synthetic_rubber", "exora:seal_ring",
             "exora:lined_case", "exora:storage_silo", "fluid:petrochemical_feedstock"}
    require(rules, seals, {"exora:line_pipe", "exora:aluminum_stock"}, "manual first seals")
    for gate in ("heat:charcoal", "fluid:wet_gas", "exora:journal_bearing", "exora:blend_drum"):
        assert not seals <= reachable(rules, {gate}), gate
    late_mill = [(inputs | {"exora:seal_ring"} if "exora:grease_mill" in products else inputs, products)
                 for inputs, products in rules]
    assert "exora:seal_ring" not in reachable(late_mill, set())
    yard = {"motor power", "depot fill", "fluid:petrochemical_feedstock", "exora:conversion_liner", "exora:aluminum_stock"}
    require(rules, yard, {"exora:level_ii_battery_cell", "exora:line_pipe", "exora:industrial_trunk"},
            "can-fed tower on earlier power")
    for gate in ("exora:tray_bundle", "exora:lined_case", "fluid:settled_oil", "fluid:naphtha"):
        assert not yard <= reachable(rules, {gate}), gate
    industrial = {"exora:" + name for name in ("industrial_meter", "feeder_breaker", "level_ii_charging_dock",
                  "level_ii_battery_bank")}
    require(rules, industrial, {"exora:fractionating_tower"}, "industrial power from molded stock")
    assert "exora:level_ii_battery_bank" not in reachable(rules, {"exora:polymer"})
    base = {"paired dispatch", "exora:residue_converter", "exora:station_oil_header", "exora:station_oil_line"}
    require(rules, base, {"exora:carbon_insert", "fluid:motor_fuel", "exora:asphalt"}, "station without export sinks")
    for gate in ("exora:compression_block", "exora:bulk_head", "exora:conversion_liner", "fluid:station_oil"):
        assert "station power" not in reachable(rules, {gate}), gate
    circular = [(i | {"exora:carbon_insert"} if "exora:residue_converter" in o else i, o) for i, o in rules]
    assert "exora:carbon_insert" not in reachable(circular, set())
    require(rules, {"district dispatch", "automatic standby"} | industrial,
            {"exora:aluminum_stock", "fluid:motor_fuel"}, "district without flight or road stock")
    for gate in ("carbon_insert", "driven_axle", "turbine_rotor", "gas_turbine_hall"):
        assert "turbine power" not in reachable(rules, {"exora:" + gate}), gate
    require(rules, {"automatic standby"}, {"exora:level_ii_battery_bank", "exora:gas_turbine_hall"},
            "standby on Level I")
    # Only a single survey and earlier FE are supplied. No optional generator can create the FE fact.
    handoff = {"exora:polymer", "exora:synthetic_rubber", "exora:aluminum_stock",
               "fluid:petrochemical_feedstock", "fluid:motor_fuel", "exora:fractionating_tower"}
    elective = {"exora:" + item for item in ("residue_converter", "carbon_insert", "station_diesel", "load_governor",
                "reserve_relay", "gas_turbine_hall", "turbine_rotor", "bulk_head", "industrial_trunk",
                "level_ii_battery_cell", "line_pipe", "field_engine", "gas_engine", "motor_generator")}
    require(rules, handoff, elective, "independent Age IV supplies")
    for gate in ("exora:sample_canister", "exora:tray_bundle", "exora:materials_processor", "exora:blend_drum"):
        assert not handoff <= reachable(rules, elective | {gate}), gate
    print(f"Reachable: {count} recipes and {len(HANDOFF)} industrial prerequisites")


if __name__ == "__main__":
    check()
