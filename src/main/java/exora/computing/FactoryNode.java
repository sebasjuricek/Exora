package exora.computing;

import exora.core.*;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class FactoryNode extends Station implements MenuProvider {
    final SimpleContainer folios;
    private boolean shared;
    int moved;
    private StockRule rule;
    private StockRule.State state = StockRule.State.OFF;

    boolean active(StockRule expected) { return rule == expected && !isRemoved(); }
    int status() { return state.ordinal(); }

    void toggle(exora.industry.FoundryEntity target) {
        rule = rule == null && target != null ? StockRule.create(target) : null;
        state = rule == null ? StockRule.State.OFF : StockRule.State.WAIT;
        setChanged();
    }

    void bill(int count) {
        moved = (int) Math.min(Integer.MAX_VALUE, (long)moved + count);
        power.spend(FactoryMenu.FEE);
    }

    void dispatch(Player operator) {
        if (rule != null) state = rule.run(this, operator);
    }

    public FactoryNode(BlockPos pos, BlockState state) {
        super(Stations.NETWORK.get(), pos, state);
        folios = kind == StationBlock.Kind.FOLIO_RACK ? new SimpleContainer(54) : null;
        if (folios != null) folios.addListener(c -> setChanged());
    }

    public boolean canUse(Player p) {
        if (owns(p)) return true;
        if (!shared || owner == null) return false;
        var manager = level.getServer().getPlayerList().getPlayer(owner);
        return manager != null && manager.isAlliedTo(p);
    }

    boolean sameSite(FactoryNode other) { return owner != null && owner.equals(other.owner); }

    @Override public void use(Player p, ItemStack hand) {
        if (kind != StationBlock.Kind.FACTORY_DESK) {
            tell(p, folios == null ? "wire" : "rack");
        } else if (owns(p) && p.isShiftKeyDown()) {
            shared = !shared;
            setChanged();
            tell(p, shared ? "team" : "private");
        } else if (!canUse(p)) tell(p, "locked");
        else if (power.getEnergyStored() < FactoryMenu.FEE) tell(p, "offline");
        else p.openMenu(this);
    }

    @Override public void pulse(ServerLevel world) {
        if (rule != null && owner != null && Math.floorMod(world.getGameTime() + worldPosition.asLong(), 20) == 0)
            dispatch(world.getServer().getPlayerList().getPlayer(owner));
        light(power.getEnergyStored() >= FactoryMenu.FEE);
    }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return player == inv.player && canUse(player) && accessible(player) ? new FactoryMenu(id, inv, this) : null;
    }

    @Override public void dismantle() {
        if (folios != null) Containers.dropContents(level, worldPosition, folios);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putBoolean("Share", shared);
        tag.putInt("Handled", moved);
        if (rule != null) tag.put("Request", rule.save());
        if (folios != null) ContainerHelper.saveAllItems(tag, folios.getItems(), lookup);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        shared = tag.getBoolean("Share");
        moved = tag.getInt("Handled");
        rule = StockRule.load(tag.getCompound("Request"));
        state = rule == null ? StockRule.State.OFF : StockRule.State.WAIT;
        if (folios != null) {
            folios.clearContent();
            ContainerHelper.loadAllItems(tag, folios.getItems(), lookup);
        }
    }
}
