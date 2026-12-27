package exora.industry;

import static exora.equipment.ConstructionSetter.*;
import static exora.industry.FurnacePlan.Fault.*;

import exora.equipment.ElectricalEquipment;
import exora.industry.FurnacePlan.Fault;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.EventHooks;

/** One synchronous cell. The server owns shape, order, materials, price and commit. */
final class ConstructionWork {
    private static Fault check(ServerPlayer player, FurnacePlan plan, int layer, int id, boolean align) {
        var level = player.serverLevel();
        var target = plan.pos(id);
        if (!player.isAlive() || player.isSpectator() || !player.mayBuild() || player.isUsingItem()
                || player.containerMenu != player.inventoryMenu || player.getCooldowns().isOnCooldown(ElectricalEquipment.SETTER.get()))
            return STOP;
        if (!player.canInteractWithBlock(target, 0)) return REACH;
        if (level.captureBlockSnapshots || level.restoringBlockSnapshots || !level.capturedBlockSnapshots.isEmpty()) return STOP;
        for (int i : FurnacePlan.ORDER) {
            var fault = plan.inspect(level, i);
            if (fault == UNKNOWN || fault == DENIED) return fault;
        }
        if (!level.mayInteract(player, target)) return DENIED;
        if (plan.conflicts(level) != 0) return CONFLICT;
        if (plan.next(level, layer) != id) return STALE;
        var fault = plan.inspect(level, id);
        if (align) {
            if (fault != TURN || !(plan.part(id).block() instanceof FurnacePort)
                    || !FurnacePort.disconnected(level, target, level.getBlockState(target))) return LINKED;
        } else {
            if (fault != MISSING) return fault;
            var below = target.below();
            if (!level.isInWorldBounds(below) || !level.getBlockState(below).isFaceSturdy(level, below, Direction.UP))
                return SUPPORT;
        }
        var state = plan.expected(id);
        if (!state.canSurvive(level, target) || !level.isUnobstructed(state, target, CollisionContext.empty())) return OCCUPIED;
        if (charge(player.getMainHandItem()) < (align ? ALIGN : PLACE)) return POWER;
        return READY;
    }

    static Fault apply(ServerPlayer player, FurnacePlan plan, int layer, int id, boolean align, BooleanSupplier valid) {
        var status = check(player, plan, layer, id, align);
        if (status != READY) return status;
        var level = player.serverLevel();
        var target = plan.pos(id);
        var part = plan.part(id);
        var items = player.getInventory().items;
        int slot = -1;
        if (!align) {
            for (int i = 0; i < items.size(); i++) if (part.accepts(items.get(i))) { slot = i; break; }
            if (slot < 0) return MATERIAL;
        }
        var source = align ? ItemStack.EMPTY : items.get(slot);
        int count = source.getCount();
        var hit = new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false);
        var event = CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, target, hit);
        if (event.isCanceled() || event.getUseBlock() == TriState.FALSE || event.getUseItem() == TriState.FALSE) return DENIED;
        if (!valid.getAsBoolean() || player.serverLevel() != level || check(player, plan, layer, id, align) != READY) return STALE;
        if (!align) {
            var context = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, source, hit) {
                @Override public Direction getHorizontalDirection() { return plan.front().getOpposite(); }
            };
            if (!context.canPlace() || !context.getClickedPos().equals(target)
                    || part.block().getStateForPlacement(context) != plan.expected(id)) return BLOCKED;
        }
        int index = slot;
        // Keep the exact inventory and FE in place until the permission callback returns.
        // A moved stack cancels the reservation. No refund ever goes into a different slot.
        BooleanSupplier reserved = () -> valid.getAsBoolean() && player.serverLevel() == level && player.isAlive()
                && (align || items.get(index) == source && source.getCount() == count && part.accepts(source));
        if (!reserved.getAsBoolean()) return STALE;
        var tool = player.getMainHandItem();
        return commit(level, target, plan.expected(id), player, reserved, () -> {
            if (!align) source.shrink(1);
            tool.set(ElectricalEquipment.CHARGE.get(), charge(tool) - (align ? ALIGN : PLACE));
            player.getInventory().setChanged();
        });
    }

    /** Same snapshot boundary as NeoForge item use, including the cancellable placement event for a turn. */
    private static Fault commit(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player,
                                BooleanSupplier reserved, Runnable debit) {
        level.captureBlockSnapshots = true;
        boolean placed;
        try {
            placed = level.setBlock(pos, state, Block.UPDATE_ALL);
        } finally {
            level.captureBlockSnapshots = false;
        }
        if (level.capturedBlockSnapshots.isEmpty()) return STOP;
        var snap = level.capturedBlockSnapshots.removeFirst();
        if (!placed) return STOP;
        var entity = level.getBlockEntity(pos);
        boolean denied = EventHooks.onBlockPlace(player, snap, Direction.UP);
        if (FurnacePlan.loaded(level, pos) != state || level.getBlockEntity(pos) != entity) {
            // Never overwrite a listener's edit or invoice an unrelated replacement.
            // If it kept our block but changed its state, account for the installed part once.
            var current = FurnacePlan.loaded(level, pos);
            if (reserved.getAsBoolean() && current != null && current.is(state.getBlock()) && current != snap.getState())
                debit.run();
            return STOP;
        }
        if (denied || !reserved.getAsBoolean() || !level.mayInteract(player, pos) || !player.mayBuild()
                || !player.canInteractWithBlock(pos, 0) || !level.isUnobstructed(state, pos, CollisionContext.empty())
                || snap.getState().isAir() && !level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP)) {
            level.restoringBlockSnapshots = true;
            try {
                snap.restore(snap.getFlags() | Block.UPDATE_CLIENTS);
            } finally {
                level.restoringBlockSnapshots = false;
            }
            return denied ? DENIED : STALE;
        }
        debit.run();
        state.onPlace(level, pos, snap.getState(), false);
        level.markAndNotifyBlock(pos, level.getChunkAt(pos), snap.getState(), state, snap.getFlags(), 512);
        return FurnacePlan.loaded(level, pos) == state ? READY : STOP;
    }

    private ConstructionWork() {}
}
