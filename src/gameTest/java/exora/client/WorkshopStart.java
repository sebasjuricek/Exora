package exora.client;

import static exora.equipment.WorkshopEquipment.WORKSHOP_HAMMER;
import static exora.materials.WorkshopMaterials.*;
import static net.minecraft.world.item.Items.*;

import exora.industry.MechanicalPressEntity;
import exora.industry.WorkshopMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Start from counted smelted supplies. Drive actual result slots, block items and direct loading in survival. */
final class WorkshopStart {
    private final ServerPlayer player;
    private final BlockPos frame;
    private final BlockPos table;

    WorkshopStart(ServerPlayer player, BlockPos frame) {
        this.player = player;
        this.frame = frame;
        this.table = frame.east();
    }

    void prepare() {
        var level = player.serverLevel();
        FoundationStudy.courtyard(player);
        level.setBlockAndUpdate(frame.south(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(frame, Blocks.AIR.defaultBlockState());
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(frame).inflate(5))
                .forEach(net.minecraft.world.entity.Entity::discard);
        level.setBlockAndUpdate(table, Blocks.CRAFTING_TABLE.defaultBlockState());
        player.setGameMode(GameType.SURVIVAL);
        player.teleportTo(level, .5, 100, 3.4, 180, 24);
        var inv = player.getInventory();
        inv.clearContent();
        inv.setItem(9, new ItemStack(IRON_INGOT, 5));
        inv.setItem(10, new ItemStack(COPPER_INGOT));
        inv.setItem(11, new ItemStack(OAK_PLANKS, 2));
        inv.setItem(12, new ItemStack(STICK, 4));
        inv.setItem(13, new ItemStack(COBBLESTONE, 5));
    }

    void install() {
        craft(IRON_NUGGET, IRON_INGOT);
        craft(WORKSHOP_HAMMER, IRON_INGOT, STICK, IRON_INGOT, null, STICK);
        craft(WorkshopMachines.MECHANICAL_PRESS, COBBLESTONE, IRON_INGOT, COBBLESTONE, OAK_PLANKS,
                IRON_NUGGET, OAK_PLANKS, COBBLESTONE, COBBLESTONE, COBBLESTONE);
        craft(WorkshopMachines.HAND_CRANK, COPPER_INGOT, STICK, null, IRON_NUGGET);
        craft(IRON_METAL_BLANK, WORKSHOP_HAMMER, IRON_INGOT);
        use(WorkshopMachines.MECHANICAL_PRESS, frame.below(), Direction.UP);
        use(IRON_METAL_BLANK, frame, Direction.SOUTH);
        use(WorkshopMachines.HAND_CRANK, frame, Direction.SOUTH);
    }

    void finish() {
        var press = (MechanicalPressEntity) player.serverLevel().getBlockEntity(frame);
        put(press.removeItem(1, 1));
        craft(WORKSHOP_SHAFT_ASSEMBLY, IRON_PRESSED_PLATE, STICK, IRON_NUGGET);
        var inv = player.getInventory();
        if (inv.countItem(WORKSHOP_SHAFT_ASSEMBLY.get()) != 1 || inv.countItem(IRON_NUGGET) != 6
                || take(WORKSHOP_HAMMER).getDamageValue() != 1 || !press.isEmpty())
            throw new AssertionError("First shaft accounting");
        System.out.println("WORKSHOP survival placement, first iron plate and shaft passed");
        player.serverLevel().setBlockAndUpdate(table, Blocks.AIR.defaultBlockState());
    }

    private void use(ItemLike item, BlockPos pos, Direction face) {
        var held = take(item);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos).relative(face, .5), face, pos, false);
        player.gameMode.useItemOn(player, player.serverLevel(), held, InteractionHand.MAIN_HAND, hit);
        if (!player.getMainHandItem().isEmpty()) throw new AssertionError("Unused " + item);
    }

    private ItemStack take(ItemLike item) {
        var inv = player.getInventory();
        for (int i=0; i<36; i++) {
            if (inv.getItem(i).is(item.asItem())) return inv.removeItem(i, 1);
        }
        throw new AssertionError("Missing " + item);
    }

    private void put(ItemStack stack) {
        if (stack.isEmpty()) throw new AssertionError("Missing product");
        var inv = player.getInventory();
        for (int i=9; i<36; i++) {
            if (!inv.getItem(i).isEmpty()) continue;
            inv.setItem(i, stack);
            return;
        }
        throw new AssertionError("No room for " + stack);
    }

    private void craft(ItemLike product, ItemLike... grid) {
        var menu = new CraftingMenu(95, player.getInventory(), ContainerLevelAccess.create(player.serverLevel(), table));
        for (int i=0; i<grid.length; i++) if (grid[i] != null) menu.getSlot(i+1).set(take(grid[i]));
        menu.clicked(0, 0, ClickType.PICKUP, player);
        if (!menu.getCarried().is(product.asItem())) throw new AssertionError("Expected " + product);
        put(menu.getCarried());
        menu.setCarried(ItemStack.EMPTY);
        for (int i=1; i<=9; i++) if (menu.getSlot(i).hasItem()) put(menu.getSlot(i).remove(64));
    }
}
