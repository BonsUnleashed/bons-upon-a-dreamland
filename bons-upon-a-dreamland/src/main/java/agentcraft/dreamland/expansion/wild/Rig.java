package agentcraft.dreamland.expansion.wild;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.RawAnimation;

/** What the game needs to know about a creature's model: clip names and lengths, stride, eyelids, breathing, loose parts.
 * Read once per kind from the jar (assets/dreamland_expansion/rigs/<id>.json, written by package_creatures.py), on both sides. */
public final class Rig {
    public record Breath(float rate, List<BreathBone> bones) {}
    public record BreathBone(String bone, float[] rot, float[] pos) {}
    public record Chain(List<String> bones, char axis, float drag) {}

    private static final Map<Kind, Rig> CACHE = new EnumMap<>(Kind.class);

    public final float scale;
    public final boolean translucent, glow;
    public final int variants;
    public final List<String> lids = new ArrayList<>();
    public final List<Chain> chains = new ArrayList<>();
    public final List<float[]> seats = new ArrayList<>();
    public Breath breath;
    /** Blocks per second at which the walk/run clip's feet do not slide, or 0 when the clip has no planted feet. */
    public final float walkSpeed, runSpeed;
    private final List<String> clips = new ArrayList<>();
    private final Map<String, Float> lengths = new HashMap<>();
    private final Map<String, RawAnimation> loops = new HashMap<>(), once = new HashMap<>();
    private final String id;

    public static synchronized Rig of(Kind kind) { return CACHE.computeIfAbsent(kind, Rig::new); }

    private Rig(Kind kind) {
        id = kind.id;
        JsonObject j;
        try (InputStream in = Rig.class.getResourceAsStream("/assets/dreamland_expansion/rigs/" + kind.id + ".json")) {
            if (in == null) throw new IllegalStateException("missing rig file for " + kind.id);
            j = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("unreadable rig file for " + kind.id, e);
        }
        scale = j.get("scale").getAsFloat();
        translucent = j.get("translucent").getAsBoolean();
        glow = j.get("glow").getAsBoolean();
        variants = Math.max(1, j.get("variants").getAsInt());
        walkSpeed = j.get("walk_speed").getAsFloat();
        runSpeed = j.get("run_speed").getAsFloat();
        for (JsonElement e : j.getAsJsonArray("lids")) lids.add(e.getAsString());
        for (JsonElement e : j.getAsJsonArray("chains")) {
            JsonObject c = e.getAsJsonObject();
            List<String> bones = new ArrayList<>();
            for (JsonElement b : c.getAsJsonArray("bones")) bones.add(b.getAsString());
            chains.add(new Chain(bones, c.get("axis").getAsString().charAt(0), c.get("drag").getAsFloat()));
        }
        for (JsonElement e : j.getAsJsonArray("seats")) seats.add(floats(e.getAsJsonArray()));
        if (j.has("breath")) {
            JsonObject b = j.getAsJsonObject("breath");
            List<BreathBone> bones = new ArrayList<>();
            for (JsonElement e : b.getAsJsonArray("bones")) {
                JsonObject o = e.getAsJsonObject();
                bones.add(new BreathBone(o.get("bone").getAsString(), o.has("rot") ? floats(o.getAsJsonArray("rot")) : new float[3],
                    o.has("pos") ? floats(o.getAsJsonArray("pos")) : new float[3]));
            }
            breath = new Breath(b.get("rate").getAsFloat(), bones);
        }
        JsonObject c = j.getAsJsonObject("clips");
        List<String> names = new ArrayList<>(c.keySet());
        java.util.Collections.sort(names);              // the same order on both sides: the index travels over the network
        for (String n : names) { clips.add(n); lengths.put(n, c.get(n).getAsFloat()); }
    }

    private static float[] floats(JsonArray a) {
        float[] f = new float[a.size()];
        for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat();
        return f;
    }

    public boolean has(String clip) { return lengths.containsKey(clip); }
    public int ticks(String clip) { return Math.max(1, Math.round(lengths.getOrDefault(clip, 0.05f) * 20f)); }
    /** 1-based; 0 = no clip. */
    public byte index(String clip) { return (byte) (clips.indexOf(clip) + 1); }
    public String name(int index) { return index > 0 && index <= clips.size() ? clips.get(index - 1) : null; }
    public RawAnimation loop(String clip) {
        return loops.computeIfAbsent(clip, c -> RawAnimation.begin().then("animation." + id + "." + c, Animation.LoopType.LOOP));
    }
    /** Plays once and holds its last frame: the server decides when an action ends. */
    public RawAnimation once(String clip) {
        return once.computeIfAbsent(clip, c -> RawAnimation.begin().then("animation." + id + "." + c, Animation.LoopType.HOLD_ON_LAST_FRAME));
    }
}
