package agentcraft.dreamland.expansion.wild;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** The eleven creatures of 2.0 and the five of 2.1. Clip lengths come from the animation files (Rig); hit times are the art contract's (creatures/BRIEF.md). */
public enum Kind {
    MOLDMANE("moldmane", "toxic_jungle", 2.2f, 2.0f, Mode.GROUND, false, 60, 0.150, 6, 4, 1.0, 16, 0.60f, 1.0f, 4,
        0xD9E4DE, 0x2F6E66, "entity.moldmane.ambient", "entity.moldmane.hurt", "entity.moldmane.death"),
    STILTWALKER("stiltwalker", "toxic_jungle", 1.4f, 4.8f, Mode.GROUND, false, 40, 0.225, 0, 0, 0.4, 24, 0f, 0f, 3,
        0x9FB9B6, 0x58F0D0, "entity.stiltwalker.ambient", "entity.stiltwalker.hurt", "entity.stiltwalker.death"),
    GLASSWING("glasswing", "jeweled_forest", 0.8f, 0.6f, Mode.FLY, true, 4, 0.22, 0, 0, 0.0, 16, 0f, 0f, 14,
        0x3B2B45, 0xF39AC7, null, "entity.glasswing.hurt", "entity.glasswing.death"),
    GEMFOWL("gemfowl", "jeweled_forest", 0.7f, 1.1f, Mode.GROUND, false, 10, 0.196, 0, 0, 0.0, 16, 0f, 0f, 6,
        0x3E2A5C, 0x5FD6C0, "entity.gemfowl.ambient", "entity.gemfowl.hurt", "entity.gemfowl.death"),
    MIREHORN("mirehorn", "tar_deltas", 2.6f, 2.4f, Mode.GROUND, false, 80, 0.191, 10, 8, 1.0, 20, 0.55f, 1.5f, 4,
        0x6B4A33, 0x1D1320, "entity.mirehorn.ambient", "entity.mirehorn.hurt", "entity.mirehorn.death"),
    BONEPICKER("bonepicker", "tar_deltas", 1.0f, 1.5f, Mode.FLY, true, 16, 0.42, 3, 0, 0.0, 32, 0.40f, 1.0f, 6,
        0xB08A5B, 0xF2E9D4, "entity.bonepicker.ambient", "entity.bonepicker.hurt", "entity.bonepicker.death"),
    HIVE_DRONE("hive_drone", "hive", 0.8f, 0.7f, Mode.FLY, true, 10, 0.24, 2, 0, 0.0, 24, 0.30f, 0.7f, 8,
        0x8A5560, 0xFFB7D0, "entity.hive_drone.ambient", "entity.hive_drone.hurt", "entity.hive_drone.death"),
    JELLYPOT("jellypot", "hive", 1.2f, 1.6f, Mode.HANG, true, 12, 0.0, 0, 0, 1.0, 8, 0f, 0f, 9,
        0x5A3420, 0xFF9FC4, "entity.jellypot.ambient", "entity.jellypot.hurt", "entity.jellypot.death"),
    HIVE_QUEEN("hive_queen", "hive", 3.2f, 2.8f, Mode.GROUND, false, 180, 0.130, 9, 8, 1.0, 20, 0.60f, 1.8f, 1,
        0x4A1F2E, 0xF6C9D6, "entity.hive_queen.ambient", "entity.hive_queen.hurt", "entity.hive_queen.death"),
    GILDCRAB("gildcrab", "midas_caves", 0.7f, 0.6f, Mode.GROUND, true, 12, 0.145, 2, 12, 0.6, 16, 0.30f, 0.5f, 7,
        0xD8A92E, 0xB48AE0, "entity.gildcrab.ambient", "entity.gildcrab.hurt", "entity.gildcrab.death"),
    GILT_LION("gilt_lion", "midas_caves", 1.5f, 1.8f, Mode.GROUND, false, 120, 0.181, 11, 16, 1.0, 24, 0.45f, 1.3f, 2,
        0xF0C23A, 0x9C6BD6, "entity.gilt_lion.ambient", "entity.gilt_lion.hurt", "entity.gilt_lion.death"),
    // 2.1: Dawnic Frostfield and Lucid Reef (biomes of this mod, not of Dreamland)
    DAWNHART("dawnhart", "dawnic_frostfield", 1.4f, 2.2f, Mode.GROUND, false, 30, 0.215, 0, 0, 0.2, 24, 0f, 0f, 4,
        0xF4F0FB, 0xFFB08E, "entity.dawnhart.ambient", "entity.dawnhart.hurt", "entity.dawnhart.death"),
    FLURRY("flurry", "dawnic_frostfield", 0.6f, 0.6f, Mode.GROUND, true, 6, 0.20, 0, 0, 0.0, 16, 0f, 0f, 9,
        0xFDFDFF, 0xFFC2B0, "entity.flurry.ambient", "entity.flurry.hurt", "entity.flurry.death"),
    MOONBELL("moonbell", "lucid_reef", 1.6f, 1.6f, Mode.DRIFT, true, 20, 0.06, 0, 0, 0.5, 16, 0f, 0f, 6,
        0xD9D4F4, 0xFFF1C8, "entity.moonbell.ambient", "entity.moonbell.hurt", "entity.moonbell.death"),
    PEARLMAW("pearlmaw", "lucid_reef", 1.8f, 1.2f, Mode.SIT, true, 24, 0.0, 0, 8, 1.0, 16, 0f, 0f, 6,
        0x9D92C6, 0xFFB0CC, "entity.pearlmaw.ambient", "entity.pearlmaw.hurt", "entity.pearlmaw.death"),
    SILKFIN("silkfin", "lucid_reef", 1.2f, 1.4f, Mode.SWIM, true, 16, 0.16, 0, 0, 0.0, 24, 0f, 0f, 5,
        0xE8A08A, 0x57F0D8, "entity.silkfin.ambient", "entity.silkfin.hurt", "entity.silkfin.death");

    /** HANG: clings to the ceiling and never moves by itself. SWIM: free in water. DRIFT: free in water and in air. SIT: stays on the sea floor. */
    public enum Mode { GROUND, FLY, HANG, SWIM, DRIFT, SIT }

    public final String id, biome, idleSound, hurtSound, deathSound;
    public final float width, height, hit, reach;
    public final Mode mode;
    /** Small life with spawn slots of its own, comes and goes; the others are made with the land and stay. */
    public final boolean small;
    public final double health, speed, damage, armor, stability, follow;
    /** Natural spawns stop while this many of the kind are already around (96 blocks). */
    public final int maxNearby;
    public final int eggA, eggB;

    Kind(String id, String biome, float width, float height, Mode mode, boolean small, double health, double speed, double damage,
         double armor, double stability, double follow, float hit, float reach, int maxNearby, int eggA, int eggB,
         String idleSound, String hurtSound, String deathSound) {
        this.id = id; this.biome = biome; this.width = width; this.height = height; this.mode = mode; this.small = small;
        this.health = health; this.speed = speed; this.damage = damage; this.armor = armor; this.stability = stability; this.follow = follow;
        this.hit = hit; this.reach = reach; this.maxNearby = maxNearby; this.eggA = eggA; this.eggB = eggB;
        this.idleSound = idleSound; this.hurtSound = hurtSound; this.deathSound = deathSound;
    }

    /** What a kind likes to eat: heals it, puts a grown pair in the mood and makes a young one grow faster (data tag food/<kind>). */
    public final TagKey<Item> food = ItemTags.create(DreamlandExpansion.id("food/" + name().toLowerCase(java.util.Locale.ROOT)));

    /** How big a newborn is against its parents; 0 = this kind has no young. No width between 0.75 and 1 may come out of it: the path finder locks up there. */
    public float young() {
        return switch (this) {
            case MOLDMANE, MIREHORN, DAWNHART, SILKFIN, GILDCRAB -> 0.5f;
            case STILTWALKER -> 0.45f;
            case GEMFOWL, FLURRY -> 0.55f;
            default -> 0f;
        };
    }

    /** Where other small animals sit on it: right, up, forward, in blocks. */
    public Vec3[] seats() {
        return switch (this) {
            case MIREHORN -> BACK;
            case DAWNHART -> FLANK;
            default -> NONE;
        };
    }
    private static final Vec3[] NONE = {}, BACK = {new Vec3(0, 2.30, 0.35), new Vec3(0, 2.24, -0.70)}, FLANK = {new Vec3(0, 0.66, 0.10), new Vec3(0, 0.66, -0.40)};

    /** Only for the registration event and later: it adds a value to a game enum, which must not happen while mods load in parallel. */
    public MobCategory category() { return small ? Wildlife.CATEGORY : MobCategory.CREATURE; }

    /**
     * In "ambient" the small creatures would share fifteen places per player with every bat, gnome and fairy of a large pack and hardly ever get one.
     * Persistent like CREATURE: the game tries every 400 ticks only, so it costs nothing where Dreamland is far away.
     */
    private static final class Wildlife {
        static final MobCategory CATEGORY = MobCategory.create("DREAMLAND_WILDLIFE", "dreamland_expansion:wildlife", 20, true, true, 128);
    }

    /** Lives in the water. */
    public boolean sea() { return mode == Mode.SWIM || mode == Mode.DRIFT || mode == Mode.SIT; }

    /** Lives under the open sky (the others live in caves). */
    public boolean surface() { return !biome.equals("hive") && !biome.equals("midas_caves"); }
}