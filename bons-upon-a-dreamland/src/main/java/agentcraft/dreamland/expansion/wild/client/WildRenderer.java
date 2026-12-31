package agentcraft.dreamland.expansion.wild.client;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.wild.WildAnimal;
import agentcraft.dreamland.expansion.wild.Creatures;
import agentcraft.dreamland.expansion.wild.Dreamers;
import agentcraft.dreamland.expansion.wild.Kind;
import agentcraft.dreamland.expansion.wild.Rig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** One renderer for all the creatures. The clips do the acting; this adds what depends on the moment: head look, blinking,
 * breathing, loose parts, banking, and the few species tricks (shorn puffs, a drone's load, a crab's crystals). */
public final class WildRenderer extends GeoEntityRenderer<WildAnimal> {
    private final Rig rig;
    private final Kind kind;

    public WildRenderer(EntityRendererProvider.Context context, Kind kind) {
        super(context, new Model(kind));
        this.kind = kind;
        rig = Rig.of(kind);
        shadowRadius = kind.mode == Kind.Mode.GROUND ? Math.min(1.6f, kind.width * 0.5f) : 0f;
        if (rig.glow) addRenderLayer(new AutoGlowingGeoLayer<>(this) {
            @Override public void render(PoseStack pose, WildAnimal a, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float partial, int light, int overlay) {
                if (a.lit()) super.render(pose, a, model, type, buffers, buffer, partial, light, overlay);
            }
        });
    }

    /** What carries glowing jelly, crystal or a lantern pod is lit by it. The game lights a creature by the one spot at its eyes, and in the halls that spot
     * is dim however bright the floor is: the queen was a black shape on a lit platform. */
    @Override protected int getBlockLightLevel(WildAnimal a, BlockPos at) {
        int around = super.getBlockLightLevel(a, at);
        if (!a.isAlive() || !a.lit()) return around;
        return Math.max(around, switch (kind) {
            case MOONBELL -> 14;
            case HIVE_QUEEN -> 13;
            case HIVE_DRONE, JELLYPOT, GILT_LION -> 11;
            case STILTWALKER, PEARLMAW -> 9;
            case GILDCRAB, SILKFIN -> 8;
            case DAWNHART -> 7;
            default -> 0;
        });
    }

    /** A sound key of an animation file: "event/volume/pitch". */
    public static void clipSound(WildAnimal a, String key) {
        if (Minecraft.getInstance().level != a.level() || a.isRemoved()) return;
        String[] p = key.split("/(?=[0-9.]+(?:/|$))");
        SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.tryParse(p[0]));
        if (s == null) return;
        float volume = p.length > 1 ? Float.parseFloat(p[1]) : 1f, pitch = p.length > 2 ? Float.parseFloat(p[2]) : 1f;
        a.level().playLocalSound(a.getX(), a.getY() + a.getBbHeight() * 0.5, a.getZ(), s, a.getSoundSource(), volume, pitch * (0.95f + a.getRandom().nextFloat() * 0.1f), false);
    }

    @Override public RenderType getRenderType(WildAnimal a, ResourceLocation texture, MultiBufferSource buffers, float partial) {
        return rig.translucent ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);
    }
    @Override protected float getDeathMaxRotation(WildAnimal a) { return 0f; }           // the death clip does it

    @Override public void scaleModelForRender(float width, float height, PoseStack pose, WildAnimal a, BakedGeoModel model, boolean again, float partial, int light, int overlay) {
        float own = rig.scale * a.getScale() * (0.95f + 0.10f * (a.getUUID().getLeastSignificantBits() & 255) / 255f);
        super.scaleModelForRender(width * own, height * own, pose, a, model, again, partial, light, overlay);
    }

    @Override protected void applyRotations(WildAnimal a, PoseStack pose, float age, float yaw, float partial) {
        super.applyRotations(a, pose, age, yaw, partial);
        float bank = a.bank(partial), tilt = a.tilt(partial);
        if (Math.abs(bank) < 0.05f && Math.abs(tilt) < 0.05f || a.deathTime > 0) return;
        float centre = a.getBbHeight() * 0.5f;
        pose.translate(0, centre, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(-bank));
        pose.mulPose(Axis.XP.rotationDegrees(tilt));                                       // the nose points down local -Z: positive lifts it
        pose.translate(0, -centre, 0);
    }

    private static final class Model extends GeoModel<WildAnimal> {
        private final ResourceLocation geometry, clips;
        private final ResourceLocation[] skins;
        private final Rig rig;
        private final Kind kind;
        Model(Kind kind) {
            this.kind = kind;
            rig = Rig.of(kind);
            geometry = DreamlandExpansion.id("geo/" + kind.id + ".geo.json");
            clips = DreamlandExpansion.id("animations/" + kind.id + ".animation.json");
            skins = new ResourceLocation[rig.variants];
            for (int i = 0; i < skins.length; i++) skins[i] = DreamlandExpansion.id("textures/entity/wild/" + kind.id + (i == 0 ? "" : "_v" + i) + ".png");
        }
        @Override public ResourceLocation getModelResource(WildAnimal a) { return geometry; }
        @Override public ResourceLocation getTextureResource(WildAnimal a) { return skins[a.variant()]; }
        @Override public ResourceLocation getAnimationResource(WildAnimal a) { return clips; }

        /** Bones are shared by every animal of the kind: whatever is set here must be set on every frame, and what is added must not stick. */
        @Override public void setCustomAnimations(WildAnimal a, long instance, AnimationState<WildAnimal> state) {
            float partial = state.getPartialTick(), time = a.tickCount + partial + (instance & 1023);
            boolean alive = a.isAlive() && a.deathTime <= 0;
            String action = a.action(), pose = a.pose();

            if (alive && !a.still()) {
                EntityModelData look = state.getData(DataTickets.ENTITY_MODEL_DATA);
                CoreGeoBone head = bone("head");
                if (look != null && head != null) {
                    float reach = action == null && pose == null ? 1f : 0.35f;
                    float up = kind == Kind.PEARLMAW ? 12f : 35f, round = kind == Kind.PEARLMAW ? 30f : 55f;       // between two shells there is no room for more
                    head.setRotX(head.getRotX() + Mth.clamp(look.headPitch(), -up, up) * reach * Mth.DEG_TO_RAD);
                    head.setRotY(head.getRotY() + Mth.clamp(look.netHeadYaw(), -round, round) * reach * Mth.DEG_TO_RAD);
                    head.resetStateChanges();
                }
            }
            if (alive && rig.breath != null) {
                float in = 0.5f - 0.5f * Mth.cos(time / 20f * rig.breath.rate() / 60f * Mth.TWO_PI);
                for (Rig.BreathBone b : rig.breath.bones()) {
                    CoreGeoBone bone = bone(b.bone());
                    if (bone == null) continue;
                    bone.setRotX(bone.getRotX() + b.rot()[0] * in * Mth.DEG_TO_RAD);
                    bone.setRotY(bone.getRotY() + b.rot()[1] * in * Mth.DEG_TO_RAD);
                    bone.setRotZ(bone.getRotZ() + b.rot()[2] * in * Mth.DEG_TO_RAD);
                    bone.setPosX(bone.getPosX() + b.pos()[0] * in);
                    bone.setPosY(bone.getPosY() + b.pos()[1] * in);
                    bone.setPosZ(bone.getPosZ() + b.pos()[2] * in);
                    bone.resetStateChanges();
                }
            }
            if (alive && !a.still()) for (Rig.Chain c : rig.chains) {      // a coil must not be pulled apart
                float swing = a.swing(partial) * c.drag() / Math.max(1, c.bones().size()) * 1.6f * Mth.DEG_TO_RAD;
                if (Math.abs(swing) < 1.0e-4f) continue;
                for (String name : c.bones()) {
                    CoreGeoBone bone = bone(name);
                    if (bone == null) continue;
                    switch (c.axis()) {
                        case 'x' -> bone.setRotX(bone.getRotX() + swing);
                        case 'z' -> bone.setRotZ(bone.getRotZ() + swing);
                        default -> bone.setRotY(bone.getRotY() + swing);
                    }
                    bone.resetStateChanges();
                }
            }

            boolean asleep = !alive || "idle_rest".equals(pose);
            List<String> lids = rig.lids;
            for (int i = 0; i < lids.size(); i++) {
                boolean shut = asleep || time % (74f + (instance & 31)) < 3.2f || a.hurtTime > 6;
                CoreGeoBone lid = bone(lids.get(i));
                if (lid != null) lid.setHidden(!shut);
            }

            // the young: a big head on a small body, and none of what only grown ones wear
            boolean small = a.isBaby();
            if (small) scale("head", kind == Kind.FLURRY ? 1.15f : 1.4f);
            switch (kind) {
                case MOLDMANE -> {
                    boolean shorn = ((Creatures.Moldmane) a).shorn();
                    for (int i = 1; i <= 5; i++) hide("puff_" + i, shorn || small && i != 2);
                }
                case GEMFOWL -> hide("train", small);
                case MIREHORN -> {
                    for (String s : WAR) hide(s, small);
                    if (small) { scale("horn", 0.45f); scale("horn_small", 0.4f); }
                }
                case DAWNHART -> hide("antlers", small);
                case SILKFIN -> { for (String s : LEAVES) hide(s, small); }
                case HIVE_DRONE -> scale("sac", 0.55f + 0.5f * ((Creatures.HiveDrone) a).load(partial));
                case GILDCRAB -> {
                    int grown = ((Creatures.Gildcrab) a).crystals();
                    for (int i = 1; i <= 4; i++) hide("crystal_" + i, i > grown);
                }
                case PEARLMAW -> hide("pearl", !((Dreamers.Pearlmaw) a).pearl());
                default -> {}
            }
        }
        private static final String[] WAR = {"arrow", "feather_1", "feather_2"};
        private static final String[] LEAVES = {"fin_a_3_r", "fin_a_3_l", "fin_b_3_r", "fin_b_3_l", "fin_j_3_r", "fin_j_3_l", "dorsal_2", "fin_m"};
        private void hide(String name, boolean hidden) {
            CoreGeoBone b = bone(name);
            if (b != null) b.setHidden(hidden);
        }
        /** On top of what the clip does to the bone (the snapshot restores it every frame). */
        private void scale(String name, float s) {
            CoreGeoBone b = bone(name);
            if (b == null) return;
            b.setScaleX(b.getScaleX() * s); b.setScaleY(b.getScaleY() * s); b.setScaleZ(b.getScaleZ() * s);
            b.resetStateChanges();
        }
        private CoreGeoBone bone(String name) { return getAnimationProcessor().getBone(name); }
    }
}
