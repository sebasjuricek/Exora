package exora.core;

import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The Workshop's ordered, per-player checkpoints are shared by all dimensions. */
public final class WorkshopProgress extends SavedData {
    public enum Stage {
        NEW("new"), MECHANICAL_WORKING("mechanical_working"), POWERED_PRESSING("powered_pressing"),
        COMMISSIONED("workshop_commissioned"), ELECTRICAL_FUNDAMENTALS("electrical_fundamentals"),
        METERED_CIRCUIT("metered_circuit"), GRID_COMMISSIONED("grid_commissioned");

        private final String id;

        Stage(String id) { this.id = id; }

        public boolean includes(Stage required) { return ordinal() >= required.ordinal(); }
    }

    private static final Factory<WorkshopProgress> FACTORY = new Factory<>(WorkshopProgress::new, WorkshopProgress::load);
    private final CompoundTag players;

    private WorkshopProgress() { this(new CompoundTag()); }

    private WorkshopProgress(CompoundTag players) { this.players = players; }

    public static WorkshopProgress get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "exora_workshop");
    }

    public Stage stage(UUID owner) {
        String id = players.getString(owner.toString());
        for (Stage stage : Stage.values()) {
            if (stage.id.equals(id)) return stage;
        }
        return Stage.NEW;
    }

    public boolean advance(UUID owner, Stage next) {
        if (stage(owner).ordinal() + 1 != next.ordinal()) return false;
        players.putString(owner.toString(), next.id);
        setDirty();
        return true;
    }

    public static WorkshopProgress load(CompoundTag tag, HolderLookup.Provider registries) {
        return new WorkshopProgress(tag.getCompound("Players").copy());
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("Version", 1);
        tag.put("Players", players.copy());
        return tag;
    }
}
