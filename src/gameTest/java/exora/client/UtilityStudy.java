package exora.client;

import static exora.client.ElectricalStudy.use;
import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static exora.client.FoundationStudy.pose;

import exora.core.Exora;
import exora.energy.BatteryBankEntity;
import exora.energy.ElectricalBlocks;
import exora.energy.FuseBoxEntity;
import exora.energy.UtilityBlocks;
import exora.energy.client.StockScreen;
import exora.energy.client.UtilityScreen;
import exora.equipment.ElectricalEquipment;
import exora.materials.ElectricalMaterials;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

/** Disposable camera rig. Reopen with the optional mods to verify the saved trip and recover. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class UtilityStudy {
    private static final String MODE = System.getProperty("exora.utility");
    private static final Path RECEIPT = Path.of("studies", "utility");
    private static final BlockPos BANK = new BlockPos(-2, 100, 0);
    private static final BlockPos CUT = BANK.east(), FUSE = CUT.east(), DOCK = FUSE.east().south();
    private static final BlockPos FROM = BANK.south(4), START = FROM.east(), LINK = START.east();
    private static final BlockPos END = LINK.east(), TO = END.east(), READER = FROM.south();
    private static boolean started;
    private static int tick;

    private static void face(ServerLevel level, BlockPos pos, Block block, Direction direction) {
        level.setBlockAndUpdate(pos, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, direction));
    }

    private static void bank(ServerLevel level, BlockPos pos, int stored) {
        face(level, pos, UtilityBlocks.BANK.get(), Direction.SOUTH);
        var bank = (BatteryBankEntity) level.getBlockEntity(pos);
        var saved = bank.saveWithoutMetadata(level.registryAccess());
        saved.putInt("Energy", stored);
        bank.loadWithComponents(saved, level.registryAccess());
        bank.setChanged();
    }

    private static FuseBoxEntity fuse(ServerLevel level) { return (FuseBoxEntity) level.getBlockEntity(FUSE); }
    private static Container chest(ServerLevel level, BlockPos pos) { return (Container) level.getBlockEntity(pos); }

    private static void fit(ServerPlayer player) {
        fuse(player.serverLevel()).createMenu(1, player.getInventory(), player)
                .getSlot(0).set(ElectricalMaterials.FUSE_CARTRIDGE.toStack());
    }

    private static void prepare(ServerPlayer player) {
        FoundationStudy.courtyard(player);
        var level = player.serverLevel();
        for (var pos : BlockPos.betweenClosed(BANK, TO.south())) level.removeBlock(pos, false);
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(LINK).inflate(9)).forEach(net.minecraft.world.entity.Entity::discard);
        player.getInventory().clearContent();
        int i = 9;
        for (var item : java.util.List.of(ElectricalEquipment.BATTERY_CELL.toStack(),
                ElectricalEquipment.PORTABLE_BATTERY.toStack(), ElectricalEquipment.FIELD_METER.toStack(),
                ElectricalMaterials.FUSE_CARTRIDGE.toStack(), UtilityBlocks.CLIP.toStack(),
                UtilityBlocks.LINK.toStack(), UtilityBlocks.READER.toStack()))
            player.getInventory().setItem(i++, item);
        bank(level, BANK, 24600);
        ((BatteryBankEntity) level.getBlockEntity(BANK)).control(1);
        face(level, CUT, UtilityBlocks.SWITCH.get(), Direction.SOUTH);
        face(level, FUSE, UtilityBlocks.FUSE_BOX.get(), Direction.SOUTH);
        face(level, DOCK, UtilityBlocks.DOCK.get(), Direction.SOUTH);
        level.setBlockAndUpdate(DOCK.north(), ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        var pack = ElectricalEquipment.PORTABLE_BATTERY.toStack();
        pack.set(ElectricalEquipment.CHARGE.get(), 4132);
        level.getCapability(Capabilities.ItemHandler.BLOCK, DOCK, Direction.UP).insertItem(0, pack, false);
        fit(player);
        for (int n = 0; n < 3; n++) fuse(level).control(0);
    }

    private static void route(ServerPlayer player) {
        var level = player.serverLevel();
        for (var pos : java.util.List.of(FROM, TO)) face(level, pos, Blocks.CHEST, Direction.SOUTH);
        face(level, START, UtilityBlocks.CLIP.get(), Direction.EAST);
        face(level, END, UtilityBlocks.CLIP.get(), Direction.WEST);
        face(level, READER, UtilityBlocks.READER.get(), Direction.SOUTH);
        level.setBlockAndUpdate(LINK, UtilityBlocks.LINK.get().defaultBlockState()
                .setValue(BlockStateProperties.WEST, true).setValue(BlockStateProperties.EAST, true));
        bank(level, FROM.below(), 800);
        level.setBlockAndUpdate(START.below(), ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        var chest = chest(level, FROM);
        chest.setItem(0, ElectricalMaterials.COPPER_WIRE.toStack(48));
        chest.setItem(1, ElectricalMaterials.FORMED_CASE.toStack(8));
        chest.setItem(2, ElectricalMaterials.BASIC_CIRCUIT.toStack(4));
        chest.setItem(3, new ItemStack(Items.REDSTONE, 20));
        chest.setItem(4, ElectricalMaterials.CERAMIC_INSULATOR.toStack(12));
        player.getInventory().setItem(0, ElectricalMaterials.COPPER_WIRE.toStack());
        use(player, START);
        use(player, END);
        player.getInventory().setItem(0, ItemStack.EMPTY);
    }

    private static String balance(ServerLevel level) {
        var bank = (BatteryBankEntity) level.getBlockEntity(BANK);
        int pack = level.getCapability(Capabilities.EnergyStorage.BLOCK, DOCK, Direction.NORTH).getEnergyStored();
        var from = chest(level, FROM).getItem(0);
        var to = chest(level, TO).getItem(0);
        if (!fuse(level).tripped() || pack <= 4132 || bank.stored() + pack != 28732
                || from.getCount() + to.getCount() != 48 || !to.is(ElectricalMaterials.COPPER_WIRE))
            throw new AssertionError("Unexpected island balance " + pack + " " + from + " " + to);
        return bank.stored() + "/" + pack + "/" + from.getCount() + "/" + to.getCount();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        boolean restore = MODE.equals("restore");
        if (!started) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            if (!restore && !MODE.equals("capture")) throw new IllegalArgumentException(MODE);
            started = true;
            ElectricalStudy.open(mc, "utility", "Electrical-C");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null || mc.getOverlay() != null
                || tick == 0 && mc.screen != null) return;
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        if (player == null) return;
        var level = server.overworld();
        tick++;
        if (tick == 1) {
            if (restore) {
                var actual = server.submit(() -> balance(level)).join();
                if (!Files.readString(RECEIPT).equals(actual)) throw new AssertionError("Restart " + actual);
                System.out.println("UTILITY restored " + actual);
            }
            server.submit(() -> {
                if (!restore) prepare(player);
                pose(player, .15, 100.68, 4.03, 180, 26);
            }).join();
        }
        if (tick == 42) {
            capture(restore ? "tripped" : "isolated");
            server.submit(() -> {
                if (!restore) use(player, CUT);
                else {
                    fit(player);
                    fuse(level).control(0);
                    if (!fuse(level).control(2)) throw new AssertionError("Failed reset");
                }
            }).join();
        }
        if (tick == 44 && !restore) capture("blade");
        if (tick == 54) capture(restore ? "restored" : "live");
        if (tick == 62 && restore) server.submit(() -> pose(player, .5, 100, 2.4, 180, 23)).join();
        if (tick == 72) {
            mc.options.hideGui = false;
            mc.getToasts().clear();
            server.submit(() -> use(player, FUSE)).join();
        }
        if (tick == 87) {
            if (!(mc.screen instanceof UtilityScreen)) throw new AssertionError("Fuse panel");
            capture(restore ? "reset" : "trip");
            mc.player.closeContainer();
            server.submit(() -> pose(player, -1.5, 100, 2.7, 180, 22)).join();
        }
        if (tick == 96) server.submit(() -> use(player, BANK)).join();
        if (tick == 110) {
            capture(restore ? "bank-live" : "bank");
            ((UtilityScreen) mc.screen).keyPressed(GLFW.GLFW_KEY_P, 0, 0);
        }
        if (tick == 118) {
            capture("ports");
            mc.player.closeContainer();
            server.submit(() -> pose(player, 2.65, 100.08, 3.13, 145, 31)).join();
            mc.options.hideGui = true;
        }
        if (tick == 133) {
            capture(restore ? "charging" : "cradle");
            mc.options.hideGui = false;
            server.submit(() -> use(player, DOCK)).join();
        }
        if (tick == 145) {
            capture(restore ? "dock-live" : "dock");
            mc.player.closeContainer();
            mc.options.hideGui = true;
            server.submit(() -> {
                pose(player, .5, 100.3, 6.5, 180, 27);
                if (!restore) route(player);
                else level.setBlockAndUpdate(LINK, UtilityBlocks.LINK.get().defaultBlockState()
                        .setValue(BlockStateProperties.WEST, true).setValue(BlockStateProperties.EAST, true));
            }).join();
        }
        if (tick == 150 && !restore) server.submit(() -> {
            var source = (exora.energy.LocalStockEntity) level.getBlockEntity(START);
            var menu = source.createMenu(2, player.getInventory(), player);
            for (int i = 0; i < 3; i++) menu.clickMenuButton(player, menu.action(0));
            for (int i = 0; i < 5; i++) menu.clickMenuButton(player, menu.action(1));
        }).join();
        if (tick == 151) server.submit(() -> pose(player, .5, 100.76, 8.68, 180, 24)).join();
        if (tick == 172) {
            capture(restore ? "rejoined" : "links");
            mc.options.hideGui = false;
            server.submit(() -> use(player, START)).join();
        }
        if (tick == 187) {
            if (!(mc.screen instanceof StockScreen)) throw new AssertionError("Source clip");
            capture(restore ? "resumed" : "filter");
            mc.player.closeContainer();
            server.submit(() -> pose(player, -1.5, 100, 7.5, 180, 25)).join();
        }
        if (tick == 196) server.submit(() -> use(player, READER)).join();
        if (tick == 209) {
            capture("reader");
            mc.player.closeContainer();
            if (!restore) server.submit(() -> level.removeBlock(LINK, false)).join();
        }
        if (tick == 218) {
            if (!restore) {
                var saved = server.submit(() -> balance(level)).join();
                Files.writeString(RECEIPT, saved);
                System.out.println("UTILITY saved " + saved);
                finish();
                return;
            }
            int before = Integer.parseInt(Files.readString(RECEIPT).split("/")[3]);
            server.submit(() -> {
                if (fuse(level).tripped() || chest(level, TO).getItem(0).getCount() <= before)
                    throw new AssertionError("No recovery");
                System.out.println("UTILITY rejoined " + chest(level, TO).getItem(0));
            }).join();
        }
        if (restore && tick >= 223) {
            int spread = (tick - 223) / 20, step = (tick - 223) % 20;
            if (step == 0) {
                String entry = switch (spread) {
                    case 0 -> "electrical_local_storage";
                    case 1 -> "electrical_branch_service";
                    default -> "electrical_local_links";
                };
                try {
                    var api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
                    api.getClass().getMethod("openBookEntry", ResourceLocation.class, ResourceLocation.class, int.class)
                            .invoke(api, ResourceLocation.parse("exora:guidebook"), ResourceLocation.parse("exora:" + entry),
                                    new int[]{6, 4, 0, 2, 4}[spread]);
                } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
            }
            if (step == 14) {
                if (mc.screen == null || !mc.screen.getClass().getName().contains("GuiBookEntry"))
                    throw new AssertionError("Missing book entry");
                capture("guide-" + spread);
                mc.setScreen(null);
                if (spread == 4) finish();
            }
        }
    }
}
