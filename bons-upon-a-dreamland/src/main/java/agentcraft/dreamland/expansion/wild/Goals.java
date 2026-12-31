package agentcraft.dreamland.expansion.wild;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Behaviours several species share. */
final class Goals {
    private Goals() {}

    /** While the creature is hidden, coiled, melted or lying about, nothing else may move it. */
    static final class Still extends Goal {
        private final WildAnimal a;
        Still(WildAnimal a) { this.a = a; setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK)); }
        @Override public boolean canUse() { return a.still(); }
        @Override public void start() { a.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() { a.getNavigation().stop(); }
    }

    /** Close in and strike on the clip's beat; between strikes keep facing the target. */
    static class Hunt extends Goal {
        protected final WildAnimal a;
        protected final double speed;
        private int repath;
        Hunt(WildAnimal a, double speed) { this.a = a; this.speed = speed; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        /** The range belongs here, not only in canContinueToUse: a goal that ends is asked canUse again in the same pass. */
        @Override public boolean canUse() {
            LivingEntity t = a.getTarget();
            if (t == null) return false;
            if (chaseable(t)) return !a.still();
            a.setTarget(null);                                  // alerted animals have no target goal that would forget for them
            return false;
        }
        protected boolean chaseable(LivingEntity t) {
            return WildAnimal.fair(t) && t.level() == a.level() && a.canAttack(t) && a.distanceToSqr(t) < Mth.square(a.kind.follow + 8);
        }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void start() { a.setAggressive(true); a.pose(null); repath = 0; }
        @Override public void stop() { a.setAggressive(false); a.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        protected void attack(LivingEntity t) { a.beginStrike("attack", a.kind.hit, t); }
        protected boolean ready(LivingEntity t) { return a.reaches(t, 0) && a.getSensing().hasLineOfSight(t); }
        @Override public void tick() {
            LivingEntity t = a.getTarget();
            if (t == null) return;
            a.getLookControl().setLookAt(t, 30f, 30f);
            if (a.action() != null) { if (!a.free()) a.getNavigation().stop(); return; }
            if (ready(t)) {
                if (!a.free()) a.getNavigation().stop();
                if (a.cooldown <= 0) attack(t);
            } else if (--repath <= 0) {
                repath = 6 + a.getRandom().nextInt(6);
                go(t);
            }
        }
        protected void go(LivingEntity t) {
            if (a.free()) a.getMoveControl().setWantedPosition(t.getX(), t.getY() + t.getBbHeight() * 0.45, t.getZ(), speed);
            else a.getNavigation().moveTo(t, speed);
        }
    }

    /** Roaming in the open air or open water: pick a visible point, glide there, pause. */
    static class Roam extends Goal {
        protected final WildAnimal a;
        private final double speed;
        private final int range, pause;
        private int wait, giveUp;
        /** How far above the ground the wanted point may lie. */
        protected int lowest = 2, highest = 12;
        Roam(WildAnimal a, double speed, int range, int pause) {
            this.a = a; this.speed = speed; this.range = range; this.pause = pause; wait = a.getRandom().nextInt(pause + 1); setFlags(EnumSet.of(Flag.MOVE));
        }
        @Override public boolean canUse() { return !a.still() && a.free() && a.action() == null && !a.getMoveControl().hasWanted() && --wait <= 0; }
        @Override public boolean canContinueToUse() { return !a.still() && a.free() && a.getMoveControl().hasWanted() && --giveUp > 0; }
        @Override public void start() {
            Vec3 p = pick();
            giveUp = 200;
            if (p != null) a.getMoveControl().setWantedPosition(p.x, p.y, p.z, speed);
        }
        @Override public void stop() { wait = pause / 2 + a.getRandom().nextInt(pause + 1); }
        protected @Nullable Vec3 pick() {
            boolean lost = floor(a.blockPosition()) >= highest;                  // blown up by a vent, or the ground fell away: no point fits up here
            for (int i = 0; i < 14; i++) {
                double ang = a.getYRot() * Mth.DEG_TO_RAD + Math.PI / 2 + (a.getRandom().nextDouble() - 0.5) * (i < 7 ? 2.2 : 6.3);
                double r = range * (0.35 + 0.65 * a.getRandom().nextDouble());
                Vec3 p = new Vec3(a.getX() + Math.cos(ang) * r, height(), a.getZ() + Math.sin(ang) * r);
                if (lost) p = new Vec3(p.x, a.getY() - 1 - a.getRandom().nextDouble() * 4, p.z);
                if ((lost ? open(p) : fits(p)) && seen(p)) return p;
            }
            return null;
        }
        /** Blocks of air (or water) under b, counted up to {@link #highest}. */
        private int floor(BlockPos b) {
            int floor = 0;
            while (floor < highest && a.level().getBlockState(b.below(floor + 1)).getCollisionShape(a.level(), b.below(floor + 1)).isEmpty()) floor++;
            return floor;
        }
        /** Free air with two more blocks of air below, whatever the ground is like: good enough on the way down. */
        private boolean open(Vec3 p) {
            BlockPos b = BlockPos.containing(p);
            return a.level().isLoaded(b) && a.level().getBlockState(b).isAir() && a.level().getBlockState(b.below()).isAir() && a.level().getBlockState(b.below(2)).isAir()
                && a.level().noCollision(a, a.getDimensions(a.getPose()).makeBoundingBox(p));
        }
        protected double height() { return a.getY() + (a.getRandom().nextDouble() - 0.5) * range * 0.5; }
        protected boolean fits(Vec3 p) {
            BlockPos b = BlockPos.containing(p);
            if (!a.level().isLoaded(b)) return false;
            int floor = floor(b);
            return a.level().getBlockState(b).isAir() && floor >= lowest && floor < highest && a.level().noCollision(a, a.getDimensions(a.getPose()).makeBoundingBox(p));
        }
        protected boolean seen(Vec3 p) {
            if (!a.level().isLoaded(BlockPos.containing(p))) return false;
            Vec3 from = a.position().add(0, a.getBbHeight() * 0.5, 0);
            return a.level().clip(new ClipContext(from, p.add(0, a.getBbHeight() * 0.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a)).getType() == HitResult.Type.MISS;
        }
    }

    /** Flyers: every now and then pick clear, dry ground close by, come down on it and settle (the perch pose does the last bit). */
    static final class Land extends Goal {
        private final WildAnimal a;
        private final int chance, quiet;
        private final Runnable settle;
        private Vec3 spot;
        private int giveUp;
        Land(WildAnimal a, int quiet, int chance, Runnable settle) { this.a = a; this.quiet = quiet; this.chance = chance; this.settle = settle; setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() {
            if (a.still() || a.action() != null || a.calm < quiet || a.getRandom().nextInt(chance) != 0) return false;
            for (int i = 0; i < 10; i++) {
                BlockPos.MutableBlockPos p = BlockPos.containing(a.getX() + a.getRandom().nextInt(17) - 8, a.getY(), a.getZ() + a.getRandom().nextInt(17) - 8).mutable();
                int down = 0;
                while (down++ < 14 && a.level().isLoaded(p) && a.level().getBlockState(p).getCollisionShape(a.level(), p).isEmpty() && a.level().getFluidState(p).isEmpty()) p.move(0, -1, 0);
                if (down < 2 || down > 14 || !a.level().isLoaded(p) || !a.level().getFluidState(p).isEmpty() || !a.level().getFluidState(p.above()).isEmpty()) continue;
                double top = a.level().getBlockState(p).getCollisionShape(a.level(), p).max(net.minecraft.core.Direction.Axis.Y);
                Vec3 at = new Vec3(p.getX() + 0.5, p.getY() + top + 0.01, p.getZ() + 0.5);
                if (!a.level().noCollision(a, a.getDimensions(a.getPose()).makeBoundingBox(at)) || !sees(at)) continue;
                spot = at;
                return true;
            }
            return false;
        }
        private boolean sees(Vec3 at) {
            return a.level().clip(new ClipContext(a.position().add(0, a.getBbHeight() * 0.5, 0), at.add(0, 0.6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a)).getType() == HitResult.Type.MISS;
        }
        @Override public void start() { giveUp = 160; a.getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, 0.8); }
        @Override public boolean canContinueToUse() { return !a.still() && a.getTarget() == null && a.hurtTime == 0 && --giveUp > 0; }
        @Override public void tick() {
            Vec3 d = spot.subtract(a.position());
            if (d.horizontalDistanceSqr() < Mth.square(a.getBbWidth() * 0.4 + 0.5) && d.y > -(a.getBbWidth() * 0.4 + 0.7)) { a.setDeltaMovement(Vec3.ZERO); settle.run(); }
            else if (!a.getMoveControl().hasWanted()) a.getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, 0.8);
        }
    }

    /** Go (or fly) to a spot the species picks, then do something there. */
    static final class Visit extends Goal {
        private final WildAnimal a;
        private final int chance;
        private final double speed;
        private final java.util.function.Supplier<Vec3> where;
        private final Runnable there;
        private Vec3 spot;
        private int giveUp, rest, tries, again;
        Visit(WildAnimal a, int chance, double speed, java.util.function.Supplier<Vec3> where, Runnable there) {
            this.a = a; this.chance = chance; this.speed = speed; this.where = where; this.there = there; setFlags(EnumSet.of(Flag.MOVE));
        }
        @Override public boolean canUse() {
            if (rest > 0) { rest--; return false; }
            if (a.still() || a.action() != null || a.pose() != null || a.getTarget() != null || a.getRandom().nextInt(reducedTickDelay(chance)) != 0) return false;
            spot = where.get();
            return spot != null;
        }
        @Override public void start() { giveUp = 200; tries = 0; again = 20; go(); }
        private void go() {
            if (a.free()) a.getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, speed);
            else a.getNavigation().moveTo(spot.x, spot.y, spot.z, speed);
        }
        @Override public boolean canContinueToUse() { return spot != null && !a.still() && a.getTarget() == null && a.hurtTime == 0 && --giveUp > 0; }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            if (spot == null) return;
            double near = a.free() ? a.getBbWidth() * 0.35 + 0.5 : a.getBbWidth() * 0.5 + 0.7;
            if (a.distanceToSqr(spot) < near * near) {
                if (a.free()) { a.setPos(spot.x, spot.y, spot.z); a.setDeltaMovement(Vec3.ZERO); } else a.getNavigation().stop();
                spot = null;
                there.run();
            } else if (a.free()) {
                if (!a.getMoveControl().hasWanted()) go();
            } else if (a.getNavigation().isDone() && --again <= 0) {
                again = 20;
                if (++tries > 3) { spot = null; rest = 100; } else go();
            }
        }
    }

    /** Keep company with a player: close enough to be seen, far enough not to be in the way. */
    static final class Escort extends Goal {
        private final WildAnimal a;
        private final double speed, near, far;
        private final Predicate<net.minecraft.world.entity.player.Player> whom;
        private net.minecraft.world.entity.player.Player who;
        private int repath;
        Escort(WildAnimal a, double speed, double near, double far, Predicate<net.minecraft.world.entity.player.Player> whom) {
            this.a = a; this.speed = speed; this.near = near; this.far = far; this.whom = whom; setFlags(EnumSet.of(Flag.MOVE));
        }
        @Override public boolean canUse() {
            if (a.still() || a.action() != null || a.getTarget() != null) return false;
            who = a.level().getNearestPlayer(a, 20);
            return who != null && !who.isSpectator() && a.distanceToSqr(who) > far * far && whom.test(who);
        }
        @Override public boolean canContinueToUse() { return who != null && who.isAlive() && a.getTarget() == null && a.distanceToSqr(who) > near * near && whom.test(who); }
        @Override public void start() { repath = 0; }
        @Override public void stop() { who = null; a.getNavigation().stop(); }
        @Override public void tick() { if (who != null && --repath <= 0) { repath = 10; a.getNavigation().moveTo(who, speed); } }
    }

    /** Walk about. */
    static final class Stroll extends RandomStrollGoal {
        private final WildAnimal a;
        private final Predicate<BlockPos> liked;
        Stroll(WildAnimal a, double speed, int interval, @Nullable Predicate<BlockPos> liked) { super(a, speed, interval, false); this.a = a; this.liked = liked; }
        /** Vanilla's, but also with a passenger: a bird on the back is no rider. */
        @Override public boolean canUse() {
            if (a.still() || a.action() != null || a.pose() != null) return false;
            if (!forceTrigger && a.getRandom().nextInt(reducedTickDelay(interval)) != 0) return false;
            Vec3 to = getPosition();
            if (to == null) return false;
            wantedX = to.x;
            wantedY = to.y;
            wantedZ = to.z;
            forceTrigger = false;
            return true;
        }
        @Override public boolean canContinueToUse() { return !a.still() && !a.getNavigation().isDone(); }
        @Nullable @Override protected Vec3 getPosition() {
            for (int i = 0; i < (liked == null ? 1 : 8); i++) {
                Vec3 p = LandRandomPos.getPos(a, 12, 5);
                if (p != null && (liked == null || liked.test(BlockPos.containing(p)))) return p;
            }
            return null;
        }
    }

    /** Hold a quiet pose (graze, rest, perch, groom) for a while; anything exciting ends it. */
    static final class Pause extends Goal {
        private final WildAnimal a;
        private final String clip;
        private final int chance, min, max;
        private final Predicate<WildAnimal> where;
        private int left;
        Pause(WildAnimal a, String clip, int chance, int min, int max, @Nullable Predicate<WildAnimal> where) {
            this.a = a; this.clip = clip; this.chance = chance; this.min = min; this.max = max; this.where = where; setFlags(EnumSet.of(Flag.MOVE));
        }
        @Override public boolean canUse() {
            if (a.posed(clip) && a.action() == null) {
                if (a.getTarget() == null && a.hurtTime == 0) return true;
                a.pose(null);
            }
            return a.rig.has(clip) && !a.still() && a.pose() == null && a.action() == null && a.getTarget() == null && a.calm > 60
                && a.getRandom().nextInt(reducedTickDelay(chance)) == 0 && (where == null || where.test(a));
        }
        @Override public boolean canContinueToUse() { return left > 0 && a.posed(clip) && a.getTarget() == null && a.hurtTime == 0; }
        @Override public void start() { left = min + a.getRandom().nextInt(max - min + 1); a.getNavigation().stop(); a.pose(clip); }
        @Override public void stop() { if (a.posed(clip)) a.pose(null); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() { left--; a.getNavigation().stop(); }
    }

    // ------------------------------------------------------------------ families

    private static void go(WildAnimal a, Vec3 to, double speed) {
        if (a.free()) a.getMoveControl().setWantedPosition(to.x, to.y, to.z, speed);
        else a.getNavigation().moveTo(to.x, to.y, to.z, speed);
    }
    private static List<WildAnimal> kin(WildAnimal a, double range, Predicate<WildAnimal> which) {
        return a.level().getEntitiesOfClass(WildAnimal.class, a.getBoundingBox().inflate(range, range * 0.5, range), o -> o != a && o.kind == a.kind && o.isAlive() && which.test(o));
    }
    private static @Nullable WildAnimal nearest(WildAnimal a, List<WildAnimal> of) {
        return of.stream().min(java.util.Comparator.comparingDouble(a::distanceToSqr)).orElse(null);
    }

    /** The young run from whatever hurts them, even where their parents would stand and fight. */
    static final class Scared extends PanicGoal {
        private final WildAnimal a;
        Scared(WildAnimal a) { super(a, 1.7); this.a = a; }
        @Override public boolean canUse() { return a.isBaby() && !a.still() && super.canUse(); }
    }

    /** Comes to whoever holds out what it likes. */
    static final class Fed extends TemptGoal {
        private final WildAnimal a;
        Fed(WildAnimal a) { super(a, 1.1, Ingredient.of(a.kind.food), false); this.a = a; }
        private boolean may() { return !a.still() && a.getTarget() == null && player != null && a.trusts(player); }
        @Override public boolean canUse() { return !a.still() && a.getTarget() == null && super.canUse() && may(); }
        @Override public boolean canContinueToUse() { return may() && super.canContinueToUse(); }
    }

    /** Two that have been fed walk up to each other; after a moment there are three. */
    static final class Court extends Goal {
        private final WildAnimal a;
        private WildAnimal mate;
        private int together, repath;
        Court(WildAnimal a) { this.a = a; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            if (!a.inLove() || a.still()) return false;
            mate = nearest(a, kin(a, 20, WildAnimal::inLove));
            return mate != null;
        }
        @Override public boolean canContinueToUse() { return a.inLove() && !a.still() && mate != null && mate.isAlive() && mate.inLove() && a.distanceToSqr(mate) < 36 * 36; }
        @Override public void start() { together = repath = 0; a.pose(null); }
        @Override public void stop() { mate = null; a.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            a.getLookControl().setLookAt(mate, 10f, 30f);
            boolean close = a.distanceToSqr(mate) < Mth.square((a.getBbWidth() + mate.getBbWidth()) * 0.5 + 1.3);
            if (close) { if (!a.free()) a.getNavigation().stop(); }
            else if (--repath <= 0) { repath = 10; go(a, mate.position(), 1.0); }
            if (close && ++together >= 60) a.bear(mate);
        }
    }

    /** The young keep to a grown one of their kind. */
    static final class Follow extends Goal {
        private final WildAnimal a;
        private WildAnimal parent;
        private int wait, repath;
        Follow(WildAnimal a) { this.a = a; wait = a.getRandom().nextInt(40); setFlags(EnumSet.of(Flag.MOVE)); }
        private double near() { return parent.getBbWidth() * 0.5 + 1.6; }
        @Override public boolean canUse() {
            if (!a.isBaby() || a.still() || a.action() != null || --wait > 0) return false;
            wait = 20;
            parent = nearest(a, kin(a, 20, o -> !o.isBaby()));
            return parent != null && a.distanceToSqr(parent) > Mth.square(near() + 3);
        }
        @Override public boolean canContinueToUse() { return a.isBaby() && !a.still() && parent != null && parent.isAlive() && a.distanceToSqr(parent) > Mth.square(near()) && a.distanceToSqr(parent) < 32 * 32; }
        @Override public void start() { repath = 0; a.pose(null); }
        @Override public void stop() { parent = null; a.getNavigation().stop(); }
        @Override public void tick() { if (--repath <= 0) { repath = 5; go(a, parent.position(), a.distanceToSqr(parent) > 100 ? 1.5 : 1.15); } }
    }

    /** Now and then a young one has to run about, for no reason at all. */
    static final class Play extends Goal {
        private final WildAnimal a;
        private int left;
        Play(WildAnimal a) { this.a = a; setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP)); }
        @Override public boolean canUse() { return a.isBaby() && !a.still() && a.pose() == null && a.action() == null && a.calm > 100 && a.onGround() && a.getRandom().nextInt(reducedTickDelay(500)) == 0; }
        @Override public boolean canContinueToUse() { return left > 0 && a.isBaby() && !a.still() && a.hurtTime == 0; }
        @Override public void start() { left = 80 + a.getRandom().nextInt(100); }
        @Override public void stop() { a.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            left--;
            if (a.getNavigation().isDone()) {
                Vec3 p = LandRandomPos.getPos(a, 6, 2);
                if (p != null) a.getNavigation().moveTo(p.x, p.y, p.z, 1.6);
            }
            if (left % 23 == 0 && a.onGround()) a.getJumpControl().jump();
        }
    }

    /** Pick a fight only when the species says so. */
    static <T extends LivingEntity> NearestAttackableTargetGoal<T> prey(WildAnimal a, Class<T> type, int interval, Predicate<LivingEntity> when) {
        return new NearestAttackableTargetGoal<>(a, type, interval, true, false, t -> !a.still() && WildAnimal.fair(t) && when.test(t));
    }
}
