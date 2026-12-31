package agentcraft.dreamland.expansion.wild;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;

import agentcraft.dreamland.expansion.registry.ExItems;
import agentcraft.dreamland.expansion.registry.ExParticles;
import agentcraft.dreamland.expansion.registry.ExSounds;
import com.github.dragoni7.dreamland.core.registry.DreamlandBlocks;
import com.github.dragoni7.dreamland.core.registry.DreamlandEffects;
import com.github.dragoni7.dreamland.core.registry.DreamlandEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.IForgeShearable;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.registries.ForgeRegistries;

/** The eleven creatures of 2.0 (those of 2.1: Dreamers). None of them attacks a player who leaves it alone (hive drones defend an antagonized hive). */
public final class Creatures {
    private Creatures() {}

    public static WildAnimal create(Kind kind, EntityType<? extends WildAnimal> type, Level level) {
        return switch (kind) {
            case MOLDMANE -> new Moldmane(type, level);
            case STILTWALKER -> new Stiltwalker(type, level);
            case GLASSWING -> new Glasswing(type, level);
            case GEMFOWL -> new Gemfowl(type, level);
            case MIREHORN -> new Mirehorn(type, level);
            case BONEPICKER -> new Bonepicker(type, level);
            case HIVE_DRONE -> new HiveDrone(type, level);
            case JELLYPOT -> new Jellypot(type, level);
            case HIVE_QUEEN -> new HiveQueen(type, level);
            case GILDCRAB -> new Gildcrab(type, level);
            case GILT_LION -> new GiltLion(type, level);
            case DAWNHART -> new Dreamers.Dawnhart(type, level);
            case FLURRY -> new Dreamers.Flurry(type, level);
            case MOONBELL -> new Dreamers.Moonbell(type, level);
            case PEARLMAW -> new Dreamers.Pearlmaw(type, level);
            case SILKFIN -> new Dreamers.Silkfin(type, level);
        };
    }

    static Item item(String id) { return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)); }

    static void puff(WildAnimal a, ParticleOptions what, double height, int count, double spread, double speed) {
        if (a.level() instanceof ServerLevel s) s.sendParticles(what, a.getX(), a.getY() + a.getBbHeight() * height, a.getZ(), count, spread, spread * 0.5, spread, speed);
    }

    // ================================================================== Toxic Jungle

    /** A walking mold garden. Shears take the spore puffs from its back; they grow again. Hit it and it coughs spores at you. */
    public static final class Moldmane extends WildAnimal implements IForgeShearable {
        private static final EntityDataAccessor<Boolean> SHORN = SynchedEntityData.defineId(Moldmane.class, EntityDataSerializers.BOOLEAN);
        private static final int REGROW = 6000;
        private int regrow, cough, shake = 600, burst = -1;
        public Moldmane(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.MOLDMANE); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new Goals.Hunt(this, 1.6));
            goalSelector.addGoal(4, new Goals.Pause(this, "graze", 200, 120, 320, null));
            goalSelector.addGoal(4, new Goals.Pause(this, "idle_rest", 700, 400, 900, null));
            goalSelector.addGoal(5, new Goals.Stroll(this, 1.0, 120, null));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
        }
        @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(SHORN, false); }
        public boolean shorn() { return entityData.get(SHORN); }
        @Override public int regrowing() { return shorn() ? regrow : 0; }
        @Override public boolean isShearable(ItemStack tool, Level l, BlockPos p) { return isAlive() && !shorn() && !isBaby(); }
        @Override public List<ItemStack> onSheared(@Nullable Player player, ItemStack tool, Level l, BlockPos p, int fortune) {
            if (l.isClientSide) return Collections.emptyList();
            entityData.set(SHORN, true);
            regrow = REGROW + random.nextInt(REGROW);
            playSound(SoundEvents.SHEEP_SHEAR, 1f, 0.8f);
            playSound(ExSounds.SPORE_PUFF_BURST.get(), 0.8f, 0.8f);
            puff(this, ExParticles.SPORE_CLOUD.get(), 1.0, 14, 0.8, 0.02);
            List<ItemStack> out = new ArrayList<>();
            out.add(new ItemStack(item("dreamland:spore_puff"), 2 + random.nextInt(3) + fortune));
            out.add(new ItemStack(item("dreamland:white_mold_carpet"), 1 + random.nextInt(2)));
            return out;
        }
        @Override public boolean hurt(DamageSource source, float amount) {
            boolean hit = super.hurt(source, amount);
            if (hit && isAlive() && !level().isClientSide && cough <= 0 && !shorn() && source.getEntity() instanceof LivingEntity e && distanceToSqr(e) < 36) {
                cough = 100;
                puff(this, ExParticles.SPORE_CLOUD.get(), 0.9, 24, 1.2, 0.04);
                playSound(ExSounds.SPORE_PUFF_BURST.get(), 1.2f, 0.6f);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
            }
            return hit;
        }
        @Override protected void serverTick() {
            if (cough > 0) cough--;
            if (shorn() && --regrow <= 0) entityData.set(SHORN, false);
            if (burst >= 0 && burst-- == 0) {
                puff(this, ExParticles.SPORE_CLOUD.get(), 1.0, shorn() || isBaby() ? 5 : 26, isBaby() ? 0.5 : 1.1, 0.05);
                playSound(ExSounds.SPORE_PUFF_BURST.get(), 0.9f, 0.7f);
            }
            if (--shake <= 0 && calm > 100 && action() == null && pose() == null) { shake = 700 + random.nextInt(1200); act("special"); burst = 28; }
        }
        @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.MOSS_STEP, 0.6f, 0.5f); }
        @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("Regrow", shorn() ? regrow : 0); }
        @Override public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            regrow = tag.getInt("Regrow");
            entityData.set(SHORN, regrow > 0);
        }
    }

    /** Five blocks tall and silent. Browses the crowns, folds up to sleep by day, and answers somebody who stands still and sneaks. */
    public static final class Stiltwalker extends WildAnimal {
        private int flare = 300, answered;
        public Stiltwalker(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.STILTWALKER); setMaxUpStep(2.1f); }
        /** Takes the place of the method RyoamicLights adds to every entity: the light comes from the pod under the body, not from the eyes (client.LanternLight). */
        public double ryoamicLights$getDynamicLightY() { return getY() + getBbHeight() * 0.46; }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new PanicGoal(this, 1.7) { @Override public boolean canUse() { return !still() && super.canUse(); } });
            goalSelector.addGoal(4, new Goals.Pause(this, "browse", 180, 140, 320, a -> canopyAbove()));
            goalSelector.addGoal(4, new Goals.Pause(this, "idle_rest", 900, 600, 1600, a -> level().isDay()));
            goalSelector.addGoal(5, new Goals.Stroll(this, 1.0, 70, null));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 14f));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        }
        private boolean canopyAbove() {
            BlockPos p = blockPosition().above(5);
            for (int i = 0; i < 8; i++) {
                BlockState s = level().getBlockState(p.offset(random.nextInt(7) - 3, random.nextInt(4), random.nextInt(7) - 3));
                if (s.is(BlockTags.LEAVES) || s.is(DreamlandBlocks.WHITE_MOLD.block().get()) || s.is(DreamlandBlocks.BLACK_MOLD.block().get())) return true;
            }
            return false;
        }
        @Override protected void serverTick() {
            if (answered > 0) answered--;
            if (acting("special") && beat % 4 == 0) puff(this, ExParticles.DRIFTING_SPORE.get(), 0.66, 5, 0.7, 0.03);
            if (action() != null || posed("idle_rest") || hurtTime > 0) return;
            boolean call = false;
            if (answered <= 0 && beat % 10 == 0) {
                Player p = level().getNearestPlayer(this, 12);
                if (p != null && p.isSteppingCarefully() && !p.isSpectator()) { call = true; answered = 400; getLookControl().setLookAt(p, 30f, 30f); }
            }
            if (--flare <= 0 && calm > 100) { flare = 900 + random.nextInt(1500); call |= level().isNight(); }
            if (call) { getNavigation().stop(); pose(null); act("special"); playSound(sound("entity.stiltwalker.flare"), 1.4f, getVoicePitch()); }
        }
        @Override public EntityDimensions getDimensions(Pose p) { return posed("idle_rest") ? EntityDimensions.scalable(1.4f, 1.7f).scale(getScale()) : super.getDimensions(p); }
        @Override public int getMaxFallDistance() { return 6; }
        @Override public int getAmbientSoundInterval() { return 420; }
        @Override protected float getSoundVolume() { return 1.6f; }
        @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.MOSS_STEP, 0.25f, 0.8f); }
    }

    // ================================================================== Jeweled Forest

    /** Stained glass on wings. Keeps to its swarm, sits on flowers, and is gone when you come running. */
    public static final class Glasswing extends WildAnimal {
        private int perchTicks;
        /** Whose flower it sits on, or is on its way to. */
        private Player host;
        private Vec3 hostWas = Vec3.ZERO;
        private boolean sits;
        public Glasswing(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.GLASSWING); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(1, new Goals.Still(this));
            goalSelector.addGoal(2, new Goals.Visit(this, 60, 0.9, this::hand, () -> {
                if (host == null || !offers(host) || distanceToSqr(petal(host)) > 4 || !roomy(petal(host))) { host = null; return; }
                sits = true;
                hostWas = host.position();
                perchTicks = 300 + random.nextInt(500);
                pose("perch");
            }));
            goalSelector.addGoal(2, new Goals.Visit(this, 220, 0.9, this::flower, () -> { perchTicks = 160 + random.nextInt(300); pose("perch"); if (random.nextInt(3) == 0) act("special"); }));
            goalSelector.addGoal(3, new Goals.Roam(this, 1.0, 8, 6) {
                { highest = 9; }
                @Override protected Vec3 pick() {
                    if (random.nextInt(3) != 0) return super.pick();
                    Glasswing friend = level().getNearestEntity(Glasswing.class, net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat().ignoreLineOfSight().range(24),
                        Glasswing.this, getX(), getY(), getZ(), getBoundingBox().inflate(24, 10, 24));
                    if (friend == null || distanceToSqr(friend) < 25) return super.pick();
                    Vec3 p = friend.position().add(random.nextGaussian() * 2, random.nextDouble() * 2, random.nextGaussian() * 2);
                    return fits(p) && seen(p) ? p : super.pick();
                }
            });
        }
        /** The top of a flower nearby, or null: looks straight down at a few spots around it, from any height it flies at. */
        private @Nullable Vec3 flower() {
            for (int i = 0; i < 16; i++) {
                BlockPos p = blockPosition().offset(random.nextInt(17) - 8, 1, random.nextInt(17) - 8);
                if (!level().isLoaded(p)) continue;
                for (int down = 0; down < 14 && level().isLoaded(p) && level().getBlockState(p).isAir(); down++) p = p.below();
                if (!level().isLoaded(p)) continue;
                BlockState s = level().getBlockState(p);
                if (!s.is(BlockTags.FLOWERS) && !s.is(DreamlandBlocks.OPALINE_MARIGOLD.block().get()) && !s.is(DreamlandBlocks.FLOWERING_UNDERGROWTH.block().get())) continue;
                if (!level().getBlockState(p.above()).isAir()) continue;
                return new Vec3(p.getX() + 0.5, p.getY() + Math.max(0.55, s.getShape(level(), p).max(Direction.Axis.Y)), p.getZ() + 0.5);
            }
            return null;
        }
        private static boolean blossom(ItemStack s) { return s.is(net.minecraft.tags.ItemTags.FLOWERS) || s.is(DreamlandBlocks.OPALINE_MARIGOLD.item().get()); }
        /** Somebody with a flower in the hand, who neither runs nor swings it about. */
        private static boolean offers(Player p) { return p.isAlive() && !p.isSpectator() && (blossom(p.getMainHandItem()) || blossom(p.getOffhandItem())) && !p.isSprinting() && !p.swinging && !p.isPassenger() && !p.isInWater(); }
        /** Where the flower is, a little in front of whoever holds it. */
        private static Vec3 petal(Player p) {
            boolean right = blossom(p.getMainHandItem()) == (p.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT);
            Vec3 ahead = Vec3.directionFromRotation(0, p.getYRot()), side = new Vec3(-ahead.z, 0, ahead.x).scale(right ? 0.42 : -0.42);
            return p.getEyePosition().add(ahead.scale(0.85)).add(side).add(0, -0.42, 0);
        }
        private @Nullable Vec3 hand() {
            if (!friendships()) return null;
            Player p = level().getNearestPlayer(getX(), getY(), getZ(), 12, e -> e instanceof Player q && offers(q));
            if (p == null || !level().getEntitiesOfClass(Glasswing.class, p.getBoundingBox().inflate(3), g -> g != this && g.host == p && g.sits).isEmpty()) return null;
            if (!roomy(petal(p))) return null;
            host = p;
            return petal(p);
        }
        /** Folded wings: small enough to sit beside a face without being in the way of what its owner looks at. */
        private static final EntityDimensions FOLDED = EntityDimensions.scalable(0.4f, 0.4f);
        @Override public EntityDimensions getDimensions(Pose p) { return posed("perch") ? FOLDED : super.getDimensions(p); }
        /** Whoever holds the flower may stand right in front of a wall. */
        private boolean roomy(Vec3 at) { return level().noCollision(this, FOLDED.makeBoundingBox(at).inflate(0.05)); }
        private void leave() { host = null; sits = false; pose(null); setDeltaMovement(0, 0.22, 0); }
        @Override public boolean still() { return posed("perch"); }
        @Override protected void serverTick() {
            if (!posed("perch")) { sits = false; return; }
            setDeltaMovement(Vec3.ZERO);
            if (sits) {
                if (host == null || host.isRemoved() || host.level() != level() || !offers(host) || host.position().distanceToSqr(hostWas) > 0.05 || --perchTicks <= 0 || hurtTime > 0) { leave(); return; }
                hostWas = host.position();
                Vec3 at = petal(host);
                if (!roomy(at)) { leave(); return; }
                setPos(at.x, at.y, at.z);
                setYRot(host.getYRot() + 150f);
                yBodyRot = yHeadRot = getYRot();
                return;
            }
            Player p = beat % 5 == 0 ? level().getNearestPlayer(this, 2.6) : null;
            boolean fright = p != null && !p.isSpectator() && !p.isSteppingCarefully();
            if (--perchTicks <= 0 || hurtTime > 0 || fright) { pose(null); setDeltaMovement(0, 0.22, 0); }
        }
        @Override public void playAmbientSound() {}
        @Override protected void playStepSound(BlockPos pos, BlockState state) {}
        @Override public boolean isPushable() { return false; }
        @Override protected void doPush(net.minecraft.world.entity.Entity e) {}
    }

    /** A peafowl whose train is set with opals. Opens it for its own kind and for you, and loses a feather now and then. */
    public static final class Gemfowl extends WildAnimal {
        private int moult, show = 400;
        public Gemfowl(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.GEMFOWL); moult = 6000 + random.nextInt(9000); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new PanicGoal(this, 1.6));
            goalSelector.addGoal(4, new Goals.Pause(this, "peck", 120, 70, 200, null));
            goalSelector.addGoal(4, new Goals.Pause(this, "idle_rest", 700, 300, 800, a -> level().isNight()));
            goalSelector.addGoal(5, new Goals.Stroll(this, 1.0, 80, null));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        }
        @Override protected void serverTick() {
            Vec3 v = getDeltaMovement();
            if (!onGround() && v.y < 0 && !isInWater()) setDeltaMovement(v.multiply(1, 0.62, 1));
            if (isBaby()) return;                                     // no train yet, nothing to show and nothing to lose
            if (--moult <= 0) { moult = 9000 + random.nextInt(9000); spawnAtLocation(ExItems.GEM_FEATHER.get()); playSound(SoundEvents.CHICKEN_EGG, 0.6f, 1.4f); }
            if (--show > 0 || beat % 20 != 0 || calm < 120 || action() != null || pose() != null || level().isNight()) return;
            boolean public_ = level().getNearestPlayer(this, 11) != null
                || !level().getEntitiesOfClass(Gemfowl.class, getBoundingBox().inflate(9), g -> g != this).isEmpty();
            show = 200 + random.nextInt(500);
            if (!public_) return;
            show += 700;
            getNavigation().stop();
            act("special");
            playSound(sound("entity.gemfowl.display"), 1.1f, getVoicePitch());
        }
        @Override public boolean still() { return acting("special"); }
        @Override protected String gait() { return !onGround() && !isInWater() && getY() - yo < -0.06 ? "flap" : super.gait(); }
        @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }
        @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("Moult", moult); }
        @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Moult")) moult = tag.getInt("Moult"); }
        @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.CHICKEN_STEP, 0.15f, 1f); }
    }

    // ================================================================== Tar Deltas

    /** Loves tar and hates being poked. */
    public static final class Mirehorn extends WildAnimal {
        private int shake = -1;
        private boolean dirty;
        public Mirehorn(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.MIREHORN); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new Goals.Hunt(this, 1.9));
            goalSelector.addGoal(4, new Goals.Pause(this, "wallow", 60, 300, 800, a -> inMire()));
            goalSelector.addGoal(4, new Goals.Pause(this, "graze", 220, 120, 300, null));
            goalSelector.addGoal(4, new Goals.Pause(this, "idle_rest", 900, 300, 800, null));
            goalSelector.addGoal(5, new Goals.Visit(this, 400, 1.0, this::mire, () -> {}));
            goalSelector.addGoal(6, new Goals.Stroll(this, 1.0, 110, null));
            goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10f));
            goalSelector.addGoal(8, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        }
        private static boolean tarry(BlockState s) {
            return s.is(DreamlandBlocks.TAR_MUD.block().get()) || ForgeRegistries.BLOCKS.getKey(s.getBlock()).equals(TAR);
        }
        private static final ResourceLocation TAR = new ResourceLocation("dreamland", "tar");
        private boolean inMire() { return tarry(level().getBlockState(blockPosition())) || tarry(level().getBlockState(blockPosition().below())); }
        private @Nullable Vec3 mire() {
            for (int i = 0; i < 24; i++) {
                BlockPos p = blockPosition().offset(random.nextInt(25) - 12, random.nextInt(7) - 4, random.nextInt(25) - 12);
                if (!level().isLoaded(p) || !level().getBlockState(p.above()).isAir()) continue;
                BlockState s = level().getBlockState(p);
                if (s.is(DreamlandBlocks.TAR_MUD.block().get())) return Vec3.atBottomCenterOf(p.above());
                if (i < 14 || !tarry(s)) continue;                       // open tar: no path leads there, only to its edge
                for (Direction d : Direction.Plane.HORIZONTAL)
                    if (level().getBlockState(p.relative(d)).isFaceSturdy(level(), p.relative(d), Direction.UP) && level().getBlockState(p.relative(d).above()).isAir()) return Vec3.atBottomCenterOf(p.relative(d).above());
            }
            return null;
        }
        @Override public boolean canBeAffected(MobEffectInstance e) { return e.getEffect() != DreamlandEffects.TARRED.get() && super.canBeAffected(e); }
        @Override public boolean isPushedByFluid() { return false; }
        private static boolean tar(net.minecraftforge.fluids.FluidType type) { return type == com.github.dragoni7.dreamland.core.registry.DreamlandFluids.TAR_FLUID_TYPE.get(); }
        @Override public boolean canDrownInFluidType(net.minecraftforge.fluids.FluidType type) { return !tar(type) && super.canDrownInFluidType(type); }
        @Override public boolean canSwimInFluidType(net.minecraftforge.fluids.FluidType type) { return tar(type) || super.canSwimInFluidType(type); }
        @Override protected void serverTick() {
            if (posed("wallow")) { dirty = true; if (beat % 24 == 0) splash(4); return; }
            if (shake >= 0) {
                shake--;
                if (shake < 34 && shake > 8 && shake % 4 == 0) { splash(9); playSound(SoundEvents.SLIME_BLOCK_BREAK, 0.6f, 0.7f); }
                return;
            }
            if (dirty && action() == null && pose() == null && getTarget() == null) { dirty = false; shake = rig.ticks("special"); getNavigation().stop(); act("special"); }
        }
        private void splash(int n) { puff(this, new BlockParticleOption(ParticleTypes.BLOCK, DreamlandBlocks.DRIED_TAR.block().get().defaultBlockState()), 0.5, n, 1.3, 0.15); }
        @Override protected void strike(LivingEntity t) {
            if (!reaches(t, 0.9) || !doHurtTarget(t)) return;
            Vec3 d = t.position().subtract(position()).normalize();
            t.push(d.x * 0.9, 0.55, d.z * 0.9);
            t.hurtMarked = true;
            playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1f, 0.6f);
        }
        @Override protected boolean carries() { return super.carries() && !posed("wallow") && shake < 0 && !isInWater(); }
        @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.RAVAGER_STEP, isBaby() ? 0.12f : 0.3f, isBaby() ? 1.2f : 0.75f); }
    }

    /** Hangs in the sky over the bones; comes down for meat and bones that lie about. */
    public static final class Bonepicker extends WildAnimal {
        private int groundTicks, eat;
        private Vec3 centre;
        private Mirehorn ride;
        private boolean riding;
        private double angle = random.nextDouble() * Math.PI * 2, round = 13 + random.nextInt(9), up = 13 + random.nextInt(10);
        private final int way = random.nextBoolean() ? 1 : -1;
        public Bonepicker(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.BONEPICKER); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(1, new Goals.Still(this));
            goalSelector.addGoal(2, new Goals.Hunt(this, 1.3));
            goalSelector.addGoal(3, new Goals.Visit(this, 40, 0.9, this::carrion, () -> { settle(300); eat = 50; }));
            goalSelector.addGoal(4, new Goals.Visit(this, 260, 0.9, this::back, () -> {
                if (ride == null || !ride.hasRoom() || distanceToSqr(ride) > 25 || !startRiding(ride)) { ride = null; return; }
                riding = true;
                settle(500 + random.nextInt(900));
            }));
            goalSelector.addGoal(4, new Goals.Land(this, 500, 700, () -> settle(300 + random.nextInt(500))));
            goalSelector.addGoal(5, new Goals.Roam(this, 0.8, 20, 2) {
                { lowest = 7; highest = 40; }
                @Override protected Vec3 pick() {
                    if (centre == null || centre.distanceToSqr(getX(), centre.y, getZ()) > 60 * 60) centre = position();
                    for (int i = 0; i < 6; i++) {
                        angle += way * (0.55 + i * 0.35);
                        double x = centre.x + Math.cos(angle) * round, z = centre.z + Math.sin(angle) * round;
                        double y = level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) + up;
                        Vec3 p = new Vec3(x, Mth.clamp(y, getY() - 6, getY() + 5), z);
                        if (seen(p)) return p;
                    }
                    centre = null;
                    return super.pick();
                }
            });
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
        }
        private void settle(int ticks) { groundTicks = ticks; pose("perch"); }
        /** The back of a Mirehorn that stands about: a good place to look for ticks. */
        private @Nullable Vec3 back() {
            if (!friendships()) return null;
            List<Mirehorn> l = level().getEntitiesOfClass(Mirehorn.class, getBoundingBox().inflate(28, 36, 28), m -> m.hasRoom() && (m.pose() != null || m.getNavigation().isDone()));
            if (l.isEmpty()) return null;
            ride = l.get(random.nextInt(l.size()));
            Vec3 at = ride.seat(ride.getPassengers().size()).add(0, 0.1, 0);
            return level().noCollision(this, getDimensions(getPose()).makeBoundingBox(at)) ? at : null;
        }
        private void takeOff() {
            if (aboard()) stopRiding();
            riding = false;
            ride = null;
            pose(null);
            stopAction();
            centre = null;
            setDeltaMovement(getDeltaMovement().add(0, 0.5, 0));
            playSound(SoundEvents.PHANTOM_FLAP, 0.8f, 1.1f);
        }
        private @Nullable Vec3 carrion() {
            ItemEntity e = food(22);
            return e == null || !e.onGround() ? null : e.position().add(0, 0.05, 0);
        }
        private @Nullable ItemEntity food(double r) {
            if (!ForgeEventFactory.getMobGriefingEvent(level(), this)) return null;
            List<ItemEntity> l = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(r, 34, r), e -> !e.hasPickUpDelay() && wanted(e.getItem()));
            return l.isEmpty() ? null : l.get(random.nextInt(l.size()));
        }
        private boolean wanted(ItemStack s) {
            if (s.is(Items.BONE) || s.is(Items.ROTTEN_FLESH)) return true;
            net.minecraft.world.food.FoodProperties f = s.isEdible() ? s.getFoodProperties(this) : null;
            return f != null && f.isMeat();
        }
        @Override public boolean still() { return posed("perch") || posed("peck"); }
        @Override protected String quirkPose() { return "perch"; }                      // it dozes off standing, never in the air
        @Override protected void serverTick() {
            if (!still()) return;
            if (riding && !aboard()) { takeOff(); return; }                              // its ride went off without it
            riding = aboard();
            if (riding && posed("peck") && beat % 60 == 0 && getVehicle() instanceof Mirehorn m) m.heal(1f);
            setDeltaMovement(0, onGround() ? 0 : -0.12, 0);
            Player p = beat % 5 == 0 ? level().getNearestPlayer(this, 5.0) : null;
            boolean fright = p != null && !p.isSpectator() && !p.isSteppingCarefully();
            if (eat > 0 && --eat == 0) {
                ItemEntity e = food(2.2);
                if (e != null) {
                    puff(this, new ItemParticleOption(ParticleTypes.ITEM, e.getItem()), 0.2, 8, 0.3, 0.05);
                    e.getItem().shrink(1);
                    if (e.getItem().isEmpty()) e.discard();
                    playSound(SoundEvents.PARROT_EAT, 1f, 0.6f);
                    heal(4f);
                    eat = 40;
                }
            }
            if (action() == null && beat % 20 == 0) {
                if (posed("perch") && (eat > 0 || random.nextInt(10) == 0)) pose("peck");
                else if (posed("peck") && eat <= 0 && random.nextInt(4) == 0) pose("perch");
                else if (posed("perch") && random.nextInt(16) == 0) act("special");
            }
            if (--groundTicks <= 0 || hurtTime > 0 || fright) takeOff();
        }
        /** Three beats, then a long glide; climbing takes beats. */
        @Override protected String gait() {
            if (seenSpeed() < 0.9f) return "idle";
            return getY() - yo > 0.05 || (tickCount + getId() * 37) % 170 < 50 ? "fly" : "glide";
        }
        @Override protected float getSoundVolume() { return 1.6f; }
        @Override public int getAmbientSoundInterval() { return 400; }
    }

    // ================================================================== Hive

    /** Fills its belly at one jelly cluster and empties it at another; now and then a new cluster grows from that. */
    public static final class HiveDrone extends WildAnimal {
        private static final EntityDataAccessor<Byte> LOAD = SynchedEntityData.defineId(HiveDrone.class, EntityDataSerializers.BYTE);
        private float shown = 0.5f, shownO = 0.5f;
        private int tend, angry;
        private BlockPos work;
        public HiveDrone(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.HIVE_DRONE); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(1, new Goals.Still(this));
            goalSelector.addGoal(2, new Goals.Hunt(this, 1.5));
            goalSelector.addGoal(3, new Goals.Visit(this, 70, 0.9, this::jelly, () -> { tend = 60; pose("tend"); }));
            goalSelector.addGoal(4, new Goals.Land(this, 300, 500, () -> { tend = -(100 + random.nextInt(160)); pose("perch"); }));
            goalSelector.addGoal(5, new Goals.Roam(this, 1.0, 10, 16));
            targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
            targetSelector.addGoal(2, Goals.prey(this, Player.class, 10, t -> t.hasEffect(DreamlandEffects.ANTAGONIZED.get()) && distanceToSqr(t) < 14 * 14));
        }
        @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(LOAD, (byte) 50); }
        public float load(float partial) { return Mth.lerp(partial, shownO, shown); }
        @Override protected void clientTick() { super.clientTick(); shownO = shown; shown += (entityData.get(LOAD) / 100f - shown) * 0.06f; }
        private static boolean jelly(BlockState s) {
            return s.is(DreamlandBlocks.HIVE_JELLY_CLUSTER.block().get()) || s.is(DreamlandBlocks.INFESTED_HIVE_JELLY_CLUSTER.block().get()) || s.is(DreamlandBlocks.HIVE_BLOCK_WITH_JELLY.block().get());
        }
        private @Nullable Vec3 jelly() {
            for (int i = 0; i < 260; i++) {                                    // clusters are few in 5700 blocks; asked every few seconds only
                BlockPos p = blockPosition().offset(random.nextInt(21) - 10, random.nextInt(13) - 6, random.nextInt(21) - 10);
                if (!level().isLoaded(p) || !jelly(level().getBlockState(p))) continue;
                for (Direction d : Direction.values()) {
                    if (d == Direction.DOWN || !level().getBlockState(p.relative(d)).isAir() || !level().getBlockState(p.relative(d).above()).isAir()) continue;
                    work = p;
                    return Vec3.atCenterOf(p).add(Vec3.atLowerCornerOf(d.getNormal()).scale(d == Direction.UP ? 0.8 : 0.92)).subtract(0, 0.35, 0);
                }
            }
            return null;
        }
        @Override public boolean still() { return posed("perch") || posed("tend"); }
        /** Players: only while the hive is antagonized, or for a quarter of a minute after somebody struck or called this one. */
        @Override public boolean canAttack(LivingEntity t) {
            return super.canAttack(t) && (!(t instanceof Player) || angry > 0 || t == getLastHurtByMob() || t.hasEffect(DreamlandEffects.ANTAGONIZED.get()));
        }
        @Override protected void serverTick() {
            if (angry > 0) angry--;
            if (posed("perch")) {
                setDeltaMovement(0, onGround() ? 0 : -0.06, 0);
                if (++tend >= 0 || hurtTime > 0 || getTarget() != null) { pose(null); setDeltaMovement(0, 0.2, 0); }
            } else if (posed("tend")) {
                setDeltaMovement(getDeltaMovement().scale(0.6));
                if (work != null) lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(work));
                boolean fills = entityData.get(LOAD) < 50 && tend > 0;
                if (beat % 6 == 0) puff(this, ExParticles.HIVE_DUST.get(), 0.5, 2, 0.2, 0.01);
                if (--tend <= 0 || hurtTime > 0 || getTarget() != null) {
                    pose(null);
                    if (tend <= 0) { if (fills || entityData.get(LOAD) < 50) entityData.set(LOAD, (byte) 100); else { entityData.set(LOAD, (byte) 5); grow(); } }
                    playSound(ExSounds.LARVA_TEND.get(), 0.6f, 1.3f);
                }
            }
        }
        /** One delivery in six leaves a new cluster on hive floor close by, unless there are plenty already. */
        private void grow() {
            if (work == null || random.nextInt(6) != 0 || !ForgeEventFactory.getMobGriefingEvent(level(), this)) return;
            Block cluster = DreamlandBlocks.HIVE_JELLY_CLUSTER.block().get();
            int have = 0;
            for (BlockPos p : BlockPos.betweenClosed(work.offset(-5, -3, -5), work.offset(5, 3, 5))) if (level().getBlockState(p).is(cluster)) have++;
            if (have >= 7) return;
            for (int i = 0; i < 12; i++) {
                BlockPos p = work.offset(random.nextInt(7) - 3, random.nextInt(3) - 1, random.nextInt(7) - 3);
                if (level().getBlockState(p).isAir() && level().getBlockState(p.below()).is(DreamlandBlocks.HIVE_BLOCK.block().get())) { level().setBlockAndUpdate(p, cluster.defaultBlockState()); return; }
            }
        }
        @Override public void setTarget(@Nullable LivingEntity t) {
            if (t != null && getTarget() == null && !level().isClientSide && isAlive()) { pose(null); act("special"); angry = 300; }
            super.setTarget(t);
        }
        @Override protected float getSoundVolume() { return 0.35f; }
        @Override public int getAmbientSoundInterval() { return 90; }
        @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putByte("Load", entityData.get(LOAD)); }
        @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("Load")) entityData.set(LOAD, tag.getByte("Load")); }
    }

    /** The hive's pantry: hangs from the ceiling, full of light. A bare hand gets it to spare some jelly; it fills up again. */
    public static final class Jellypot extends WildAnimal {
        private static final EntityDataAccessor<Boolean> EMPTY = SynchedEntityData.defineId(Jellypot.class, EntityDataSerializers.BOOLEAN);
        private int refill, fallen = -1, drop;
        public Jellypot(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.JELLYPOT); }
        @Override protected void registerGoals() {}
        @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(EMPTY, false); }
        @Override public boolean lit() { return isAlive() && !entityData.get(EMPTY); }
        @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance d, MobSpawnType r, @Nullable SpawnGroupData g, @Nullable CompoundTag tag) {
            BlockPos top = ceiling(l, blockPosition(), 24);
            if (top != null) setPos(top.getX() + 0.5, top.getY() - getBbHeight() - 0.02, top.getZ() + 0.5);
            return super.finalizeSpawn(l, d, r, g, tag);
        }
        private boolean holds() {
            BlockPos p = BlockPos.containing(getX(), getY() + getBbHeight() + 0.2, getZ());
            return !level().isLoaded(p) || !level().getBlockState(p).getCollisionShape(level(), p).isEmpty();
        }
        @Override public boolean still() { return true; }
        @Override public void push(double x, double y, double z) {}
        @Override public boolean isPushable() { return false; }
        @Override protected void doPush(net.minecraft.world.entity.Entity e) {}
        @Override public void knockback(double s, double x, double z) {}
        @Override protected void serverTick() {
            if (fallen < 0) {
                setDeltaMovement(Vec3.ZERO);
                if (beat % 10 == 0 && !holds()) { fallen = 0; playSound(sound("entity.jellypot.hurt"), 1f, 0.8f); }
            } else if (fallen < 80) {                                              // lost its grip: down it goes, then up again on a thread
                setDeltaMovement(0, onGround() ? 0 : Math.max(getDeltaMovement().y - 0.06, -0.7), 0);
                if (onGround() || fallen > 0) fallen++;
            } else {
                setDeltaMovement(0, 0.12, 0);
                if (holds() && !level().noCollision(this, getBoundingBox().move(0, 0.15, 0))) { fallen = -1; setDeltaMovement(Vec3.ZERO); }
                else if (++fallen > 420) { fallen = -1; kill(); }
            }
            if (drop > 0 && --drop == 0 && level() instanceof ServerLevel s)              // the clip lets the jelly go after a second
                s.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(item("dreamland:hive_jelly"))), getX(), getY() - 0.1, getZ(), 6, 0.08, 0.1, 0.08, 0.02);
            if (entityData.get(EMPTY)) {
                if (action() == null && !posed("drained")) pose("drained");
                if (--refill <= 0) { entityData.set(EMPTY, false); pose(null); act("fill"); }
            }
        }
        @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty() || entityData.get(EMPTY) || !isAlive()) return super.mobInteract(player, hand);
            if (!level().isClientSide) {
                entityData.set(EMPTY, true);
                refill = 4800 + random.nextInt(4800);
                act("special");
                drop = 20;
                playSound(ExSounds.ROYAL_JELLY_FILL.get(), 1f, 0.9f);
                ItemStack jelly = new ItemStack(item("dreamland:hive_jelly"), 1 + random.nextInt(2));
                if (!player.getInventory().add(jelly)) player.drop(jelly, false);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        @Override public int getAmbientSoundInterval() { return 300; }
        @Override public void playAmbientSound() { playSound(sound(kind.idleSound), 0.4f, getVoicePitch()); }
        @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("Refill", entityData.get(EMPTY) ? refill : 0); }
        @Override public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            refill = tag.getInt("Refill");
            entityData.set(EMPTY, refill > 0);
        }
    }

    /** She does not fight unless somebody makes her. Four portions of jelly get you a glass of the royal kind. */
    public static final class HiveQueen extends WildAnimal {
        private int brood = 1200, fed, sated;
        public HiveQueen(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.HIVE_QUEEN); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new Goals.Hunt(this, 1.0));
            goalSelector.addGoal(4, new Goals.Pause(this, "idle_rest", 300, 600, 1600, a -> level().getNearestPlayer(this, 14) == null));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16f));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
        }
        @Override protected void serverTick() {
            if (sated > 0) sated--;
            if (--brood > 0 || action() != null || pose() != null || getTarget() != null) return;
            brood = 2400 + random.nextInt(3600);
            if (level().getNearestPlayer(this, 40) == null) return;
            if (level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(20, 10, 20), m -> m.getType() == DreamlandEntities.LARVA.get()).size() < 4) act("lay");
        }
        @Override protected void actionDone(String clip) {
            if (!clip.equals("lay") || !(level() instanceof ServerLevel s)) return;
            Vec3 at = position().add(Vec3.directionFromRotation(0, yBodyRot).scale(-4.7));                 // where the clip puts the egg
            Mob larva = DreamlandEntities.LARVA.get().create(s);
            if (larva == null) return;
            larva.moveTo(at.x, at.y + 0.3, at.z, random.nextFloat() * 360f, 0f);
            if (!s.noCollision(larva)) larva.moveTo(getX(), getY() + 0.3, getZ(), 0f, 0f);
            ForgeEventFactory.onFinalizeSpawn(larva, s, s.getCurrentDifficultyAt(larva.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            s.addFreshEntity(larva);
            playSound(ExSounds.ROYAL_JELLY_FILL.get(), 1f, 0.6f);
        }
        @Override public boolean hurt(DamageSource source, float amount) {
            boolean first = getTarget() == null;
            boolean hit = super.hurt(source, amount);
            if (hit && isAlive() && !level().isClientSide && source.getEntity() instanceof LivingEntity e && fair(e)) {
                if (e instanceof Player p) p.addEffect(new MobEffectInstance(DreamlandEffects.ANTAGONIZED.get(), 600), this);
                if (first) {
                    pose(null);
                    act("special");
                    playSound(sound("entity.hive_queen.call"), 2.2f, 1f);
                    for (HiveDrone d : level().getEntitiesOfClass(HiveDrone.class, getBoundingBox().inflate(32), d -> d.isAlive())) d.setTarget(e);
                }
            }
            return hit;
        }
        @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack held = player.getItemInHand(hand);
            if (!held.is(item("dreamland:hive_jelly")) || getTarget() != null || sated > 0) return super.mobInteract(player, hand);
            if (!level().isClientSide) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                heal(8f);
                playSound(SoundEvents.HONEY_DRINK, 1f, 0.6f);
                puff(this, ParticleTypes.HAPPY_VILLAGER, 0.8, 6, 0.8, 0.02);
                if (++fed >= 4) {
                    fed = 0;
                    sated = 6000;
                    pose(null);
                    act("special");
                    ItemEntity gift = spawnAtLocation(new ItemStack(ExItems.ROYAL_JELLY.get()), 1.6f);
                    if (gift != null) gift.setDeltaMovement(player.position().subtract(position()).normalize().scale(0.25).add(0, 0.2, 0));
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        @Override public boolean isPushable() { return false; }
        @Override public int getAmbientSoundInterval() { return 340; }
        @Override protected float getSoundVolume() { return 1.5f; }
        @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("Fed", fed); tag.putInt("Sated", sated); tag.putInt("Brood", brood); }
        @Override public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            fed = tag.getInt("Fed"); sated = tag.getInt("Sated");
            if (tag.contains("Brood")) brood = tag.getInt("Brood");
        }
    }

    // ================================================================== Midas Caves

    /** Looks like ore until it walks. Eats gold nuggets, grows crystals from them, and sheds those when it has all four. */
    public static final class Gildcrab extends WildAnimal {
        private static final EntityDataAccessor<Byte> FED = SynchedEntityData.defineId(Gildcrab.class, EntityDataSerializers.BYTE);
        private static final int PER_CRYSTAL = 3;
        private int hideTicks, meal;
        public Gildcrab(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.GILDCRAB); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new Goals.Still(this));
            goalSelector.addGoal(2, new Goals.Hunt(this, 1.7));
            goalSelector.addGoal(3, new Goals.Visit(this, 20, 1.2, this::nugget, this::eat));
            goalSelector.addGoal(4, new TemptGoal(this, 1.1, Ingredient.of(Items.GOLD_NUGGET), false));
            goalSelector.addGoal(5, new Goals.Stroll(this, 1.0, 60, null));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6f));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
        }
        @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(FED, (byte) 0); }
        public int crystals() { return Math.min(4, entityData.get(FED) / PER_CRYSTAL); }
        private @Nullable ItemEntity near(double r) {
            if (!ForgeEventFactory.getMobGriefingEvent(level(), this)) return null;
            List<ItemEntity> l = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(r, 3, r), e -> !e.hasPickUpDelay() && e.getItem().is(Items.GOLD_NUGGET));
            return l.isEmpty() ? null : l.get(0);
        }
        private @Nullable Vec3 nugget() { ItemEntity e = isBaby() ? null : near(9); return e == null ? null : e.position(); }
        private void eat() {
            ItemEntity e = near(1.8);
            if (e == null || meal > 0) return;
            e.getItem().shrink(1);
            if (e.getItem().isEmpty()) e.discard();
            feed();
        }
        private void feed() {
            meal = 34;
            pose("eat");
            heal(2f);
            playSound(SoundEvents.CHAIN_HIT, 0.7f, 1.5f);
            int fed = entityData.get(FED) + 1;
            if (fed > 4 * PER_CRYSTAL) {
                fed = 0;
                playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1f, 1f);
                spawnAtLocation(new ItemStack(item("dreamland:kunzite_point"), 3 + random.nextInt(3)));
                spawnAtLocation(new ItemStack(item("dreamland:opal"), 1));
            }
            entityData.set(FED, (byte) fed);
        }
        @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack held = player.getItemInHand(hand);
            if (isBaby() || !held.is(Items.GOLD_NUGGET) || meal > 0 || getTarget() != null) return super.mobInteract(player, hand);
            if (!level().isClientSide) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                offered();
                feed();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        /** Nothing is hoarded yet: a nugget is food to a small one. */
        @Override public boolean eats(ItemStack s) { return super.eats(s) || isBaby() && s.is(Items.GOLD_NUGGET); }
        @Override protected void offered() { if (posed("hidden")) { hideTicks = 0; pose(null); } }
        private boolean treat(Player p) { return p.getMainHandItem().is(Items.GOLD_NUGGET) || p.getOffhandItem().is(Items.GOLD_NUGGET) || eats(p.getMainHandItem()) || eats(p.getOffhandItem()); }
        @Override public boolean still() { return posed("hidden") || acting("hide") || acting("emerge") || posed("eat"); }
        @Override public boolean hurt(DamageSource source, float amount) {
            if (posed("hidden") && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) { hideTicks = Math.max(hideTicks, 80); return super.hurt(source, amount * 0.25f); }
            return super.hurt(source, amount);
        }
        @Override protected void actionDone(String clip) { if (clip.equals("hide")) pose("hidden"); if (clip.equals("eat")) act("special"); }
        @Override protected void serverTick() {
            if (meal > 0 && --meal == 0 && posed("eat")) { pose(null); if (random.nextInt(2) == 0) act("special"); }
            if (posed("eat") && meal <= 0) pose(null);
            if (posed("hidden")) {
                if (level().getNearestPlayer(this, 4.5) != null && hideTicks < 30 && beat % 10 == 0) hideTicks = 30;
                if (--hideTicks <= 0) { pose(null); act("emerge"); }
                return;
            }
            if (beat % 5 != 0 || action() != null || getTarget() != null || pose() != null) return;
            Player p = level().getNearestPlayer(this, 5.5);
            if (p == null || p.isSpectator() || p.isSteppingCarefully() || treat(p)) return;
            if (!p.isSprinting() && distanceToSqr(p) > 9) return;
            hideTicks = 100 + random.nextInt(120);
            getNavigation().stop();
            act("hide");
            playSound(SoundEvents.AMETHYST_BLOCK_HIT, 0.8f, 0.7f);
        }
        @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.CHAIN_STEP, 0.2f, 1.8f); }
        @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putByte("Fed", entityData.get(FED)); }
        @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); entityData.set(FED, tag.getByte("Fed")); }
    }

    /** A statue of the Golden Court. Gets up when somebody comes in, walks along at a distance, and keeps monsters out of the hall. */
    public static final class GiltLion extends WildAnimal {
        private static final double RANGE = 26;
        private BlockPos home;
        private float homeYaw;
        private int awake, bored;
        public GiltLion(EntityType<? extends WildAnimal> t, Level l) { super(t, l, Kind.GILT_LION); }
        @Override protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new Goals.Still(this));
            goalSelector.addGoal(2, new Goals.Hunt(this, 2.0) {
                @Override protected boolean chaseable(LivingEntity t) { return super.chaseable(t) && (home == null || home.distSqr(blockPosition()) < 40 * 40); }
            });
            goalSelector.addGoal(3, new Goals.Escort(this, 1.0, 4.5, 8.0, p -> home == null || home.distToCenterSqr(p.position()) < RANGE * RANGE));
            goalSelector.addGoal(4, new Goals.Visit(this, 10, 1.0, () -> awake <= 0 && home != null && home.distToCenterSqr(position()) > 2.2 ? Vec3.atBottomCenterOf(home) : null, () -> {}));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12f));
            targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
            targetSelector.addGoal(2, Goals.prey(this, Mob.class, 10, t -> t instanceof Enemy && !(t instanceof Creeper) && (home == null || home.distToCenterSqr(t.position()) < 20 * 20)));
        }
        @Override public boolean still() { return posed("statue") || acting("awaken") || acting("settle"); }
        @Override public boolean lit() { return !posed("statue"); }
        @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance d, MobSpawnType r, @Nullable SpawnGroupData g, @Nullable CompoundTag tag) {
            home = blockPosition();
            homeYaw = Math.round(getYRot() / 90f) * 90f;
            pose("statue");
            setYRot(homeYaw); yBodyRot = yBodyRotO = yHeadRot = homeYaw;
            return super.finalizeSpawn(l, d, r, g, tag);
        }
        @Override public boolean hurt(DamageSource source, float amount) {
            if (posed("statue") && !level().isClientSide && source.getEntity() != null) wake();
            return super.hurt(source, amount);
        }
        /** The others of the hall are called while they are still stone. */
        @Override public void setTarget(@Nullable LivingEntity t) {
            if (t != null && posed("statue") && !level().isClientSide && isAlive()) wake();
            super.setTarget(t);
        }
        private void wake() {
            pose(null);
            act("awaken");
            awake = 300;
            bored = 0;
            playSound(sound("entity.gilt_lion.wake"), 1.4f, 1f);
        }
        @Override protected void actionDone(String clip) { if (clip.equals("settle")) pose("statue"); }
        @Override protected void serverTick() {
            if (home == null) { home = blockPosition(); homeYaw = getYRot(); }
            if (posed("statue")) {
                yBodyRot = yHeadRot = getYRot();
                if (beat % 10 != 0) return;
                Player p = level().getNearestPlayer(this, 7.0);
                boolean guest = p != null && !p.isSpectator() && getSensing().hasLineOfSight(p);
                if (guest || beat % 40 == 0 && !level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(12, 5, 12), m -> m instanceof Enemy && !(m instanceof Creeper) && getSensing().hasLineOfSight(m)).isEmpty()) wake();
                return;
            }
            if (acting("awaken") && beat % 5 == 0) puff(this, ExParticles.GOLDEN_MOTE.get(), 0.6, 4, 0.8, 0.02);
            if (beat % 20 == 0 && level().getNearestPlayer(this, 18) != null || getTarget() != null) awake = 300;
            if (awake > 0) awake--;
            if (awake > 0 || action() != null || getTarget() != null || home == null) return;
            if (home.distToCenterSqr(position()) < 2.4 || ++bored > 1200) {
                getNavigation().stop();
                boolean far = home.distToCenterSqr(position()) > 48 * 48;
                if (!far && !level().isLoaded(home)) return;
                Vec3 at = Vec3.atBottomCenterOf(home);
                if (far || !level().noCollision(this, getDimensions(getPose()).makeBoundingBox(at).deflate(0.1))) {     // carried off, or somebody built there: this is its place now
                    if (!onGround()) return;
                    home = blockPosition();
                    homeYaw = Math.round(getYRot() / 90f) * 90f;
                } else setPos(at.x, at.y, at.z);
                bored = 0;
                setYRot(homeYaw); yBodyRot = yHeadRot = homeYaw;
                act("settle");
            }
        }
        @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack held = player.getItemInHand(hand);
            if (!held.is(Tags.Items.INGOTS_GOLD) || getHealth() >= getMaxHealth()) return super.mobInteract(player, hand);
            if (!level().isClientSide) { if (!player.getAbilities().instabuild) held.shrink(1); heal(25f); playSound(SoundEvents.IRON_GOLEM_REPAIR, 1f, 1.2f); }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        @Override protected void strike(LivingEntity t) { super.strike(t); playSound(SoundEvents.ANVIL_LAND, 0.25f, 1.6f); }
        @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() { return null; }
        @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.IRON_GOLEM_STEP, 0.35f, 1.3f); }
        @Override public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            if (home != null) { tag.put("Home", NbtUtils.writeBlockPos(home)); tag.putFloat("HomeYaw", homeYaw); tag.putString("HomeLevel", level().dimension().location().toString()); }
        }
        @Override public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            if (tag.contains("Home") && tag.getString("HomeLevel").equals(level().dimension().location().toString())) { home = NbtUtils.readBlockPos(tag.getCompound("Home")); homeYaw = tag.getFloat("HomeYaw"); }
        }
    }
}
