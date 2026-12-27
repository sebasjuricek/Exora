package exora.worlds;

import exora.core.Exora;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Surface coordinates are horizontal. No heightmap or chunk access during prospecting. */
@EventBusSubscriber(modid = Exora.MOD_ID)
public final class Reserves extends SavedData {
    public static final int RANGE = 608;
    private static final int VERSION = 1;
    private static final Factory<Reserves> FACTORY = new Factory<>(Reserves::new, Reserves::read);
    private final Map<Key, Site> known = new HashMap<>();
    private final Map<Key, List<Offer>> pending = new HashMap<>();
    private record Claim(Key key, BlockPos anchor, UUID owner) {}
    private final Map<BlockPos, Claim> claims = new HashMap<>();
    private final Map<Key, UUID> last = new HashMap<>();
    private CompoundTag quarantine;

    public record Key(boolean mineral, int x, int z, int pocket) {
        public String id() {
            return (mineral ? "BX" : "CO") + "/" + x + "/" + z + (mineral ? "" : "/" + pocket);
        }
        public Key pair() {
            return new Key(false, x, z, 1 - pocket);
        }
        public boolean contains(BlockPos pos) {
            return x == pos.getX() >> 8 && z == pos.getZ() >> 8;
        }
    }

    public record Site(Key key, int x, int z, int grade, int revision, long ready, boolean fallback) {
        public double distance(BlockPos pos) {
            return Math.hypot(x - pos.getX(), z - pos.getZ());
        }
        public int rate() {
            return grade * 2;
        }
        public int price() {
            return 12 + 4 * grade;
        }
        public CompoundTag tag() {
            var n = new CompoundTag();
            n.putBoolean("mineral", key.mineral);
            n.putInt("pocket", key.pocket);
            n.putInt("x", x);
            n.putInt("z", z);
            n.putInt("grade", grade);
            n.putInt("revision", revision);
            n.putLong("ready", ready);
            n.putBoolean("fallback", fallback);
            return n;
        }
        public static Site read(CompoundTag n) {
            int x = n.getInt("x"), z = n.getInt("z");
            return new Site(new Key(n.getBoolean("mineral"), x >> 8, z >> 8, n.getInt("pocket")), x, z,
                    n.getInt("grade"), n.getInt("revision"), n.getLong("ready"), n.getBoolean("fallback"));
        }
    }

    public static Reserves of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, "exora_reserves");
    }

    // SplitMix64 finalizer. Separate rolls for primary, extra, X/Z, axis and each grade.
    private static long mix(long n) {
        n = (n ^ n >>> 30) * 0xbf58476d1ce4e5b9L;
        n = (n ^ n >>> 27) * 0x94d049bb133111ebL;
        return n ^ n >>> 31;
    }

    public static Site candidate(long seed, Key k, ReserveProfile p) {
        long family =
                mix(seed ^ ("minecraft:overworld/exora:" + (k.mineral ? "bauxite" : "crude_oil")).hashCode() ^ VERSION);
        long square = mix(family ^ ((long) (k.x >> 1) << 32) ^ Integer.toUnsignedLong(k.z >> 1));
        int index = (k.x & 1) + 2 * (k.z & 1);
        long roll = mix(square + 11 + index);
        if (!k.mineral && (square & 3) != index && (roll & 3) != 0) return null;
        int x = 104 + Math.floorMod(mix(roll + 1), 49), z = 104 + Math.floorMod(mix(roll + 2), 49);
        if (k.pocket == 1) {
            if ((mix(roll + 3) & 1) == 0)
                x += x < 128 ? 96 : -96;
            else
                z += z < 128 ? 96 : -96;
        }
        int q = Math.floorMod(mix(roll + 4 + k.pocket), 100);
        int grade = k.mineral ? 0 : q < p.low() ? 1 : q >= 100 - p.rich() ? 3 : 2;
        return new Site(k, 256 * k.x + x, 256 * k.z + z, grade, p.revision(), 0, false);
    }

    public boolean enabled(ServerLevel level, boolean mineral) {
        var p = ReserveProfile.current();
        return quarantine == null && level.dimension() == Level.OVERWORLD && (mineral ? p.mineral() : p.oil());
    }

    public List<Site> survey(ServerLevel level, BlockPos from, boolean mineral) {
        var result = new ArrayList<Site>();
        if (!enabled(level, mineral)) return result;
        var border = level.getWorldBorder();
        var p = ReserveProfile.current();
        for (int x = (from.getX() - RANGE) >> 8; x <= (from.getX() + RANGE) >> 8; x++)
            for (int z = (from.getZ() - RANGE) >> 8; z <= (from.getZ() + RANGE) >> 8; z++)
                for (int i = 0; i < (mineral ? 1 : 2); i++) {
                    var key = new Key(mineral, x, z, i);
                    var site = known.get(key);
                    if (site == null && i == 1) {
                        var first = known.get(key.pair());
                        if (first != null && first.fallback) continue;
                    }
                    if (site == null) site = candidate(level.getSeed(), key, p);
                    if (site != null && site.distance(from) <= RANGE && border.isWithinBounds(site.x, site.z))
                        result.add(site);
                }
        // A single deterministic shared fallback, never one per scanner or per border visit.
        if (result.isEmpty() && border.getSize() <= 512) {
            int x = (int) Math.floor(border.getCenterX()), z = (int) Math.floor(border.getCenterZ());
            var key = new Key(mineral, x >> 8, z >> 8, 0);
            if (!known.containsKey(key) && border.isWithinBounds(x, z)
                    && Math.hypot(x - from.getX(), z - from.getZ()) <= RANGE) {
                var site = new Site(key, x, z, mineral ? 0 : 1, p.revision(), 0, true);
                remember(site);
                result.add(site);
            }
        }
        result.sort(Comparator.comparingDouble(s -> s.distance(from))); // loop order breaks ties
        return result;
    }

    public Site remember(Site s) {
        if (known.putIfAbsent(s.key, s) == null) setDirty();
        return known.get(s.key);
    }

    public Site known(Key key) { return known.get(key); }

    public boolean sample(Site site, long now) {
        if (!site.key.mineral || known.get(site.key) != site || site.ready > now) return false;
        known.put(site.key, new Site(site.key, site.x, site.z, 0, site.revision, now + 200, site.fallback));
        setDirty();
        return true;
    }

    public Site well(ServerLevel level, BlockPos head) {
        if (!enabled(level, false)) return null;
        for (int i = 0; i < 2; i++) {
            var s = known.get(new Key(false, head.getX() >> 8, head.getZ() >> 8, i));
            if (s != null && s.distance(head) <= 24 && level.getWorldBorder().isWithinBounds(head)) return s;
        }
        return null;
    }

    /** Claims describe the physical installation, not an exclusive mineral right. */
    public boolean claim(Site site, BlockPos controller, BlockPos head, UUID incarnation) {
        if (site == null || known.get(site.key) != site || site.key.mineral || !site.key.contains(head)
                || site.distance(head) > 24 || controller.distManhattan(head) != 2)
            return false;
        Claim previous = claims.get(controller);
        if (previous != null && previous.owner.equals(incarnation))
            return previous.key.equals(site.key) && previous.anchor.equals(head);
        claims.put(controller.immutable(), new Claim(site.key, head.immutable(), incarnation));
        setDirty();
        return true;
    }

    public void release(BlockPos controller, UUID incarnation) {
        var claim = claims.get(controller);
        if (claim != null && claim.owner.equals(incarnation)) {
            claims.remove(controller);
            last.remove(claim.key, incarnation);
            setDirty();
        }
    }

    public interface Stroke {
        boolean settle(Site s, UUID incarnation);
    }
    private record Offer(UUID id, BlockPos controller, Stroke stroke) {}

    /** A dispatch request is a one-tick lease. Dormant or dismantled controllers hold no right to a future stroke. */
    public void request(Site site, BlockPos controller, UUID id, Stroke stroke) {
        var list = pending.computeIfAbsent(site.key, ignored -> new ArrayList<>());
        list.add(new Offer(id, controller, stroke));
    }

    // Spend the previous stroke buffer before the grid schedules the next one.
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGH)
    public static void dispatch(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        var data = level.getDataStorage().get(FACTORY, "exora_reserves");
        if (data == null || data.pending.isEmpty()) return;
        data.pending.forEach((key, offers) -> {
            offers.sort(Comparator.comparing(Offer::id));
            var previous = data.last.get(key);
            int first = 0;
            if (previous != null)
                while (first < offers.size() && offers.get(first).id.compareTo(previous) <= 0) first++;
            for (int i = 0; i < Math.min(8, offers.size()); i++) {
                var offer = offers.get((first + i) % offers.size());
                data.last.put(key, offer.id);
                var claim = data.claims.get(offer.controller);
                if (claim == null || !claim.key.equals(key) || !claim.owner.equals(offer.id)) continue;
                if (offer.stroke.settle(data.known.get(key), offer.id)) break;
            }
        });
        data.pending.clear();
    }

    private static Reserves read(CompoundTag tag, HolderLookup.Provider provider) {
        var data = new Reserves();
        if (tag.getInt("schema") != 1 || tag.getInt("placement") != VERSION || !tag.contains("sites", Tag.TAG_LIST))
            data.quarantine = tag.copy();
        else
            for (var entry : tag.getList("sites", Tag.TAG_COMPOUND)) {
                var site = Site.read((CompoundTag) entry);
                if (site.revision <= 0 || site.grade < 0 || site.grade > 3 || site.key.mineral != (site.grade == 0)
                        || site.key.pocket < 0 || site.key.pocket > (site.key.mineral ? 0 : 1)
                        || data.known.putIfAbsent(site.key, site) != null)
                    data.quarantine = tag.copy();
            }
        for (var entry : tag.getList("claims", Tag.TAG_COMPOUND)) {
            var n = (CompoundTag) entry;
            var anchor = BlockPos.of(n.getLong("head"));
            var k = new Key(false, anchor.getX() >> 8, anchor.getZ() >> 8, n.getInt("pocket"));
            if (!n.hasUUID("owner")
                    || !data.claim(data.known.get(k), BlockPos.of(n.getLong("controller")), anchor, n.getUUID("owner")))
                data.quarantine = tag.copy();
        }
        data.setDirty(false);
        if (data.quarantine != null)
            com.mojang.logging.LogUtils.getLogger().error(
                    "Exora reserves suspended: check exora_reserves.dat schema and backup");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        if (quarantine != null) return quarantine.copy();
        tag.putInt("schema", 1);
        tag.putInt("placement", VERSION);
        var list = new ListTag();
        known.values().forEach(s -> list.add(s.tag()));
        tag.put("sites", list);
        var installations = new ListTag();
        claims.forEach((pos, claim) -> {
            var n = new CompoundTag();
            n.putLong("controller", pos.asLong());
            n.putLong("head", claim.anchor.asLong());
            n.putInt("pocket", claim.key.pocket);
            n.putUUID("owner", claim.owner);
            installations.add(n);
        });
        tag.put("claims", installations);
        return tag;
    }
}
