package exora.equipment;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * The field diagnostic. Point it at any block with an electrical port and read the reserve, the
 * limit and whether the port offers or accepts charge.
 */
public class FieldMeterItem extends Item {
    public FieldMeterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        IEnergyStorage storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos,
                context.getClickedFace());
        if (storage == null) {
            player.displayClientMessage(Component.translatable("meter.exora.no_port"), true);
            return InteractionResult.SUCCESS;
        }
        player.displayClientMessage(Component.translatable("meter.exora.reading",
                level.getBlockState(pos).getBlock().getName(),
                context.getClickedFace().getName(),
                storage.getEnergyStored(), storage.getMaxEnergyStored(),
                storage.canExtract() ? Component.translatable("meter.exora.out")
                        : Component.translatable("meter.exora.no_out"),
                storage.canReceive() ? Component.translatable("meter.exora.in")
                        : Component.translatable("meter.exora.no_in")), false);
        return InteractionResult.SUCCESS;
    }
}
