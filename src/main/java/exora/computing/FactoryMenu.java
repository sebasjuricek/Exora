package exora.computing;

import exora.core.*;
import exora.industry.*;
import java.util.*;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class FactoryMenu extends AbstractContainerMenu {
    public static final int FEE = 8, LIMIT = FactorySite.LIMIT;
    public static final int NEXT = 500, STAGE = 501, COLLECT = 502, KEEP = 503;
    private static final int VIEW = 46, METRICS = 14;
    private final FactoryNode desk;
    private final Player player;
    private final CraftingContainer grid = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer output = new ResultContainer();
    private final SimpleContainer preview = new SimpleContainer(LIMIT + 6);
    private final SimpleContainerData data = new SimpleContainerData(METRICS + LIMIT);
    private BlockEntity selected;
    private FoundryRecipe recipe;
    private long nextPoll, lastAction = Long.MIN_VALUE;
    private int actions;

    public FactoryMenu(int id, Inventory inv) { this(id, inv, null); }

    FactoryMenu(int id, Inventory inv, FactoryNode desk) {
        super(Stations.DESK.get(), id);
        this.desk = desk;
        player = inv.player;
        addSlot(new ResultSlot(player, grid, output, 0, 213, 56));
        for (int i = 0; i < 9; i++) addSlot(new Slot(grid, i, 144 + i % 3 * 18, 38 + i / 3 * 18));
        for (int i = 0; i < 36; i++) addSlot(new Slot(inv, (i + 9) % 36, 8 + i % 9 * 18, 144 + i / 9 * 18 + (i >= 27 ? 4 : 0)));
        // Menu synchronization only. Never expose these copies to vanilla drag, swap, clone or quick move.
        for (int i = 0; i < preview.getContainerSize(); i++) addSlot(new Slot(preview, i, -10000, -10000) {
            @Override public boolean mayPickup(Player p) { return false; }
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public boolean isActive() { return false; }
        });
        addDataSlots(data);
        if (desk != null) refresh(new FactorySite(desk, player));
    }

    public int value(int i) { return data.get(i); }
    public int quantity(int i) { return data.get(METRICS + i); }
    public ItemStack sample(int i) { return preview.getItem(i); }
    public int button(int intent) { return value(0) << 10 | intent; }

    @Override public boolean stillValid(Player p) {
        return desk == null || player == p && desk.accessible(p) && desk.canUse(p) && desk.power.getEnergyStored() >= FEE;
    }

    private void advance() { data.set(0, (value(0) + 1) & 32767); }

    private void refresh(FactorySite site) {
        nextPoll = player.level().getGameTime() + 10;
        var items = site.summary();
        for (int i = 0; i < Math.max(value(1), items.size()); i++) {
            var stack = i < items.size() ? items.get(i) : ItemStack.EMPTY;
            if (!ItemStack.isSameItemSameComponents(stack, sample(i))) advance();
            preview.setItem(i, stack.copyWithCount(1));
            data.set(METRICS + i, stack.getCount());
        }
        data.set(1, items.size());
        data.set(2, desk.power.getEnergyStored());
        data.set(3, site.stores);
        data.set(4, site.machines.size());
        data.set(5, site.limited ? 1 : 0);
        if (selected == null ? !site.machines.isEmpty() : !site.machines.contains(selected)) {
            selected = site.machines.isEmpty() ? null : site.machines.getFirst();
            advance();
        }
        var current = selected instanceof FoundryEntity f ? f.requestedRecipe() : null;
        if (current != recipe) advance();
        recipe = current;
        var quote = site.quote(selected);
        data.set(6, quote.missing());
        data.set(7, selected instanceof FoundryEntity f ? f.status().ordinal()
                : selected instanceof FieldUnit field ? 100 + field.status().ordinal() : -1);
        data.set(8, site.machines.indexOf(selected) + 1);
        data.set(9, recipe == null ? 0 : recipe.energy() & 65535);
        data.set(10, recipe == null ? 0 : recipe.energy() >>> 16);
        data.set(11, desk.moved & 65535);
        data.set(12, desk.moved >>> 16);
        data.set(13, desk.status());
        preview.setItem(LIMIT, selected == null ? ItemStack.EMPTY : new ItemStack(selected.getBlockState().getBlock()));
        preview.setItem(LIMIT + 1, recipe == null ? ItemStack.EMPTY : recipe.result().copy());
        for (int i = 0; i < 4; i++)
            preview.setItem(LIMIT + 2 + i, i < quote.parts().size() ? quote.parts().get(i).copy() : ItemStack.EMPTY);
    }

    @Override public void broadcastChanges() {
        if (desk != null && player.level().getGameTime() >= nextPoll && stillValid(player)) refresh(new FactorySite(desk, player));
        super.broadcastChanges();
    }

    private boolean admit(Player p) {
        if (desk == null || !stillValid(p)) return false;
        long tick = p.level().getGameTime();
        if (lastAction != tick) { lastAction = tick; actions = 0; }
        return ++actions <= 4;
    }

    private void settle(int count, FactorySite site) {
        if (count > 0) {
            desk.bill(count);
            player.level().playSound(null, desk.getBlockPos(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, .25f, 1.4f);
        }
        advance();
        refresh(site);
        super.broadcastChanges();
    }

    @Override public boolean clickMenuButton(Player p, int id) {
        if ((id >>> 10) != value(0) || !admit(p)) return false;
        var site = new FactorySite(desk, p);
        int action = id & 1023;
        int count = 0;
        if (action == NEXT && !site.machines.isEmpty()) {
            selected = site.machines.get((site.machines.indexOf(selected) + 1) % site.machines.size());
        } else if (action == KEEP) {
            if (!desk.owns(p)) return false;
            if (desk.status() != 0) desk.toggle(null);
            else if (selected instanceof FoundryEntity f && site.machines.contains(f) && f.requestedRecipe() == recipe) desk.toggle(f);
            else Station.tell(p, "stale");
        } else if (action == STAGE || action == COLLECT) {
            if (selected == null || !site.machines.contains(selected)
                    || selected instanceof FoundryEntity f && recipe != f.requestedRecipe()) {
                Station.tell(p, "stale");
            } else if (action == STAGE) {
                count = site.stage(selected, p);
                if (count == 0) Station.tell(p, "supply");
            } else {
                count = site.collect(selected, p);
                if (count == 0) Station.tell(p, "collect");
            }
        } else if (action < LIMIT * 2 && action % LIMIT < value(1)) {
            var sample = sample(action % LIMIT);
            var held = getCarried();
            if (!held.isEmpty() && !ItemStack.isSameItemSameComponents(sample, held)) return false;
            int space = sample.getMaxStackSize() - held.getCount();
            var taken = site.take(sample, Math.min(space, action >= LIMIT ? 1 : 64));
            count = taken.getCount();
            if (count > 0) setCarried(taken.copyWithCount(held.getCount() + count));
        } else return false;
        settle(count, site);
        return true;
    }

    @Override public ItemStack quickMoveStack(Player p, int index) {
        if (index <= 0 || index >= VIEW || !admit(p)) return ItemStack.EMPTY;
        var slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(p)) return ItemStack.EMPTY;
        var site = new FactorySite(desk, p);
        int n = site.put(slot.getItem(), false);
        if (n > 0) { slot.remove(n); slot.setChanged(); }
        else Station.tell(p, "full");
        settle(n, site);
        return ItemStack.EMPTY;
    }

    @Override public void clicked(int index, int button, ClickType type, Player p) {
        if (index < VIEW && stillValid(p)) super.clicked(index, button, type, p);
    }

    @Override public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != output && slot.container != preview;
    }

    @Override public void slotsChanged(Container changed) {
        if (!(player instanceof ServerPlayer server)) return;
        var input = grid.asCraftInput();
        var level = player.level();
        var result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .filter(r -> output.setRecipeUsed(level, server, r))
                .map(r -> r.value().assemble(input, level.registryAccess()))
                .filter(s -> s.isItemEnabled(level.enabledFeatures())).orElse(ItemStack.EMPTY);
        output.setItem(0, result);
        if (server.connection != null) {
            setRemoteSlot(0, result);
            server.connection.send(new ClientboundContainerSetSlotPacket(containerId, incrementStateId(), 0, result));
        }
    }

    @Override public void removed(Player p) {
        super.removed(p);
        if (!p.level().isClientSide) clearContainer(p, grid);
    }
}
