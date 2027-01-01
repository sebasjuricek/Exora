"""Check installed III-C1–C6 costs and the independent Aerospace supply manifest."""
import argparse
from collections import Counter
import json
from math import ceil, hypot
from random import Random
from statistics import median

from check_progression import OPTIONAL, RECIPES, default_rules, require

GRADES = [(2, 16), (4, 20), (6, 24)]

# Inputs to the optional historical comparison only. These are not installed recipes.
SCANNER = Counter(battery_cell=1, basic_circuit=1, copper_wire=2, glass=1)
PUMP = Counter(steel_frame=1, linear_actuator=1, control_assembly=1, drivetrain_assembly=1, iron_pressed_plate=2)
REFINERY = Counter(steel_frame=2, control_assembly=1, electric_motor=1, ceramic_insulator=4,
                   brick=4, iron_pressed_plate=4)
FITTINGS = Counter(steel_rod=2, glass=2, iron_pressed_plate=2)
GENERATOR = Counter(steel_frame=1, electric_motor=1, wound_coil=2, basic_circuit=1, iron_pressed_plate=2)
PROCESSOR = Counter(steel_frame=1, basic_circuit=1, electric_motor=1, iron_pressed_plate=2)
FIRST = SCANNER + PUMP + REFINERY + FITTINGS
WORKS = FIRST + GENERATOR + PROCESSOR
CUTS = {"motor": 350, "gas": 250, "feed": 300, "bitumen": 100}


def stock_cost(bill, *, direct_ingots=True):
    """Prefer powered plates and wire. Pool leftovers and round each real recipe up to whole batches."""
    recipes = {}
    for path in sorted(RECIPES.rglob("*.json")):
        recipe = json.loads(path.read_bytes())
        if recipe["type"] in {"exora:field_distillation", "exora:grease_milling", "exora:gas_processing"} or (recipe["type"] == "minecraft:stonecutting"
                                                         and recipe["result"]["id"] in {"exora:line_pipe", "exora:header_pipe"}):
            continue  # fluid-only order and reverse cuts have no construction cost
        item = recipe["result"]["id"].removeprefix("exora:")
        # Both powered feeds make the same plates. Select by input, independent of file order.
        if recipe["type"] == "exora:electric_pressing" and item in {"iron_pressed_plate", "copper_pressed_plate"}:
            metal = item.removesuffix("_pressed_plate")
            feed = {"tag": f"c:ingots/{metal}"} if direct_ingots else {"item": f"exora:{metal}_metal_blank"}
            if recipe["ingredient"] != feed:
                continue
        if not recipe.get("service") and (item not in recipes or "energy" in recipe):
            recipes[item] = recipe
    left, raw, orders = Counter(), Counter(), Counter()
    tags = {"c:rods/steel": "steel_rod", "c:ingots/steel": "steel_ingot", "c:ingots/iron": "iron_ingot",
            "c:ingots/copper": "copper_ingot", "c:nuggets/iron": "iron_nugget", "c:rods/wooden": "stick",
            "minecraft:coals": "coal"}

    def make(item, amount, path=()):
        if item in path:
            raise ValueError(f"Cycle {path} -> {item}")
        if item == "workshop_hammer" or item not in recipes:
            raw[item] += amount
            return
        needed = amount - left[item]
        if needed <= 0:
            left[item] -= amount
            return
        recipe = recipes[item]
        count = recipe["result"].get("count", 1)
        runs = ceil(needed / count)
        orders[item] += runs
        left[item] = runs * count - needed
        parts = [(recipe["key"][key], 1) for key in "".join(recipe.get("pattern", [])) if key != " "]
        parts.extend((entry, 1) for entry in recipe.get("ingredients", []))
        parts.extend((part["ingredient"], part["count"]) for part in recipe.get("parts", []))
        if "ingredient" in recipe:
            parts.append((recipe["ingredient"], recipe.get("input_count", 1)))
        if "fitting" in recipe:
            parts.append((recipe["fitting"], 1))
        for entry, qty in parts:
            name = tags[entry["tag"]] if "tag" in entry else (entry.get("item") or entry["items"]).split(":")[1]
            make(name, runs * qty, path + (item,))

    for key, qty in bill.items():
        make(key, qty)
    costs = Counter()
    for key, count in orders.items():
        recipe = recipes[key]
        costs[recipe["type"]] += count * recipe.get("energy", 0)
    return raw, +costs


def study_bootstrap():
    # Prospective rules are isolated from the proof of what's playable. Heat and fluids have separate keys.
    rules, _ = default_rules()
    stock = {"exora:" + name for name in WORKS if name not in {"glass", "brick"}}
    exclude = {"exora:" + item for item in OPTIONAL}
    require(rules, stock, exclude, "construction stock")
    products = {"fluid:" + name for name in CUTS}
    rules.extend([(set(), {"heat:charcoal"}), ({"fluid:gas"}, {"historical:gas_heat"}),
                  ({"fluid:gas"}, {"power:industrial"}), ({"fluid:feed", "FE"}, {"polymer", "rubber"})])
    rules.append((stock | {"FE"}, {"fluid:crude"}))
    rules.append(({"fluid:crude", "FE", "heat:charcoal"}, products))
    forbidden = exclude | {"historical:gas_heat", "power:industrial", "polymer", "rubber", "aluminum"}
    require(rules, products, forbidden, "first four cuts")
    for extra in ("historical:gas_heat", "power:industrial", "rubber", "polymer", "aluminum"):
        broken = rules[:-2] + [(rules[-2][0] | {extra}, {"fluid:crude"}), rules[-1]]
        try:
            require(broken, {"fluid:crude"}, label="deliberate cycle")
        except SystemExit as error:
            expected = "no source" if extra == "aluminum" else "cycle"
            if expected not in str(error):
                raise
        else:
            raise ValueError(f"Failed to reject {extra} in first pump")


def study_distances():
    # Offline layout experiment, no game RNG or world data. One guaranteed cell per 512-block square.
    distances = []
    for seed in range(16):
        rng = Random(seed)
        sites = []
        for x in range(-3, 3):
            for z in range(-3, 3):
                fixed = rng.randrange(4)
                for cell in range(4):
                    if cell == fixed or rng.randrange(4) == 0:
                        sites.append((512*x + 256*(cell % 2) + 128 + rng.randint(-24, 24),
                                      512*z + 256*(cell // 2) + 128 + rng.randint(-24, 24)))
        for _ in range(256):
            px, pz = rng.randrange(-512, 512), rng.randrange(-512, 512)
            d = min(hypot(px-x, pz-z) for x, z in sites)
            assert d <= 608
            distances.append(d)
    distances.sort()
    print("Nearest planar oil distance (median, p95, max)",
          round(median(distances)), round(distances[ceil(.95*len(distances))-1]), round(max(distances)))


def study_dispatch(pump_ticks, draw, expected_cost):
    """Test the recurring five-station duty cycle after the first charcoal batch, with free outlets."""
    credit = peak = 0
    period, cycles = 580, 100
    assert pump_ticks <= period
    for _ in range(cycles):
        # Earmark 25 mB for heat. Keep the current cycle's gas unavailable until the next.
        gas = CUTS["gas"] - 25
        used = 0
        for tick in range(period):
            demand = 152
            if tick < pump_ticks:
                demand += draw
            if tick < 300:
                demand += 48 + 4
            if tick < 140:
                demand += 16
            peak = max(peak, demand)
            assert demand <= 256
            if credit < demand:
                assert gas > 0
                gas -= 1
                credit += 512
            credit -= demand
            used += demand
        assert used == 152 * period + expected_cost
        # Transfer unspent whole mB into independent storage. Only fractionally paid FE carries over.
    print("100 cycles at 152 FE/t, peak", peak, "FE/t, headroom per batch", 225 * 512 - used, "FE")


def independent_manifest():
    """Two hand-carried barrels from one standard site in a built III-C4 yard. No station fuels."""
    stock = Counter(crude_oil=2000)
    fe = 2 * 250 * 20
    for order in ("separate", "dress", "tower", "blend", "rigid",
                  "separate", "dress", "tower", "blend", "resilient", "road", "materials"):
        folder = "tower_yard" if order in ("tower", "road", "materials") else "gas_house"
        job = json.loads((RECIPES / folder / (order + ".json")).read_bytes())
        if order == "tower":
            stock["industrial_gas"] -= 25
        for part in job["ports"]:
            stock[part["grade"]] += part["delta"]
        if order in ("rigid", "resilient"):
            stock["polymer" if order == "rigid" else "synthetic_rubber"] += 2
        assert min(stock.values()) >= 0, (order, stock)
        fe += job["energy"]
    ore = json.loads((RECIPES / "aluminum_stock.json").read_bytes())
    assert ore["ingredient"]["item"] == "exora:bauxite" and ore["result"]["id"] == "exora:aluminum_stock"
    stock["aluminum_stock"] = 2 * ore["result"].get("count", 1)
    assert +stock == Counter(polymer=2, synthetic_rubber=2, aluminum_stock=2, motor_fuel=300,
                             petrochemical_feedstock=300, industrial_gas=250, field_oil=500, still_bottoms=400)
    assert fe == 39760
    print("Independent IV manifest from III-C4", +stock, fe, "FE plus two manual samples and furnace fuel")


def check():
    kit = Counter(geological_scanner=1, pumpjack=1, works_section=22, heater_box=1, field_still=1, service_can=1)
    raw, costs = stock_cost(kit)
    assert costs.total() == 104_160, (raw, costs)
    order = json.loads((RECIPES / "raw_field_oil.json").read_bytes())
    assert (order["crude_oil"], order["field_oil"], order["still_bottoms"]) == (1000, 400, 600)
    assert [ceil(1000 / rate) * fe + order["energy"] for rate, fe in GRADES] == [13760, 10760, 9768]
    print("First oil", raw, costs, costs.total(), "FE")
    # One craft of each A5 device. Handling remains optional for the dry bootstrap.
    line = Counter(belt_conveyor=6, filter_gate=2, buffer_crate=2, industrial_controller=1)
    _, line_fees = stock_cost(line)
    _, combined = stock_cost(kit + line)
    assert line_fees.total() == 77_920 and combined.total() == 182_080, (line_fees, combined)
    print("Optional handling", line_fees.total(), "FE, with First Oil", combined.total(), "FE")
    expansion = kit + Counter(field_engine=1, grease_mill=1, journal_bearing=5,
                              line_pipe=96, storage_tank=1, transfer_station=1)
    supplies, power = stock_cost(expansion)
    assert supplies["bearing_grease"] == 6 and power.total() == 193_920, (supplies, power)
    print("Gathering lines including first oil", supplies, power.total(), "FE")
    gas = expansion + Counter(works_section=23, separator=1, gas_dresser=1, gas_engine=1,
                              blend_drum=1, materials_processor=1)
    gas["journal_bearing"] = 1  # spare after the seven installations
    stock, fees = stock_cost(gas)
    print("Gas house including gathering lines", stock, fees.total(), "FE")
    assert stock["bearing_grease"] == 8 and fees.total() == 340_640, (stock, fees)
    tower = gas + Counter(works_section=45, heater_box=1, tray_bundle=2, fractionating_tower=1)
    stock, fees = stock_cost(tower)
    print("Tower including gas house", stock, fees.total(), "FE")
    assert [stock[name] for name in ("iron_ingot", "iron_nugget", "copper_ingot", "workshop_hammer",
                                     "polymer", "synthetic_rubber")] == [149, 59, 24, 31, 4, 2], stock
    assert fees.total() == 407_840, fees
    # The same tower via blanks spends one extra hammer use per plate, with no other change.
    blanks, blank_fees = stock_cost(tower, direct_ingots=False)
    assert blanks["workshop_hammer"] == 156 and blanks == stock + Counter(workshop_hammer=125), blanks
    assert blank_fees == fees, (blank_fees, fees)
    additions = Counter(works_section=44, bulk_head=1, residue_converter=1, station_diesel=1, load_governor=1)
    stock, fees = stock_cost(additions)
    assert stock["conversion_liner"] == 5 and stock["carbon_insert"] == 0, stock
    print("Conversion pair including governor and drum fitting", stock, fees.total(), "FE")
    district = Counter(works_section=62, gas_turbine_hall=1, turbine_rotor=1, reserve_relay=1)
    stock, fees = stock_cost(district)
    assert stock["carbon_insert"] == 2 and stock["bearing_grease"] == 2 and stock["polymer"] == 2, stock
    assert fees.total() == 134_560, fees
    print("Turbine, fittings and reserve relay", stock, fees.total(), "FE")
    independent_manifest()
    shop = Counter(furnace_controller=1, fuel_hatch=1, refractory_casing=9, item_port=1,
                   power_lathe=1, assembly_bench=1, steel_frame=1, linear_actuator=1)
    _, shop_costs = stock_cost(shop, direct_ingots=False)
    assert shop_costs.total() == 46_400, shop_costs
    print("Hand-fed III-A shop from blanks", shop_costs.total(), "FE")


def compare_study():
    print("Historical four-cut model only. Do not use these figures for installed recipes.")
    study_bootstrap()
    study_distances()
    assert sum(CUTS.values()) == 1000
    for name, bill, expected in [("First batch", FIRST, 95_200),
                                 ("Working line", WORKS, 129_120)]:
        raw, costs = stock_cost(bill, direct_ingots=False)
        assert costs.total() == expected, f"{name} component costs changed. Recheck the construction budget."
        print(name, raw, costs, costs.total(), "FE")
    investment = costs.total()
    gas = CUTS["gas"] - 25
    fuel = CUTS["motor"]
    process = 3 * 40 * 16 + 20 * 16
    for rate, draw in GRADES:
        ticks = ceil(1000 / rate)
        startup = ticks * draw + 300 * 48
        assert startup <= 24_000 and draw <= 24
        cost = startup + 300 * 4 + process
        study_dispatch(ticks, draw, cost)
        net = gas * 512 - cost
        assert net > 0
        gas_period = max(ticks, 300, 2 * gas)
        mixed_period = max(ticks, 300, 2 * (gas + fuel))
        print(rate, "mB/t", startup, "first FE", cost, "total FE", net, "gas net",
              "gas-only average", round(net / gas_period, 2),
              "dual-fuel average", round((net + fuel * 384) / mixed_period, 2),
              "FE payback batches", ceil(investment / net))
    print("First cuts reachable. Five invalid startup dependencies rejected.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--compare-study", action="store_true",
                        help="also replay the unshipped four-cut model for comparison")
    args = parser.parse_args()
    check()
    if args.compare_study:
        compare_study()
