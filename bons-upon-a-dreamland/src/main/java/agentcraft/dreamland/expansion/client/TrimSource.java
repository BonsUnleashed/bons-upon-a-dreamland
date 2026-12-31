package agentcraft.dreamland.expansion.client;

import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.mixin.SpriteSourcesAccess;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

/**
 * The game only draws the pairs of armour trim and trim material that some atlas file lists. A mod knows its own and
 * vanilla's, never those of another mod, and the pair nobody listed is purple and black. This source looks up what is
 * there: our patterns in every material any mod declares, and every pattern any mod brings in our materials.
 */
public record TrimSource(List<ResourceLocation> textures, Map<String, ResourceLocation> permutations, ResourceLocation paletteKey) implements SpriteSource {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final ResourceLocation ATLAS = new ResourceLocation("atlases/armor_trims.json");
	private static final String PATTERNS = "textures/trims/models/armor";

	private static final Codec<TrimSource> CODEC = RecordCodecBuilder.create(i -> i.group(
			ResourceLocation.CODEC.listOf().fieldOf("textures").forGetter(TrimSource::textures),
			Codec.unboundedMap(Codec.STRING, ResourceLocation.CODEC).fieldOf("permutations").forGetter(TrimSource::permutations),
			ResourceLocation.CODEC.fieldOf("palette_key").forGetter(TrimSource::paletteKey)).apply(i, TrimSource::new));

	private static SpriteSourceType type;

	/** Once, on the main thread, before the first resources are loaded. */
	static void register() {
		if (type == null) {
			type = SpriteSourcesAccess.dlx$register(DreamlandExpansion.MODID + ":every_trim", CODEC);
		}
	}

	@Override
	public void run(ResourceManager manager, Output output) {
		Map<String, ResourceLocation> materials = new LinkedHashMap<>();
		for (Resource file : manager.getResourceStack(ATLAS)) {
			declared(file, materials);
		}
		materials.putAll(permutations);
		materials.values().removeIf(palette -> manager.getResource(TEXTURE_ID_CONVERTER.idToFile(palette)).isEmpty());

		List<ResourceLocation> others = new ArrayList<>();
		for (ResourceLocation file : manager.listResources(PATTERNS, path -> path.getPath().endsWith(".png")).keySet()) {
			ResourceLocation id = TEXTURE_ID_CONVERTER.fileToId(file);
			if (!textures.contains(id)) {
				others.add(id);
			}
		}
		paint(manager, output, textures, materials);
		paint(manager, output, others, permutations);
	}

	/** The materials one atlas file names, whatever kind of source it uses for them (Blueprint has its own). */
	private void declared(Resource file, Map<String, ResourceLocation> into) {
		try (Reader reader = file.openAsReader()) {
			for (JsonElement source : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("sources")) {
				JsonObject o = source.getAsJsonObject();
				if (!o.has("permutations") || !o.has("palette_key") || !paletteKey.equals(ResourceLocation.tryParse(o.get("palette_key").getAsString()))) {
					continue;
				}
				for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("permutations").entrySet()) {
					ResourceLocation palette = ResourceLocation.tryParse(e.getValue().getAsString());
					if (palette != null) {
						into.putIfAbsent(e.getKey(), palette);
					}
				}
			}
		} catch (Exception e) {
			LOGGER.warn("Cannot read the armour trims of {}: {}", file.sourcePackId(), e.toString());
		}
	}

	/** Vanilla's own source does the painting. */
	private void paint(ResourceManager manager, Output output, List<ResourceLocation> patterns, Map<String, ResourceLocation> materials) {
		if (patterns.isEmpty() || materials.isEmpty()) {
			return;
		}
		JsonElement json = CODEC.encodeStart(JsonOps.INSTANCE, new TrimSource(patterns, materials, paletteKey)).getOrThrow(false, LOGGER::error);
		PalettedPermutations.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(false, LOGGER::error).run(manager, output);
	}

	@Override
	public SpriteSourceType type() {
		return type;
	}
}
