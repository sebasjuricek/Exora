package exora.equipment;

import exora.energy.LocalPowerGrid;
import exora.energy.UtilityBlocks;
import exora.energy.WorkLightMarker;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class RechargeableItem extends Item {
    public enum Kind {
        CELL(4_000, 16, 0), PACK(8_000, 16, 0), LIGHT(4_000, 0, 200), METER(4_000, 0, 20);

        final int capacity;
        final int output;
        final int useCost;
        Kind(int capacity, int output, int useCost) {
            this.capacity = capacity;
            this.output = output;
            this.useCost = useCost;
        }
    }

    private final Kind kind;
    RechargeableItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public int charge(ItemStack stack) {
        return Math.clamp(stack.getOrDefault(ElectricalEquipment.CHARGE.get(), 0), 0, kind.capacity);
    }
    public int capacity() { return kind.capacity; }

    IEnergyStorage energy(ItemStack stack) {
        return new IEnergyStorage() {
            @Override public int receiveEnergy(int amount, boolean simulate) {
                int stored = charge(stack);
                int moved = stack.getCount() == 1 ? Math.clamp(amount, 0, kind.capacity - stored) : 0;
                if (!simulate && moved > 0) stack.set(ElectricalEquipment.CHARGE.get(), stored + moved);
                return moved;
            }
            @Override public int extractEnergy(int amount, boolean simulate) {
                int stored = charge(stack);
                int moved = stack.getCount() == 1 ? Math.clamp(amount, 0, Math.min(stored, kind.output)) : 0;
                if (!simulate && moved > 0) stack.set(ElectricalEquipment.CHARGE.get(), stored - moved);
                return moved;
            }
            @Override public int getEnergyStored() { return charge(stack); }
            @Override public int getMaxEnergyStored() { return kind.capacity; }
            @Override public boolean canExtract() { return kind.output > 0; }
            @Override public boolean canReceive() { return true; }
        };
    }

    @Override public boolean isBarVisible(ItemStack stack) { return charge(stack) < kind.capacity; }
    @Override public int getBarWidth(ItemStack stack) { return Math.round(13F * charge(stack) / kind.capacity); }
    @Override public int getBarColor(ItemStack stack) { return charge(stack) > kind.capacity / 4 ? 0x89c78a : 0xe0a155; }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("utility.exora.item.charge", charge(stack), kind.capacity).withStyle(ChatFormatting.GOLD));
        if (kind.useCost > 0) lines.add(Component.translatable("utility.exora.item.cost", kind.useCost).withStyle(ChatFormatting.GRAY));
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        if (kind.useCost == 0 || context.getPlayer() == null || context.getPlayer().isSpectator()) return InteractionResult.PASS;
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (!server.isLoaded(pos) || !server.mayInteract(player, pos)) return InteractionResult.FAIL;
        Component readout = kind == Kind.METER ? LocalPowerGrid.inspect(server, pos, context.getClickedFace()) : null;
        if (kind == Kind.METER && readout == null) return failure(player, "utility.exora.item.no_terminal");
        ItemStack stack = context.getItemInHand();
        int stored = charge(stack);
        if (stored < kind.useCost) return failure(player, "utility.exora.item.empty");

        if (kind == Kind.LIGHT) {
            BlockPos target = pos.relative(context.getClickedFace());
            if (!server.isLoaded(target) || !server.isInWorldBounds(target) || !server.mayInteract(player, target)
                    || !player.mayUseItemAt(target, context.getClickedFace(), stack) || !server.getBlockState(target).isAir()
                    || !server.setBlockAndUpdate(target, UtilityBlocks.WORK_LIGHT_MARKER.get().defaultBlockState()
                            .setValue(WorkLightMarker.FACE, context.getClickedFace()))) {
                return failure(player, "utility.exora.item.no_space");
            }
            if (server.getBlockEntity(target) instanceof WorkLightMarker.Expiry beacon) beacon.start(server);
            readout = Component.translatable("utility.exora.item.light_set");
        }
        stack.set(ElectricalEquipment.CHARGE.get(), stored - kind.useCost);
        player.displayClientMessage(readout, true);
        server.playSound(null, pos, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 0.25F, kind == Kind.LIGHT ? 0.95F : 1.35F);
        return InteractionResult.CONSUME;
    }

    private static InteractionResult failure(Player player, String key) {
        player.displayClientMessage(Component.translatable(key), true);
        return InteractionResult.FAIL;
    }
}
