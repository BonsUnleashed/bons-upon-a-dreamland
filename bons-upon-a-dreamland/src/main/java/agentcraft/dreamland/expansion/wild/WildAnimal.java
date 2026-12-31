package agentcraft.dreamland.expansion.wild;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.ExConfig;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Shared body of the 2.0 and 2.1 creatures: one synced action clip, one synced pose loop, strikes that land on the clip's beat,
 * and free 3D steering for the flyers. The species in Creatures only add what makes them themselves. (Same framework as Alex's
 * Caves Landmarks 2.0.) */
public abstract class WildAnimal extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Byte> VARIANT = SynchedEntityData.defineId(WildAnimal.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(WildAnimal.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> ACTION_SEQ = SynchedEntityData.defineId(WildAnimal.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> POSE_LOOP = SynchedEntityData.defineId(WildAnimal.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> HURRY = SynchedEntityData.defineId(WildAnimal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> YOUNG = SynchedEntityData.defineId(WildAnimal.class, EntityDataSerializers.BOOLEAN);

    /** Ticks: a childhood, the pause after a young one, how long a fed animal looks for company. Minecraft's own animals use the same. */
    private static final int CHILDHOOD = 24000, REST = 6000, COURTING = 600;

    public final Kind kind;
    public final Rig rig;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // server
    private int actionTicks, strikeTicks = -1;
    private LivingEntity strikeTarget;
    protected int cooldown;
    int calm;
    /** Counts this creature's own thinking steps: safe for "every n-th time" even where another mod skips entity ticks. */
    protected int beat;
    /** Below 0: still growing; above 0: not ready for another young one yet. */
    private int age;
    private int love;

    // client
    private byte seenSeq;
    private int actionStart;
    private float groundSpeed;
    private float swing, swingO, bank, bankO, tilt, tiltO, lastYaw;

    protected WildAnimal(EntityType<? extends WildAnimal> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        this.rig = Rig.of(kind);
        setMaxUpStep(kind.mode == Kind.Mode.GROUND ? 1.05f : 0.6f);
        xpReward = kind.damage > 0 ? 5 : 2;
        if (kind.mode == Kind.Mode.FLY || kind.mode == Kind.Mode.SWIM || kind.mode == Kind.Mode.DRIFT) moveControl = new Steer(this);
        setPathfindingMalus(BlockPathTypes.DAMAGE_OTHER, 8f);
        if (kind.young() > 0 && !level.isClientSide) {
            if (kind.mode == Kind.Mode.GROUND) {
                goalSelector.addGoal(1, new Goals.Scared(this));
                goalSelector.addGoal(3, new Goals.Fed(this));
                goalSelector.addGoal(5, new Goals.Play(this));
            }
            goalSelector.addGoal(2, new Goals.Court(this));
            goalSelector.addGoal(4, new Goals.Follow(this));
        }
    }

    public static AttributeSupplier.Builder attributes(Kind k) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, k.health).add(Attributes.MOVEMENT_SPEED, k.speed)
            .add(Attributes.ATTACK_DAMAGE, Math.max(1, k.damage)).add(Attributes.ATTACK_KNOCKBACK, k.width > 1.8f ? 1.0 : 0.2)
            .add(Attributes.ARMOR, k.armor).add(Attributes.KNOCKBACK_RESISTANCE, k.stability).add(Attributes.FOLLOW_RANGE, k.follow);
    }

    // ------------------------------------------------------------------ spawning

    /** Natural spawns: the biome lists choose the place; here only the config, a footing, and never a crowd. */
    public static boolean spawnRule(Kind kind, EntityType<? extends WildAnimal> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return true;
        if (!ExConfig.creature(kind.id)) return false;
        if (kind.sea()) {
            if (pos.getY() >= level.getSeaLevel() - 1 || !level.getFluidState(pos).is(FluidTags.WATER) || !level.getFluidState(pos.above()).is(FluidTags.WATER)) return false;
            // the open sea, not a flooded cave under it
            if (pos.getY() < level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ())) return false;
            if (kind.mode == Kind.Mode.SIT) {
                // it will be set down on the floor: there has to be room for it there, or it would suffocate in the coral beside it
                BlockPos floor = seabed(level, pos, 48);
                if (floor == null) return false;
                AABB seat = type.getAABB(floor.getX() + 0.5, floor.getY(), floor.getZ() + 0.5);
                if (!level.noCollision(seat) || !level.getEntitiesOfClass(WildAnimal.class, seat).isEmpty()) return false;
            }
            return room(kind, level, pos);
        }
        if (!level.getFluidState(pos).isEmpty()) return false;
        boolean sky = level.canSeeSky(pos);
        if (kind.surface() ? pos.getY() < level.getSeaLevel() - 4 || !sky && level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) < 6
            && !agentcraft.dreamland.expansion.content.creature.CapSpawns.underCap(level, pos) : sky) return false;
        if (kind.mode == Kind.Mode.HANG) { if (ceiling(level, pos, 22) == null) return false; }
        else if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)) return false;
        return room(kind, level, pos);
    }

    private static boolean room(Kind kind, ServerLevelAccessor level, BlockPos pos) {
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            List<WildAnimal> near = server.getEntitiesOfClass(WildAnimal.class, new AABB(pos).inflate(96, 48, 96), a -> a.kind == kind);
            return near.size() < kind.maxNearby;
        }
        return true;
    }

    /** The first water block above firm sea floor, straight down from p, or null. */
    public static @Nullable BlockPos seabed(LevelReader level, BlockPos p, int reach) {
        BlockPos.MutableBlockPos q = p.mutable();
        for (int i = 0; i < reach; i++, q.move(0, -1, 0)) {
            BlockState s = level.getBlockState(q);
            if (s.getFluidState().is(FluidTags.WATER) && s.getCollisionShape(level, q).isEmpty()) continue;
            return i >= 1 && s.isFaceSturdy(level, q, net.minecraft.core.Direction.UP) ? q.above().immutable() : null;
        }
        return null;
    }

    /** The lowest solid ceiling above p with nothing but air in between, or null. */
    public static @Nullable BlockPos ceiling(LevelReader level, BlockPos p, int reach) {
        BlockPos.MutableBlockPos q = p.mutable();
        for (int i = 0; i < reach; i++, q.move(0, 1, 0)) {
            BlockState s = level.getBlockState(q);
            if (s.isAir()) continue;
            return i >= 2 && s.isFaceSturdy(level, q, net.minecraft.core.Direction.DOWN) ? q.immutable() : null;
        }
        return null;
    }

    @Override public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, MobSpawnType reason) { return true; }
    @Override public boolean checkSpawnObstruction(LevelReader level) { return kind.sea() ? level.isUnobstructed(this) : super.checkSpawnObstruction(level); }
    @Override public boolean canBreatheUnderwater() { return kind.sea() || super.canBreatheUnderwater(); }
    @Override public boolean isPushedByFluid() { return !kind.sea() && super.isPushedByFluid(); }
    /** An empty boat picks up whatever small animal touches it; what lives in the water would sit there for good. */
    @Override protected boolean canRide(Entity vehicle) { return !kind.sea() && super.canRide(vehicle); }

    @Nullable @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        setVariant(pickVariant(random));
        if (kind.young() <= 0) return super.finalizeSpawn(level, difficulty, reason, data, tag);
        // the first of a group is grown, the others may be its young
        Herd herd = data instanceof Herd h ? h : new Herd();
        if (herd.size++ > 0 && (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION) && families() && random.nextInt(4) == 0) setBaby(true);
        return super.finalizeSpawn(level, difficulty, reason, herd, tag);
    }
    private static final class Herd implements SpawnGroupData { int size; }

    protected int pickVariant(RandomSource random) { return random.nextInt(rig.variants); }

    @Override public boolean removeWhenFarAway(double distance) { return kind.small; }


    @Override public MobType getMobType() {
        return switch (kind) {
            case GLASSWING, HIVE_DRONE, JELLYPOT, HIVE_QUEEN, GILDCRAB -> MobType.ARTHROPOD;
            case MOONBELL, PEARLMAW, SILKFIN -> MobType.WATER;
            default -> MobType.UNDEFINED;
        };
    }

    // ------------------------------------------------------------------ families

    static boolean families() { return ExConfig.creature("families"); }
    static boolean friendships() { return ExConfig.creature("friendships"); }

    @Override public boolean isBaby() { return entityData.get(YOUNG); }
    /** Also what makes a spawn egg used on a grown animal bring its young one. */
    @Override public void setBaby(boolean small) { setAge(small ? -CHILDHOOD : 0); }
    public int age() { return age; }
    /** Server: ticks until something that was taken from it is there again (puffs, a pearl), 0 = nothing is missing. */
    public int regrowing() { return 0; }
    public void setAge(int ticks) {
        age = kind.young() > 0 ? ticks : 0;
        entityData.set(YOUNG, age < 0);
    }
    @Override public float getScale() { return kind == null || !isBaby() ? 1f : kind.young(); }
    @Override public float maxUpStep() { return isBaby() ? Math.min(1.05f, super.maxUpStep()) : super.maxUpStep(); }
    public boolean eats(ItemStack s) { return kind.young() > 0 && s.is(kind.food); }
    /** Whether it comes to this player for food. */
    protected boolean trusts(Player p) { return true; }
    /** Server: somebody holds out food to it. */
    protected void offered() {}

    public boolean inLove() { return love > 0; }
    /** Server: fed and grown: looks for another one that is, too. */
    public void fallInLove() { love = COURTING; hearts(7); }
    private void hearts(int n) { Creatures.puff(this, ParticleTypes.HEART, 0.9, n, getBbWidth() * 0.45, 0.02); }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!eats(held) || !isAlive()) return super.mobInteract(player, hand);
        if (level().isClientSide) return InteractionResult.CONSUME;                  // only the server knows whether it is hungry
        boolean hurt = getHealth() < getMaxHealth(), small = isBaby(), ready = !small && age == 0 && love <= 0 && families();
        if (getTarget() != null || !hurt && !small && !ready) return InteractionResult.PASS;
        offered();
        Vec3 mouth = getEyePosition().add(Vec3.directionFromRotation(0, yBodyRot).scale(getBbWidth() * 0.5));
        ((ServerLevel) level()).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, held.copyWithCount(1)), mouth.x, mouth.y - 0.1, mouth.z, 8, 0.12, 0.08, 0.12, 0.04);
        playSound(SoundEvents.GENERIC_EAT, 0.8f, small ? 1.5f : kind.width > 1.8f ? 0.7f : 1.1f);
        gameEvent(GameEvent.EAT);
        if (!player.getAbilities().instabuild) held.shrink(1);
        setPersistenceRequired();                                                     // whoever has been fed by somebody stays
        heal(4f);
        if (small) {
            setAge(Math.min(-1, age - age / 10));
            Creatures.puff(this, ParticleTypes.HAPPY_VILLAGER, 0.7, 6, getBbWidth() * 0.5, 0);
        } else if (ready) fallInLove();
        return InteractionResult.SUCCESS;
    }

    /** Server: a young one of this animal and its partner. */
    public void bear(WildAnimal mate) {
        if (!(level() instanceof ServerLevel level)) return;
        love = mate.love = 0;
        age = mate.age = REST;
        if (!(getType().create(level) instanceof WildAnimal child)) return;
        child.setBaby(true);
        child.setVariant(random.nextBoolean() ? variant() : mate.variant());
        child.moveTo((getX() + mate.getX()) / 2, Math.min(getY(), mate.getY()), (getZ() + mate.getZ()) / 2, random.nextFloat() * 360f, 0f);
        if (!level.noCollision(child)) child.moveTo(getX(), getY(), getZ(), getYRot(), 0f);
        child.setPersistenceRequired();
        level.addFreshEntityWithPassengers(child);
        hearts(5);
        mate.hearts(5);
        if (level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) level.addFreshEntity(new ExperienceOrb(level, getX(), getY(), getZ(), random.nextInt(7) + 1));
    }

    /** The young do not fight. The grown ones of the kind do, for them. */
    @Override public boolean canAttack(LivingEntity target) { return !isBaby() && super.canAttack(target); }
    @Override public boolean hurt(DamageSource source, float amount) {
        boolean hit = super.hurt(source, amount);
        if (hit && !level().isClientSide) {
            love = 0;
            if (isBaby() && kind.damage > 0 && source.getEntity() instanceof LivingEntity e && fair(e))
                for (WildAnimal a : level().getEntitiesOfClass(WildAnimal.class, getBoundingBox().inflate(16, 6, 16), a -> a.kind == kind && !a.isBaby() && a.getTarget() == null && a.canAttack(e))) a.setTarget(e);
        }
        return hit;
    }

    // ------------------------------------------------------------------ small ones on the backs of big ones

    /** Whether it holds still enough for company on its back. */
    protected boolean carries() { return getTarget() == null && hurtTime == 0 && !isBaby() && isAlive(); }
    public boolean hasRoom() { return carries() && getPassengers().size() < kind.seats().length; }
    /** Where the n-th small one sits, in the world. */
    public Vec3 seat(int n) {
        Vec3[] all = kind.seats();
        if (all.length == 0) return position().add(0, getBbHeight() * 0.75, 0);
        Vec3 s = all[Math.min(n, all.length - 1)];
        double low = kind == Kind.MIREHORN && posed("idle_rest") ? 0.5 : 0;
        float yaw = yBodyRot * Mth.DEG_TO_RAD;
        return position().add(-Mth.sin(yaw) * s.z - Mth.cos(yaw) * s.x, s.y - low, Mth.cos(yaw) * s.z - Mth.sin(yaw) * s.x);
    }
    @Override protected boolean canAddPassenger(Entity e) { return kind.seats().length == 0 ? super.canAddPassenger(e) : e instanceof WildAnimal && getPassengers().size() < kind.seats().length; }
    /** Nobody steers a wild animal; without this the game would switch off its own will while another one sits on it. */
    @Nullable @Override public LivingEntity getControllingPassenger() { return null; }
    @Override protected void positionRider(Entity rider, MoveFunction move) {
        if (!(rider instanceof WildAnimal small) || !hasPassenger(rider)) { super.positionRider(rider, move); return; }
        Vec3 at = seat(getPassengers().indexOf(rider));
        move.accept(rider, at.x, at.y, at.z);
        float face = yBodyRot + ((rider.getId() & 1) == 0 ? 62f : -48f);
        rider.setYRot(face);
        small.yBodyRot = small.yHeadRot = face;
    }
    /** Sits on another creature. */
    public boolean aboard() { return getVehicle() instanceof WildAnimal; }

    // ------------------------------------------------------------------ synced state

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(VARIANT, (byte) 0);
        entityData.define(ACTION, (byte) 0);
        entityData.define(ACTION_SEQ, (byte) 0);
        entityData.define(POSE_LOOP, (byte) 0);
        entityData.define(HURRY, false);
        entityData.define(YOUNG, false);
    }

    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!POSE_LOOP.equals(key) && !YOUNG.equals(key) || rig == null) return;
        Vec3 feet = position();
        float tall = getBbHeight();
        refreshDimensions();
        // vanilla puts a box that got wider back on its old middle, so a creature lying down would hop up first
        if (!level().isClientSide && getBbHeight() < tall) setPos(feet);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Variant", (byte) variant());
        String pose = pose();
        if (pose != null) tag.putString("WildPose", pose);
        if (age != 0) tag.putInt("Age", age);
        if (love > 0) tag.putInt("InLove", love);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Variant")) setVariant(tag.getByte("Variant"));
        if (tag.contains("WildPose")) pose(tag.getString("WildPose"));
        setAge(tag.getInt("Age"));
        love = tag.getInt("InLove");
    }

    public int variant() { return Mth.clamp(entityData.get(VARIANT), 0, rig.variants - 1); }
    public void setVariant(int v) { entityData.set(VARIANT, (byte) v); }

    /** The loop the creature holds instead of its standing/moving clips (hidden, perched, coiled, grazing...), or null. */
    public @Nullable String pose() { return rig == null ? null : rig.name(entityData.get(POSE_LOOP)); }
    public void pose(@Nullable String clip) { entityData.set(POSE_LOOP, clip == null ? 0 : rig.index(clip)); }
    public boolean posed(String clip) { return clip.equals(pose()); }

    /** The one-shot clip that is playing, or null. */
    public @Nullable String action() { return rig.name(entityData.get(ACTION)); }
    public boolean acting(String clip) { return clip.equals(action()); }

    /** Server: play a one-shot clip now; actionDone(clip) follows when it is over. */
    public void act(String clip) {
        byte i = rig.index(clip);
        if (i == 0) return;
        entityData.set(ACTION, i);
        entityData.set(ACTION_SEQ, (byte) (entityData.get(ACTION_SEQ) + 1));
        actionTicks = rig.ticks(clip);
        strikeTicks = -1;
    }

    protected void actionDone(String clip) {}

    /** Server: break off the clip that is playing; actionDone does not follow. */
    protected void stopAction() { entityData.set(ACTION, (byte) 0); actionTicks = 0; strikeTicks = -1; }

    /** The pose its little oddity (idle_quirk) starts from and ends in: null = simply standing or hovering. */
    protected @Nullable String quirkPose() { return null; }

    /** Server: swing at a target; strike(target) runs when the clip reaches its hit. */
    public void beginStrike(String clip, float hitSeconds, LivingEntity target) {
        act(clip);
        strikeTicks = Math.round(hitSeconds * 20f);
        strikeTarget = target;
        cooldown = rig.ticks(clip) + 8 + random.nextInt(10);
    }

    protected void strike(LivingEntity target) {
        if (reaches(target, 0.9)) doHurtTarget(target);
    }

    public boolean reaches(LivingEntity target, double extra) {
        double reach = kind.reach + extra + (getBbWidth() + target.getBbWidth()) * 0.5;
        AABB box = getBoundingBox().inflate(kind.reach + extra, 1.4 + extra, kind.reach + extra);
        return distanceToSqr(target.getX(), getY(), target.getZ()) <= reach * reach && box.intersects(target.getBoundingBox());
    }

    /** Whether the glowing parts glow right now. */
    public boolean lit() { return true; }

    /** What the camera has to see before the animal may be left out of the picture: arms, leaves and tails reach far beyond the hitbox. */
    @Override public AABB getBoundingBoxForCulling() {
        AABB b = getBoundingBox();
        return switch (kind) {
            case MOONBELL -> new AABB(b.minX - 0.6, b.minY - 2.9, b.minZ - 0.6, b.maxX + 0.6, b.maxY + 0.4, b.maxZ + 0.6);
            case SILKFIN -> b.inflate(1.8, 1.4, 1.8);
            case DAWNHART -> new AABB(b.minX - 1.8, b.minY - 0.2, b.minZ - 1.8, b.maxX + 1.8, b.maxY + 2.2, b.maxZ + 1.8);
            default -> super.getBoundingBoxForCulling();
        };
    }

    /** Standing down: a creature that is hidden, melted or lying about does not chase, wander or turn its head. */
    public boolean still() { return false; }

    // ------------------------------------------------------------------ ticking

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) clientTick();
    }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        // a template turns only the yaw of the animals it brings; head and body would stay as they were built
        if (beat++ == 0) yBodyRot = yHeadRot = getYRot();
        if (cooldown > 0) cooldown--;
        if (strikeTicks >= 0 && strikeTicks-- == 0) {
            LivingEntity t = strikeTarget;
            strikeTarget = null;
            if (t != null && t.isAlive()) strike(t);
        }
        if (actionTicks > 0 && --actionTicks == 0) {
            String done = action();
            entityData.set(ACTION, (byte) 0);
            if (done != null) actionDone(done);
        }
        if (age < 0) setAge(age + 1);
        else if (age > 0) age--;
        if (love > 0 && --love % 10 == 0) hearts(1);
        if (isVehicle() && !carries()) ejectPassengers();
        entityData.set(HURRY, hurrying());
        calm = getTarget() == null && hurtTime == 0 ? calm + 1 : 0;
        if (calm > 200 && action() == null && java.util.Objects.equals(pose(), quirkPose()) && random.nextInt(700) == 0 && rig.has("idle_quirk") && getNavigation().isDone())
            act("idle_quirk");
        serverTick();
    }

    protected void serverTick() {}

    protected boolean hurrying() {
        return kind.mode == Kind.Mode.GROUND ? getNavigation().isInProgress() && getMoveControl().getSpeedModifier() > 1.2
            : getMoveControl().hasWanted() && getMoveControl().getSpeedModifier() > 1.4;
    }
    public boolean hurry() { return entityData.get(HURRY); }

    protected boolean free() {
        return switch (kind.mode) {
            case FLY, HANG, DRIFT -> true;
            case SWIM -> isInWater();
            default -> false;
        };
    }

    @Override public void travel(Vec3 input) {
        if (still()) input = Vec3.ZERO;
        if (!free() || !isAlive() && kind.mode != Kind.Mode.HANG) { super.travel(input); return; }
        if (isEffectiveAi() || isControlledByLocalInstance()) {
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(kind.sea() ? 0.92 : 0.94));
        }
        calculateEntityAnimation(true);
    }

    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return kind.mode == Kind.Mode.GROUND && super.causeFallDamage(distance - 2, multiplier, source);
    }

    @Override protected void checkFallDamage(double y, boolean ground, BlockState state, BlockPos pos) {
        if (kind.mode == Kind.Mode.GROUND) super.checkFallDamage(y, ground, state, pos);
    }

    @Override public boolean onClimbable() { return false; }

    @Override protected void tickDeath() {
        ++deathTime;
        int last = Math.max(20, rig.ticks("death") + 6);
        if (deathTime >= last && !level().isClientSide && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    // ------------------------------------------------------------------ sounds

    static @Nullable SoundEvent sound(@Nullable String id) {
        return id == null ? null : ForgeRegistries.SOUND_EVENTS.getValue(id.indexOf(':') < 0 ? DreamlandExpansion.id(id) : new ResourceLocation(id));
    }
    @Nullable @Override protected SoundEvent getAmbientSound() { return still() ? null : sound(kind.idleSound); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { SoundEvent s = sound(kind.hurtSound); return s == null ? SoundEvents.GENERIC_HURT : s; }
    @Override protected SoundEvent getDeathSound() { SoundEvent s = sound(kind.deathSound); return s == null ? SoundEvents.GENERIC_DEATH : s; }
    @Override public float getVoicePitch() { return (isBaby() ? 1.38f : 0.92f) + random.nextFloat() * 0.16f; }
    @Override public int getAmbientSoundInterval() { return kind.width > 2f ? 260 : 180; }

    // ------------------------------------------------------------------ client: which clip, how fast, and the loose movement

    protected void clientTick() {
        float moved = kind.mode == Kind.Mode.GROUND ? (float) Math.hypot(getX() - xo, getZ() - zo)
            : (float) Math.sqrt(Mth.square(getX() - xo) + Mth.square(getY() - yo) + Mth.square(getZ() - zo));
        groundSpeed += (Math.min(moved, 1.5f) * 20f - groundSpeed) * 0.35f;
        float turn = Mth.wrapDegrees(yBodyRot - lastYaw);
        lastYaw = yBodyRot;
        swingO = swing; bankO = bank; tiltO = tilt;
        swing += (Mth.clamp(turn * 3.2f, -38f, 38f) - swing) * 0.16f;
        boolean soaring = kind.mode == Kind.Mode.FLY || kind.mode == Kind.Mode.SWIM && isInWater();
        bank += ((soaring ? Mth.clamp(turn * 4.0f, -28f, 28f) : 0f) - bank) * 0.12f;
        double flat = Math.hypot(getX() - xo, getZ() - zo);
        tilt += ((soaring && moved > 0.03f && pose() == null ? Mth.clamp((float) (Math.atan2(getY() - yo, flat + 0.02) * Mth.RAD_TO_DEG), -35f, 35f) : 0f) - tilt) * 0.10f;
    }
    public float swing(float partial) { return Mth.lerp(partial, swingO, swing); }
    public float bank(float partial) { return Mth.lerp(partial, bankO, bank); }
    public float tilt(float partial) { return Mth.lerp(partial, tiltO, tilt); }
    /** Blocks per second as seen by this client. */
    public float seenSpeed() { return groundSpeed; }
    /** Seconds since the current action clip started, as seen by this client. */
    public float actionTime(float partial) { return Math.max(0f, (tickCount - actionStart + partial) / 20f); }

    /** The clip for ordinary standing and moving. */
    protected String gait() {
        boolean moving = groundSpeed > (kind.mode == Kind.Mode.GROUND ? 0.35f : 0.7f);
        return switch (kind.mode) {
            case GROUND -> moving ? hurry() || groundSpeed > rig.walkSpeed * 1.9f && rig.walkSpeed > 0 ? "run" : "walk" : getTargetSeen() ? "idle_alert" : "idle";
            case FLY -> moving ? "fly" : "idle";
            case SWIM -> moving ? hurry() || groundSpeed > 5.5f ? "fast_swim" : "swim" : "idle";
            case DRIFT -> groundSpeed > 0.35f ? "swim" : "idle";
            case HANG, SIT -> "idle";
        };
    }
    protected boolean getTargetSeen() { return isAggressive(); }

    protected double clipSpeed() {
        if (action() != null || pose() != null || !isAlive()) return 1.0;
        String g = gait();
        float natural = g.equals("walk") ? rig.walkSpeed : g.equals("run") ? rig.runSpeed : 0f;
        natural *= getScale();
        if (natural <= 0f) return 1.0;
        return Mth.clamp(groundSpeed / natural, 0.35f, 2.6f);
    }

    private PlayState animate(AnimationState<WildAnimal> state) {
        AnimationController<WildAnimal> c = state.getController();
        if (!isAlive() || deathTime > 0) return state.setAndContinue(rig.once("death"));
        String action = action();
        if (action != null) {
            byte seq = entityData.get(ACTION_SEQ);
            if (seq != seenSeq) { seenSeq = seq; actionStart = tickCount; c.forceAnimationReset(); }
            return state.setAndContinue(rig.once(action));
        }
        if (hurtTime > 5 && pose() == null && rig.has("hurt")) return state.setAndContinue(rig.once("hurt"));
        String pose = pose();
        if (pose != null) {
            String moving = pose + "_swim";
            return state.setAndContinue(rig.loop(groundSpeed > 0.7f && rig.has(moving) ? moving : pose));
        }
        String g = gait();
        return state.setAndContinue(rig.loop(rig.has(g) ? g : "idle"));
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::animate)
            .setAnimationSpeedHandler(a -> a.clipSpeed())
            .setSoundKeyframeHandler(e -> agentcraft.dreamland.expansion.wild.client.WildRenderer.clipSound(this, e.getKeyframeData().getSound())));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public double getTick(Object o) { return tickCount; }

    /** Players this creature may bother: alive, not creative, not spectating. */
    static boolean fair(@Nullable Entity e) {
        return e instanceof LivingEntity l && l.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    /** Steering for flyers and swimmers: ease the velocity toward the wanted point and turn the body along it. */
    static final class Steer extends MoveControl {
        private final WildAnimal animal;
        private int age, bumps;
        Steer(WildAnimal animal) { super(animal); this.animal = animal; }
        @Override public void setWantedPosition(double x, double y, double z, double speed) {
            if (operation != Operation.MOVE_TO || x != wantedX || y != wantedY || z != wantedZ) age = bumps = 0;
            super.setWantedPosition(x, y, z, speed);
        }
        @Override public void tick() {
            Vec3 v = animal.getDeltaMovement();
            if (animal.still() || !animal.free()) {
                operation = Operation.WAIT;
                return;
            }
            if (operation == Operation.MOVE_TO) {
                Vec3 d = new Vec3(wantedX - animal.getX(), wantedY - animal.getY(), wantedZ - animal.getZ());
                double dist = d.length();
                if (animal.horizontalCollision || animal.verticalCollision) bumps++;
                // there, or caught on something the line of sight went past: let go, so that the next goal can choose another place
                if (dist < animal.getBbWidth() * 0.35 + 0.45 || bumps > 50 || ++age > 800) { operation = Operation.WAIT; return; }
                double max = speedModifier * animal.getAttributeValue(Attributes.MOVEMENT_SPEED) * Math.min(1.0, 0.35 + dist / 6.0);
                Vec3 want = d.scale(max / dist);
                double ease = animal.kind.width > 2f ? 0.05 : 0.12;
                animal.setDeltaMovement(v.add(want.subtract(v).scale(ease)));
                Vec3 heading = animal.getDeltaMovement();
                if (heading.horizontalDistanceSqr() > 1.0e-4) {
                    float yaw = (float) (Mth.atan2(heading.z, heading.x) * Mth.RAD_TO_DEG) - 90f;
                    animal.setYRot(rotlerp(animal.getYRot(), yaw, animal.kind.width > 2f ? 4f : 12f));
                    animal.yBodyRot = animal.getYRot();
                }
            }
        }
    }
}
