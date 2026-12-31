package agentcraft.dreamland.expansion.wild;

import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;

import agentcraft.dreamland.expansion.registry.ExParticles;
import agentcraft.dreamland.expansion.registry.ExRealms;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

/** The five creatures of 2.1: two of the Dawnic Frostfield, three of the Lucid Reef. None of them ever attacks. */
public final class Dreamers {
    private Dreamers() {}

    // ================================================================== Dawnic Frostfield

    /** Greets the sun. At dawn it turns east, lifts its antlers of ice into the first light, and flowers of frost come up round it. */
    public static final class Dawnhart extends WildAnimal {
        private long greeted = -1;
        private int wait = 40, rite = -1;
        public Dawnhart(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.DAWNHART); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new Goals.Still(this));
            goalSelector.addGoal(2, new PanicGoal(this, 1.9));
            goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Player.class, 9f, 1.25, 1.9, p -> fair(p) && !p.isSteppingCarefully()) {
                @Override public boolean canUse() {
                    if (action() != null || !super.canUse()) return false;
                    pose(null);
                    return true;
                }
            });
            goalSelector.addGoal(4, new Goals.Pause(this, "graze", 160, 120, 300, null));
            goalSelector.addGoal(5, new Goals.Pause(this, "idle_rest", 700, 500, 1400, a -> level().isNight()));
            goalSelector.addGoal(6, new Goals.Stroll(this, 1.0, 80, null));
            goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16f));
            goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        }
        @Override protected void serverTick() {
            if (rite >= 0) { rite(); return; }
            if (beat % 10 != 0 || calm < 60 || action() != null || !onGround()) return;
            long now = level().getDayTime(), day = (now + 1200) / 24000, hour = (now + 1200) % 24000;          // 0 = 1200 ticks before sunrise
            if (hour > 2200 || day == greeted || !level().canSeeSky(blockPosition().above(2))) return;
            if ((wait -= 10) > 0) return;
            greeted = day;
            wait = 40 + random.nextInt(500);                                       // a herd does not bow like a choir
            getNavigation().stop();
            pose(null);
            rite = 0;
        }
        /** Turn to the sun, lift the head, let the light work. */
        private void rite() {
            rite++;
            setYRot(rotlerp(getYRot(), -90f, 9f));
            yBodyRot = yHeadRot = getYRot();
            if (hurtTime > 0) { rite = -1; stopAction(); return; }
            if (rite == 18) { act("special"); playSound(sound("entity.dawnhart.dawn"), 1.5f, getVoicePitch()); }
            if (rite > 42 && rite < 76 && rite % 4 == 0) {
                puff(this, ExParticles.DIAMOND_DUST.get(), 1.25, 6, 0.8, 0.01);
                puff(this, ExParticles.GOLDEN_MOTE.get(), 1.25, 2, 0.6, 0.01);
            }
            if (rite == 60) {
                if (!isBaby() && ForgeEventFactory.getMobGriefingEvent(level(), this)) flowers();
                if (!isBaby() && random.nextInt(6) == 0) spawnAtLocation(new ItemStack(ExRealms.DAWN_ANTLER.get()));
            }
            if (rite > 92) rite = -1;
        }
        /** One to three flowers, and never a carpet of them. */
        private void flowers() {
            BlockPos c = blockPosition();
            int there = 0;
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-6, -2, -6), c.offset(6, 2, 6))) if (level().getBlockState(p).is(ExRealms.FROST_FLOWER.get())) there++;
            for (int i = 0, left = there < 10 ? 1 + random.nextInt(3) : 0; i < 24 && left > 0; i++) {
                BlockPos p = c.offset(random.nextInt(9) - 4, 2, random.nextInt(9) - 4);
                for (int down = 0; down < 4 && level().getBlockState(p).isAir() && level().getBlockState(p.below()).isAir(); down++) p = p.below();
                BlockState s = level().getBlockState(p), flower = ExRealms.FROST_FLOWER.get().defaultBlockState();
                if (!s.isAir() && !(s.is(Blocks.SNOW) && s.getValue(SnowLayerBlock.LAYERS) == 1) || !flower.canSurvive(level(), p)) continue;
                level().setBlockAndUpdate(p, agentcraft.dreamland.expansion.content.realm.FrostFlowerBlock.settled(flower, level(), p));
                left--;
            }
        }
        private static float rotlerp(float from, float to, float max) { return from + Mth.clamp(Mth.wrapDegrees(to - from), -max, max); }
        private static void puff(WildAnimal a, net.minecraft.core.particles.ParticleOptions what, double height, int count, double spread, double speed) { Creatures.puff(a, what, height, count, spread, speed); }
        @Override protected boolean trusts(Player p) { return p.isSteppingCarefully(); }
        /** Flurries, while it lies in the snow. */
        @Override protected boolean carries() { return super.carries() && posed("idle_rest"); }
        @Override public boolean still() { return rite >= 0 || acting("special"); }
        @Override public EntityDimensions getDimensions(Pose p) { return posed("idle_rest") ? EntityDimensions.scalable(1.4f, 1.5f).scale(getScale()) : super.getDimensions(p); }
        @Override public boolean canFreeze() { return false; }
        @Override public int getAmbientSoundInterval() { return 420; }
        @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putLong("Greeted", greeted); }
        @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Greeted")) greeted = tag.getLong("Greeted"); }
        @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.SNOW_STEP, 0.3f, 1.1f); }
    }

    /** A snowball with a face. Dives into the snow when somebody runs at it, rolls down slopes because it can. */
    public static final class Flurry extends WildAnimal {
        private int hidden, rolling;
        private double rollX, rollZ;
        public Flurry(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.FLURRY); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new Goals.Still(this));
            goalSelector.addGoal(2, new PanicGoal(this, 1.7));
            goalSelector.addGoal(4, new Goals.Pause(this, "peck", 110, 60, 180, a -> !level().isNight()));      // with pecking at night only every third one slept
            goalSelector.addGoal(5, new Goals.Pause(this, "idle_rest", 240, 300, 900, a -> level().isNight()));
            goalSelector.addGoal(5, new Goals.Visit(this, 70, 1.2, this::lap, () -> {
                if (bed == null || !bed.hasRoom() || distanceToSqr(bed) > 9 || !startRiding(bed)) return;
                pose("idle_rest");
                playSound(sound("entity.flurry.ambient"), 0.6f, getVoicePitch());
            }));
            goalSelector.addGoal(6, new Goals.Visit(this, 90, 1.2, this::friend, () -> { if (level().isNight()) pose("idle_rest"); }));
            goalSelector.addGoal(7, new Goals.Stroll(this, 1.0, 60, null));
            goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8f));
            goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        }
        private Dawnhart bed;
        /** Beside a Dawnhart that lies in the snow: its back is the warmest place far and wide. */
        private @Nullable Vec3 lap() {
            if (!friendships()) return null;
            List<Dawnhart> l = level().getEntitiesOfClass(Dawnhart.class, getBoundingBox().inflate(14, 5, 14), WildAnimal::hasRoom);
            if (l.isEmpty()) return null;
            bed = l.get(random.nextInt(l.size()));
            Vec3 way = position().subtract(bed.position()).multiply(1, 0, 1);
            return way.lengthSqr() < 1.0e-3 ? null : bed.position().add(way.normalize().scale(1.15));
        }
        /** The cold hours are spent wing to wing. */
        private @Nullable Vec3 friend() {
            if (!level().isNight()) return null;
            List<Flurry> near = level().getEntitiesOfClass(Flurry.class, getBoundingBox().inflate(12, 4, 12), f -> f != this && f.posed("idle_rest"));
            if (near.isEmpty()) return null;
            Flurry f = near.get(random.nextInt(near.size()));
            double a = random.nextDouble() * Math.PI * 2;
            return distanceToSqr(f) < 1.4 ? null : f.position().add(Math.cos(a) * 0.75, 0, Math.sin(a) * 0.75);
        }
        private boolean snowy() {
            BlockState at = level().getBlockState(blockPosition()), below = level().getBlockState(blockPosition().below());
            return at.is(Blocks.SNOW) || below.is(Blocks.SNOW_BLOCK) || below.is(ExRealms.FROST.get()) || below.is(Blocks.POWDER_SNOW) || below.is(Blocks.SNOW);
        }
        private boolean pest(double range) {
            Player p = level().getNearestPlayer(getX(), getY(), getZ(), range, e -> bother(e) && !(e instanceof Player q && !q.isSprinting() && (eats(q.getMainHandItem()) || eats(q.getOffhandItem()))));
            return p != null && (p.isSprinting() || distanceToSqr(p) < range * range * 0.25);
        }
        private boolean burrowed() { return posed("burrowed") || acting("burrow"); }
        @Override protected void serverTick() {
            Vec3 v = getDeltaMovement();
            if (!onGround() && v.y < 0 && !isInWater()) setDeltaMovement(v.multiply(1, 0.7, 1));
            if (aboard()) {
                if (hurtTime > 0) { stopRiding(); pose(null); } else if (!posed("idle_rest")) pose("idle_rest");
                return;
            }
            if (rolling > 0) { roll(); return; }
            if (burrowed()) {
                if (hurtTime > 0 || !snowy()) { hidden = 0; pose(null); stopAction(); return; }
                if (--hidden <= 0 && posed("burrowed")) {
                    if (pest(7)) { hidden = 40; return; }
                    pose(null);
                    act("emerge");
                    snow();
                }
                return;
            }
            if (action() != null || !onGround()) return;
            if (beat % 4 == 0 && hurtTime == 0 && snowy() && pest(6)) {
                getNavigation().stop();
                hidden = 80 + random.nextInt(80);
                pose("burrowed");
                act("burrow");
                snow();
            } else if (calm > 80 && pose() == null && random.nextInt(260) == 0) downhill();
            else if (calm > 200 && pose() == null && random.nextInt(900) == 0) sneeze();
        }
        private void snow() {
            Creatures.puff(this, new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()), 0.3, 14, 0.25, 0.1);
            playSound(SoundEvents.SNOW_BREAK, 0.7f, 1.2f);
        }
        private void sneeze() { getNavigation().stop(); act("special"); playSound(sound("entity.flurry.sneeze"), 0.8f, getVoicePitch()); }
        private int ground(double x, double z) { return level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z)); }
        /** Somewhere the snow runs down for at least six blocks, but no cliff. */
        private void downhill() {
            double turn = random.nextDouble() * Math.PI * 2;
            for (int i = 0; i < 8; i++) {
                double a = turn + i * Math.PI / 4, dx = Math.cos(a), dz = Math.sin(a);
                int y = blockPosition().getY(), near = ground(getX() + dx * 3, getZ() + dz * 3), far = ground(getX() + dx * 6, getZ() + dz * 6);
                if (near > y - 1 || far > y - 2 || near < y - 4 || far < y - 7) continue;
                rollX = dx;
                rollZ = dz;
                rolling = 45 + random.nextInt(30);
                getNavigation().stop();
                pose("roll");
                return;
            }
        }
        private void roll() {
            Vec3 v = getDeltaMovement();
            double pace = Math.min(0.34, 0.12 + (75 - Math.min(75, rolling)) * 0.008);
            setDeltaMovement(rollX * pace, v.y, rollZ * pace);
            setYRot((float) (Mth.atan2(rollZ, rollX) * Mth.RAD_TO_DEG) - 90f);
            yBodyRot = yHeadRot = getYRot();
            if (--rolling <= 0 || horizontalCollision || hurtTime > 0 || isInWater() || !level().getFluidState(BlockPos.containing(getX() + rollX, getY() - 0.5, getZ() + rollZ)).isEmpty()) {
                rolling = 0;
                pose(null);
                if (hurtTime == 0) sneeze();
            }
        }
        /** Snowballs are part of the game. */
        @Override public boolean hurt(DamageSource source, float amount) {
            if (source.getDirectEntity() instanceof Snowball) {
                if (!level().isClientSide && action() == null && pose() == null) sneeze();
                return false;
            }
            return super.hurt(source, amount);
        }
        @Override public boolean still() { return aboard() || burrowed() || rolling > 0 || posed("roll") || acting("special") || acting("emerge"); }
        @Override public EntityDimensions getDimensions(Pose p) { return posed("burrowed") ? EntityDimensions.scalable(0.6f, 0.25f).scale(getScale()) : super.getDimensions(p); }
        @Override protected String gait() { return !onGround() && !isInWater() && getY() - yo < -0.06 ? "flap" : super.gait(); }
        /** One turn of the clip covers two blocks in 0.6 seconds: the ball turns as fast as it really rolls. */
        @Override protected double clipSpeed() { return posed("roll") && action() == null ? Mth.clamp(seenSpeed() / 3.4f, 0.5f, 2.2f) : super.clipSpeed(); }
        @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }
        @Override public boolean canFreeze() { return false; }
        @Override protected float getSoundVolume() { return 0.6f; }
        @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.SNOW_STEP, 0.12f, 1.5f); }
        @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (posed("roll")) pose(null); }
    }

    // ================================================================== Lucid Reef

    static boolean bother(Entity e) { return WildAnimal.fair(e) && !e.isSteppingCarefully(); }
    static boolean water(Level level, BlockPos p) { return level.getFluidState(p).is(FluidTags.WATER); }

    /** Swimming about: a visible point in open water, a little below the surface at most. */
    private static class Cruise extends Goals.Roam {
        private final int range;
        Cruise(WildAnimal a, double speed, int range, int pause) { super(a, speed, range, pause); this.range = range; }
        @Override protected @Nullable Vec3 pick() {
            for (int i = 0; i < 16; i++) {
                double ang = a.getYRot() * Mth.DEG_TO_RAD + Math.PI / 2 + (a.getRandom().nextDouble() - 0.5) * (i < 8 ? 2.0 : 6.3), r = range * (0.35 + 0.65 * a.getRandom().nextDouble());
                double y = Math.min(a.getY() + (a.getRandom().nextDouble() - 0.5) * 9, a.level().getSeaLevel() - 3);
                Vec3 p = new Vec3(a.getX() + Math.cos(ang) * r, y, a.getZ() + Math.sin(ang) * r);
                if (wet(p) && seen(p)) return p;
            }
            return null;
        }
        boolean wet(Vec3 p) {
            BlockPos b = BlockPos.containing(p);
            return a.level().isLoaded(b) && water(a.level(), b) && water(a.level(), b.above()) && a.level().noCollision(a, a.getDimensions(a.getPose()).makeBoundingBox(p));
        }
    }

    /** A moon that lives in the sea. When the real one is up it rises out of the water and drifts above the waves. */
    public static final class Moonbell extends WildAnimal {
        private Vec3 home;
        private int lost;
        public Moonbell(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.MOONBELL); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(1, new Cruise(this, 1.0, 10, 24) {
                @Override protected @Nullable Vec3 pick() {
                    int top = level().getSeaLevel();
                    boolean up = moonlight();
                    for (int i = 0; i < 14; i++) {
                        double ang = random.nextDouble() * Math.PI * 2, r = 3 + random.nextDouble() * 9;
                        double y = up ? top + 2.5 + random.nextDouble() * 6 : top - 4 - random.nextDouble() * 11;
                        // out of the water and back into it on a slope, not like a lift
                        if (Math.abs(y - getY()) > 9) y = getY() + Math.signum(y - getY()) * 9;
                        // the top layer of the water is neither sea nor sky: a bell that aimed there found no place and stayed down all night
                        if (y > top - 2 && y < top + 1) y = up ? top + 1.5 : top - 3;
                        Vec3 p = new Vec3(getX() + Math.cos(ang) * r, y, getZ() + Math.sin(ang) * r);
                        BlockPos b = BlockPos.containing(p);
                        if (!level().isLoaded(b) || !water(level(), new BlockPos(b.getX(), top - 1, b.getZ()))) continue;
                        boolean fits = level().getBlockState(b).isAir() ? level().noCollision(Moonbell.this, getDimensions(getPose()).makeBoundingBox(p)) : wet(p);
                        if (fits && seen(p)) { lost = 0; return p; }
                    }
                    return ++lost > 3 ? home : null;
                }
            });
        }
        private boolean moonlight() { long t = level().getDayTime() % 24000; return t > 12800 && t < 23000; }
        @Override protected void serverTick() {
            boolean air = !isInWater();
            if (!air && beat % 20 == 0 && getY() > level().getSeaLevel() - 20) home = position();                 // the last place in the sea, for the way back
            if (air != posed("float")) pose(air ? "float" : null);
            if (calm > 100 && action() == null && random.nextInt(700) == 0) act("special");
            if (air && beat % 12 == 0) Creatures.puff(this, ExParticles.GOLDEN_MOTE.get(), 0.1, 1, 0.6, 0.0);
        }
        @Override public void tick() {
            super.tick();
            if (isAlive()) bounce();
        }
        /** Falling onto the bell: down it goes, and up you go. The player's own client does the throwing, the server forgives the fall. */
        private void bounce() {
            double top = getY() + getBbHeight();
            // somebody who falls from high up is through the bell within one tick, up to four blocks further down
            for (Player p : level().getEntitiesOfClass(Player.class, new AABB(getX() - 1.1, top - 4.6, getZ() - 1.1, getX() + 1.1, top + 0.5, getZ() + 1.1))) {
                if (p.isSpectator() || p.getAbilities().flying || p.isInWater() || p.isPassenger() || p.isSteppingCarefully() || p.isFallFlying()) continue;
                if (p.getY() < top - 4.6 || p.getY() < top - 0.65 && p.getY() + p.fallDistance < top) continue;     // came from beside or below
                Vec3 v = p.getDeltaMovement();
                if (level().isClientSide) {
                    if (p.isLocalPlayer() && v.y < -0.08) {
                        if (p.getY() < top - 0.65) p.setPos(p.getX(), top, p.getZ());
                        p.setDeltaMovement(v.x * 1.05, Mth.clamp(0.4 - v.y * 0.7, 0.7, 1.25), v.z * 1.05);
                        p.fallDistance = 0;
                    }
                } else if (p.fallDistance > 0) {
                    p.fallDistance = 0;
                    if (!acting("bounce")) {
                        act("bounce");
                        playSound(sound("entity.moonbell.bounce"), 1f, getVoicePitch());
                        setDeltaMovement(getDeltaMovement().add(0, -0.12, 0));
                    }
                }
            }
        }
        @Override public boolean isPushable() { return false; }
        @Override protected void doPush(Entity e) {}
        @Override public int getAmbientSoundInterval() { return 320; }
        @Override protected void playStepSound(BlockPos pos, BlockState state) {}
        @Override public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            if (home != null) { tag.putDouble("HomeX", home.x); tag.putDouble("HomeY", home.y); tag.putDouble("HomeZ", home.z); }
        }
        @Override public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            if (tag.contains("HomeX")) home = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ"));
        }
    }

    /** Snaps shut when you rush at it. Come slowly, sneaking, with an empty hand, and it lets you have the pearl. */
    public static final class Pearlmaw extends WildAnimal {
        private static final EntityDataAccessor<Boolean> BARE = SynchedEntityData.defineId(Pearlmaw.class, EntityDataSerializers.BOOLEAN);
        private int regrow, shy;
        public Pearlmaw(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.PEARLMAW); }
        @Override protected void registerGoals() { goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12f)); }
        @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(BARE, false); }
        public boolean pearl() { return !entityData.get(BARE); }
        @Override public int regrowing() { return pearl() ? 0 : regrow; }
        public boolean closed() { return posed("closed") || acting("shut"); }
        @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance d, MobSpawnType r, @Nullable SpawnGroupData g, @Nullable CompoundTag tag) {
            if (r == MobSpawnType.NATURAL || r == MobSpawnType.CHUNK_GENERATION) {
                BlockPos floor = seabed(l, blockPosition(), 48);
                if (floor != null) setPos(floor.getX() + 0.5, floor.getY(), floor.getZ() + 0.5);
            }
            return super.finalizeSpawn(l, d, r, g, tag);
        }
        private boolean disturbed(double range) { return level().getNearestPlayer(getX(), getY() + 0.6, getZ(), range, Dreamers::bother) != null; }
        private void shut() {
            shy = 100 + random.nextInt(60);
            pose("closed");
            act("shut");
            playSound(sound("entity.pearlmaw.shut"), 1.2f, getVoicePitch());
            if (level() instanceof net.minecraft.server.level.ServerLevel s)
                s.sendParticles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.POOF, getX(), getY() + 0.7, getZ(), 18, 0.7, 0.2, 0.7, 0.08);
        }
        @Override protected void serverTick() {
            if (entityData.get(BARE) && --regrow <= 0) entityData.set(BARE, false);
            if (closed()) {
                if (--shy <= 0 && action() == null) {
                    if (disturbed(7)) { shy = 40; return; }
                    pose(null);
                    act("open");
                    playSound(sound("entity.pearlmaw.open"), 0.8f, getVoicePitch());
                }
            } else if (hurtTime > 0 || beat % 3 == 0 && disturbed(5.5)) shut();
            else if (calm > 200 && action() == null && random.nextInt(800) == 0) act("special");
        }
        @Override public boolean hurt(DamageSource source, float amount) {
            boolean shell = closed() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR);
            if (shell && !level().isClientSide) playSound(SoundEvents.SHIELD_BLOCK, 0.6f, 0.8f);
            return super.hurt(source, shell ? amount * 0.2f : amount);
        }
        @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty() || !isAlive() || closed() || !pearl() || !player.isSteppingCarefully()) return super.mobInteract(player, hand);
            if (!level().isClientSide) {
                entityData.set(BARE, true);
                regrow = 24000 + random.nextInt(24000);
                act("special");
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1f, 1.3f);
                ItemStack pearl = new ItemStack(ExRealms.LUCID_PEARL.get());
                if (!player.getInventory().add(pearl)) player.drop(pearl, false);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        @Override protected BodyRotationControl createBodyControl() { return new BodyRotationControl(this) { @Override public void clientTick() {} }; }
        @Override public boolean isPushable() { return false; }
        @Override public void push(double x, double y, double z) {}
        @Override protected void doPush(Entity e) {}
        @Override public void knockback(double s, double x, double z) {}
        @Override public int getAmbientSoundInterval() { return 360; }
        @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("Regrow", pearl() ? 0 : Math.max(1, regrow)); }
        @Override public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            regrow = tag.getInt("Regrow");
            entityData.set(BARE, regrow > 0);
        }
    }

    /** All leaves and curiosity: comes to see who is swimming there, circles you for a while and carries you along in its wake. */
    public static final class Silkfin extends WildAnimal {
        private int fright, bored = 100;
        public Silkfin(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.SILKFIN); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(1, new Company());
            goalSelector.addGoal(2, new Goals.Pause(this, "idle_rest", 700, 400, 1000, a -> isInWater() && level().isNight()));
            goalSelector.addGoal(3, new Cruise(this, 0.8, 12, 30) {
                @Override public boolean canUse() { return fright > 0 && !still() && free() && !getMoveControl().hasWanted() || super.canUse(); }
                @Override public void start() {
                    super.start();
                    if (fright > 0 && getMoveControl().hasWanted()) getMoveControl().setWantedPosition(getMoveControl().getWantedX(), getMoveControl().getWantedY(), getMoveControl().getWantedZ(), 2.4);
                }
            });
            goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10f));
        }
        @Override protected void serverTick() {
            if (hurtTime > 0) {
                if (fright == 0) getMoveControl().setWantedPosition(getX(), getY(), getZ(), 1);         // drop the leisurely trip, dart off now
                fright = 120;
                bored = 2400;
            }
            if (fright > 0) fright--;
            if (bored > 0) bored--;
            if (!isInWater()) {
                if (pose() != null) pose(null);
                if (onGround() && beat % 14 == 0) {                                   // stranded: hops, and with luck back into the water
                    setDeltaMovement((random.nextDouble() - 0.5) * 0.4, 0.38, (random.nextDouble() - 0.5) * 0.4);
                    playSound(SoundEvents.COD_FLOP, 0.6f, 0.8f);
                }
            } else if (calm > 200 && action() == null && pose() == null && random.nextInt(900) == 0) dance();
        }
        private void dance() { act("special"); playSound(sound("entity.silkfin.dance"), 0.8f, getVoicePitch()); }
        @Override public boolean still() { return posed("idle_rest"); }
        @Override public int getAmbientSoundInterval() { return 300; }
        @Override protected void playStepSound(BlockPos pos, BlockState state) {}
        @Override protected float getSoundVolume() { return 0.7f; }

        private final class Company extends Goal {
            private Player who;
            private int left, age;
            private double angle;
            Company() { setFlags(EnumSet.of(Flag.MOVE)); }
            private boolean feeds(Player p) { return eats(p.getMainHandItem()) || eats(p.getOffhandItem()); }
            private boolean welcome(@Nullable Player p) { return p != null && p.isAlive() && !p.isSpectator() && p.isInWater() && p.level() == level() && distanceToSqr(p) < 24 * 24; }
            @Override public boolean canUse() {
                if (still() || !isInWater() || fright > 0 || inLove()) return false;
                who = level().getNearestPlayer(Silkfin.this, 16);
                if (bored > 0 && !(who != null && feeds(who))) return false;
                return welcome(who) && getSensing().hasLineOfSight(who);
            }
            @Override public boolean canContinueToUse() { return --left > 0 && fright == 0 && !inLove() && isInWater() && welcome(who); }
            @Override public void start() { left = 400 + random.nextInt(400); age = 0; angle = Math.atan2(getZ() - who.getZ(), getX() - who.getX()); if (action() == null) dance(); }
            @Override public void stop() { who = null; bored = 900 + random.nextInt(1800); }
            @Override public boolean requiresUpdateEveryTick() { return true; }
            @Override public void tick() {
                getLookControl().setLookAt(who, 20f, 20f);
                angle += 0.028;
                if (++age % 5 == 0) {
                    double r = feeds(who) ? 2.1 : 4.6;                                    // within reach of a hand with silk kelp in it
                    Vec3 p = new Vec3(who.getX() + Math.cos(angle) * r, who.getY() + 0.6 + Math.sin(angle * 0.6) * (r > 3 ? 1.3 : 0.4), who.getZ() + Math.sin(angle) * r);
                    if (water(level(), BlockPos.containing(p))) getMoveControl().setWantedPosition(p.x, p.y, p.z, distanceToSqr(who) > 100 ? 2.0 : 1.3);
                }
                if (age % 40 == 0 && distanceToSqr(who) < 64) who.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100, 0, true, false, true), Silkfin.this);
            }
        }
    }
}