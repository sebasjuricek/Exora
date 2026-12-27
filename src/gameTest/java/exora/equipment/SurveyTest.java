package exora.equipment;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.worlds.*;
import exora.worlds.Reserves.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SurveyTest {
    @GameTest(template = "empty", batch = "field_units")
    public static void scannerRequiresAPaidReading(GameTestHelper h) {
        var level = h.getLevel();
        var player = EngineerEquipmentTest.technician(h);
        var scanner = SurveyKit.SCANNER.toStack();
        player.setItemInHand(InteractionHand.OFF_HAND, scanner);
        player.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(1, 1, 1))));
        var port = EngineerEquipmentTest.cell(scanner);
        port.receiveEnergy(39, false);
        scanner.use(level, player, InteractionHand.OFF_HAND);
        h.assertTrue(ScannerItem.data(scanner).isEmpty() && port.getEnergyStored() == 39, "Free bearing");
        port.receiveEnergy(1, false);
        scanner.use(level, player, InteractionHand.OFF_HAND);
        var saved = ItemStack.parse(level.registryAccess(), scanner.save(level.registryAccess())).orElseThrow();
        h.assertTrue(ScannerItem.data(saved).contains("reading") && ScannerItem.charge(saved) == 0
                && !port.canExtract() && ItemStack.matches(saved, scanner), "Paid scanner save");
        h.succeed();
    }

    @GameTest(template = "empty", batch = "field_units")
    public static void signedCellsAndIndependentPockets(GameTestHelper h) {
        var p = ReserveProfile.current();
        var grades = new HashSet<Integer>();
        int pairs = 0, primaryMax = 0, pairedMax = 0;
        for (long seed = 0; seed < 16; seed++) {
            for (int x = -4; x < 4; x += 2)
                for (int z = -4; z < 4; z += 2) {
                    var start = new BlockPos(x * 256, 0, z * 256);
                    double first = Double.MAX_VALUE, both = first;
                    for (int i = 0; i < 4; i++) {
                        var key = new Key(false, x + i % 2, z + i / 2, 0);
                        var a = Reserves.candidate(seed, key, p);
                        if (a == null) continue;
                        var b = Reserves.candidate(seed, key.pair(), p);
                        h.assertTrue(b != null && a.equals(Reserves.candidate(seed, key, p))
                                        && a.distance(new BlockPos(b.x(), 0, b.z())) == 96
                                        && key.contains(new BlockPos(b.x(), 0, b.z())),
                                "Paired field drift");
                        first = Math.min(first, a.distance(start));
                        both = Math.min(first, Math.min(both, b.distance(start)));
                        grades.add(a.grade());
                        pairs++;
                    }
                    h.assertTrue(first <= 608 && both <= first, "Guaranteed primary outside range");
                    primaryMax = Math.max(primaryMax, (int) Math.ceil(first));
                    pairedMax = Math.max(pairedMax, (int) Math.ceil(both));
                }
        }
        h.assertTrue(grades.size() == 3, "Missing grade");
        System.out.println("Exora survey 16 seeds / 256 squares: " + pairs + " pairs, worst primary " + primaryMax
                + ", paired " + pairedMax);
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "survey")
    public static void paidSurveyAndContestedSample(GameTestHelper h) {
        var level = h.getLevel();
        h.assertTrue(level.getServer() instanceof GameTestServer, "Run in the dedicated GameTest fixture");
        var data = new Reserves();
        level.getDataStorage().set("exora_reserves", data);
        var target = h.absolutePos(new BlockPos(3, 1, 3));
        var key = new Key(true, target.getX() >> 8, target.getZ() >> 8, 0);
        var mineral = data.remember(new Site(key, target.getX(), target.getZ(), 0, 1, 0, false));
        var oil = data.remember(
                new Site(new Key(false, key.x(), key.z(), 0), target.getX(), target.getZ(), 1, 1, 0, false));
        for (int i = 0; i < 2; i++) {
            var p = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "Prospector"));
            p.setPos(Vec3.atCenterOf(target));
            var kit = new ItemStack(SurveyKit.SCANNER.get());
            var battery = kit.getCapability(Capabilities.EnergyStorage.ITEM);
            h.assertTrue(battery.receiveEnergy(4100, false) == 4000, "Scanner store");
            p.setItemInHand(InteractionHand.MAIN_HAND, kit);
            var hammer = new ItemStack(WorkshopEquipment.WORKSHOP_HAMMER.get());
            hammer.setDamageValue(63);
            p.getInventory().setItem(1, hammer);
            p.getInventory().setItem(2, new ItemStack(SurveyKit.CANISTER.get()));
            var scanner = SurveyKit.SCANNER.get();
            scanner.use(level, p, InteractionHand.MAIN_HAND);
            scanner.use(level, p, InteractionHand.MAIN_HAND);
            h.assertTrue(battery.getEnergyStored() == 3960
                            && Site.read(ScannerItem.data(kit).getCompound("pin")).key().equals(oil.key()),
                    "Pin or cooldown");
            p.getCooldowns().removeCooldown(scanner);
            p.setShiftKeyDown(true);
            for (int k = 0; k < 3; k++) scanner.use(level, p, InteractionHand.MAIN_HAND);
            p.setShiftKeyDown(false);
            scanner.use(level, p, InteractionHand.MAIN_HAND);
            var snapshot = kit.copy();
            h.assertFalse(ScannerItem.sample(level, p, snapshot, target), "Detached scanner spent a claim");
            h.assertFalse(ScannerItem.sample(level, p, kit, target.east()), "Wrong column");
            var edited = ScannerItem.data(kit);
            edited.getCompound("pin").putInt("z", target.getZ() + 1);
            kit.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    net.minecraft.world.item.component.CustomData.of(edited));
            h.assertFalse(ScannerItem.sample(level, p, kit, target), "Forged column matched by cell");
            kit.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    snapshot.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA));
            p.getAbilities().mayBuild = false;
            h.assertFalse(ScannerItem.sample(level, p, kit, target), "Read-only visitor sampled");
            p.getAbilities().mayBuild = true;
            h.assertTrue(ItemStack.matches(kit, snapshot) && hammer.getDamageValue() == 63
                    && p.getInventory().countItem(SurveyKit.CANISTER.get()) == 1, "Rejected attempt took payment");
            h.assertTrue(ScannerItem.sample(level, p, kit, target) == (i == 0), "Double sampling");
            h.assertTrue(battery.getEnergyStored() == (i == 0 ? 3760 : 3920) && hammer.isEmpty() == (i == 0),
                    "Sample settlement");
            if (i == 0) {
                var sample = p.getInventory().getItem(2);
                h.assertTrue(sample.is(SurveyKit.SAMPLE.get()), "Sample canister");
                p.getInventory().selected = 2;
                for (int slot = 3; slot < 36; slot++) p.getInventory().setItem(slot, new ItemStack(Items.STICK));
                p.getInventory().setItem(1, new ItemStack(SurveyKit.BAUXITE.get(), 61));
                sample.use(level, p, InteractionHand.MAIN_HAND);
                h.assertTrue(p.getMainHandItem() == sample && p.getInventory().countItem(SurveyKit.BAUXITE.get()) == 61,
                        "Short inventory partially unpacked");
                p.getInventory().setItem(1, ItemStack.EMPTY);
                sample.use(level, p, InteractionHand.MAIN_HAND);
                // A delayed second use cannot open the shell that replaced the sealed item.
                sample.use(level, p, InteractionHand.MAIN_HAND);
                h.assertTrue(p.getMainHandItem().is(SurveyKit.CANISTER.get())
                                && p.getInventory().countItem(SurveyKit.BAUXITE.get()) == 4,
                        "Sample return");
            }
        }
        h.assertTrue(!data.sample(mineral, level.getGameTime() + 201), "Stale snapshot");
        var fresh = data.known(key);
        h.assertFalse(data.sample(fresh, level.getGameTime() + 199), "Early recovery");
        h.assertTrue(data.sample(fresh, level.getGameTime() + 200), "Late recovery");
        int loaded = level.getChunkSource().getLoadedChunksCount();
        var next = data.survey(level, target, false);
        h.assertTrue(next.size() <= 72 && next.equals(data.survey(level, target, false))
                && next.stream().allMatch(site -> site.distance(target) <= Reserves.RANGE), "Unstable or unbounded survey");
        h.assertTrue(level.getChunkSource().getLoadedChunksCount() == loaded && next.getFirst().equals(oil),
                "Survey loaded terrain");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "paired_stake")
    public static void pairedBearingAndStakeCopy(GameTestHelper h) {
        var l = h.getLevel();
        h.assertTrue(l.getServer() instanceof GameTestServer, "Dedicated fixture only");
        var data = new Reserves();
        l.getDataStorage().set("exora_reserves", data);
        var start = h.absolutePos(new BlockPos(3, 2, 3));
        int dx = (start.getX() & 255) < 128 ? 96 : -96;
        var key = new Key(false, start.getX() >> 8, start.getZ() >> 8, 0);
        var first = data.remember(new Site(key, start.getX(), start.getZ(), 1, 1, 0, false));
        var second = data.remember(new Site(key.pair(), start.getX() + dx, start.getZ(), 3, 1, 0, false));
        var p = new FakePlayer(l, new GameProfile(UUID.randomUUID(), "Surveyor"));
        p.setPos(Vec3.atCenterOf(start));
        var scanner = SurveyKit.SCANNER.get();
        var stack = new ItemStack(scanner);
        stack.getCapability(Capabilities.EnergyStorage.ITEM).receiveEnergy(4000, false);
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        scanner.use(l, p, InteractionHand.MAIN_HAND);
        p.setShiftKeyDown(true);
        for (int k = 0; k < 2; k++) scanner.use(l, p, InteractionHand.MAIN_HAND);
        p.setShiftKeyDown(false);
        p.getCooldowns().removeCooldown(scanner);
        scanner.use(l, p, InteractionHand.MAIN_HAND);
        var far = ScannerItem.data(stack);
        h.assertTrue(far.getString("last").equals(key.pair().id()) && Site.read(far.getCompound("pin")).equals(first)
                        && !far.getBoolean("sight"),
                "Distant pocket overwrote the pin");
        p.setPos(Vec3.atCenterOf(start.offset(dx, 0, 0)));
        p.getCooldowns().removeCooldown(scanner);
        scanner.use(l, p, InteractionHand.MAIN_HAND);
        h.assertTrue(Site.read(ScannerItem.data(stack).getCompound("pin")).equals(second)
                        && ScannerItem.charge(stack) == 3880,
                "Second pin or FE");
        p.setPos(Vec3.atCenterOf(start));
        var pos = start.north();
        var stake = SurveyKit.STAKE.get();
        l.setBlockAndUpdate(pos, stake.defaultBlockState());
        stake.setPlacedBy(l, pos, l.getBlockState(pos), p, new ItemStack(stake));
        var saved = l.getBlockEntity(pos).saveWithoutMetadata(l.registryAccess());
        h.assertTrue(Site.read(saved.getCompound("pin")).equals(second) && data.known(key) == first
                        && data.known(key.pair()) == second,
                "Stake changed site or lost pin");
        h.assertTrue(data.remember(new Site(key, first.x(), first.z(), 3, 99, 0, false)) == first,
                "Discovered grade changed");
        h.succeed();
    }
}
