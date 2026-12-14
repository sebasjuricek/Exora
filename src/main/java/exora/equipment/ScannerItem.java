package exora.equipment;

import exora.worlds.Reserves;
import exora.worlds.Reserves.Site;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionResult;

public final class ScannerItem extends Item {
    ScannerItem() { super(new Item.Properties().stacksTo(1).component(ElectricalEquipment.CHARGE.get(), 0)); }

    public static CompoundTag data(ItemStack s) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
    public static int charge(ItemStack s) { return s.getOrDefault(ElectricalEquipment.CHARGE.get(), 0); }
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }
    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(charge(stack) * 13 / 4000f);
    }
    @Override
    public int getBarColor(ItemStack stack) {
        return 0xe27532;
    }

    private static Component mode(int m) { return Component.translatable("survey.exora.mode." + m); }
    private static Component grade(int g) { return Component.translatable("survey.exora.grade." + g); }
    public static int bearing(BlockPos from, Site site) {
        return Math.floorMod(
                (int) Math.round(4 * Math.atan2(site.x() - from.getX(), from.getZ() - site.z()) / Math.PI), 8);
    }
    public static Component pin(Site s) {
        return Component.translatable("survey.exora.pin", s.key().id(), s.x(), s.z(), grade(s.grade()));
    }
    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        var n = data(s);
        lines.add(Component.translatable("survey.exora.charge", charge(s), mode(n.getInt("mode"))));
        if (n.contains("reading"))
            lines.add(Component.literal(n.getString("band") + " ").append(grade(n.getInt("grade"))));
        if (n.contains("pin")) lines.add(pin(Site.read(n.getCompound("pin"))));
        lines.add(Component.translatable("survey.exora.help"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (world instanceof ServerLevel level && !player.isSpectator()) {
            var n = data(stack);
            int m = n.getInt("mode");
            if (player.isShiftKeyDown()) {
                m = (m + 1) % 5;
                n.putInt("mode", m);
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(n));
                player.displayClientMessage(mode(m), true);
            } else if (!player.getCooldowns().isOnCooldown(this)) {
                scan(level, player, stack, n, m);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, world.isClientSide);
    }

    private void scan(ServerLevel level, Player player, ItemStack stack, CompoundTag n, int mode) {
        var data = Reserves.of(level);
        var pos = player.blockPosition();
        if (!data.enabled(level, mode >= 3) || charge(stack) < 40) {
            player.displayClientMessage(Component.translatable("survey.exora.offline"), true);
            return;
        }
        var choices = data.survey(level, pos, mode >= 3);
        int index = 0;
        if (mode == 2) {
            var key = Site.read(n.getCompound("pin")).key();
            choices.removeIf(s -> !n.contains("pin") || key.mineral() || !s.key().equals(key.pair()));
        } else if (mode == 1 || mode == 4) {
            index = 1;
            for (int i = 0; i < choices.size(); i++)
                if (choices.get(i).key().id().equals(n.getString("last"))) index = (i + 1) % choices.size();
        }
        player.getCooldowns().addCooldown(this, 20);
        if (index >= choices.size()) {
            player.displayClientMessage(Component.translatable("survey.exora.none"), true);
            return;
        }
        Site s = choices.get(index);
        int distance = (int) Math.ceil(s.distance(pos));
        int bearing = bearing(pos, s);
        String band = new String[] {"N", "NE", "E", "SE", "S", "SW", "W", "NW"}[bearing] + " "
                + (distance <= 48                 ? "0–48"
                                : distance <= 128 ? "49–128"
                                : distance <= 256 ? "129–256"
                                : distance <= 400 ? "257–400"
                                                  : "401–608");
        boolean pinned = distance <= 48;
        if (pinned) n.put("pin", data.remember(s).tag());
        n.putString("last", s.key().id());
        n.putInt("previous", n.getInt("reading"));
        n.putLong("scanned", level.getGameTime());
        n.putInt("reading", bearing);
        n.putInt("grade", s.grade());
        n.putString("band", band);
        n.putBoolean("sight", pinned);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(n));
        stack.set(ElectricalEquipment.CHARGE.get(), charge(stack) - 40);
        var result = Component.literal(band + " · ").append(pinned ? pin(s) : grade(s.grade()));
        player.displayClientMessage(result.append(" · " + charge(stack) + " FE"), true);
        if (pinned) player.displayClientMessage(pin(s), false);
        level.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.PLAYERS, .6f, 1.35f);
        if (pinned) level.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_OFF, SoundSource.PLAYERS, .5f, 1.85f);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (player.isShiftKeyDown() && data(context.getItemInHand()).getCompound("pin").getBoolean("mineral")) {
            if (context.getLevel() instanceof ServerLevel level
                    && !sample(level, player, context.getItemInHand(), context.getClickedPos()))
                player.displayClientMessage(Component.translatable("survey.exora.sample"), true);
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        return use(context.getLevel(), player, context.getHand()).getResult();
    }

    static boolean sample(ServerLevel level, Player player, ItemStack scanner, BlockPos target) {
        var reserves = Reserves.of(level);
        var pin = Site.read(data(scanner).getCompound("pin"));
        var site = reserves.known(pin.key());
        if (!reserves.enabled(level, true) || site == null || !site.key().mineral() || site.distance(target) != 0
                || !level.hasChunkAt(target) || !player.canInteractWithBlock(target, 0) || player.isSpectator()
                || !level.mayInteract(player, target) || !player.mayBuild() || charge(scanner) < 160)
            return false;
        var inventory = player.getInventory();
        int slot = inventory.findSlotMatchingItem(new ItemStack(SurveyKit.CANISTER.get()));
        ItemStack hammer = ItemStack.EMPTY;
        for (int i = 0; i < inventory.getContainerSize(); i++)
            if (inventory.getItem(i).is(WorkshopEquipment.WORKSHOP_HAMMER.get())) {
                hammer = inventory.getItem(i);
                break;
            }
        if (slot < 0 || hammer.isEmpty() || !reserves.sample(site, level.getGameTime())) return false;
        inventory.setItem(slot, new ItemStack(SurveyKit.SAMPLE.get()));
        if (hammer.getDamageValue() + 1 >= hammer.getMaxDamage())
            hammer.shrink(1);
        else
            hammer.setDamageValue(hammer.getDamageValue() + 1);
        scanner.set(ElectricalEquipment.CHARGE.get(), charge(scanner) - 160);
        level.playSound(null, target, SoundEvents.ANVIL_USE, SoundSource.PLAYERS, .4f, 1.55f);
        return true;
    }
}
