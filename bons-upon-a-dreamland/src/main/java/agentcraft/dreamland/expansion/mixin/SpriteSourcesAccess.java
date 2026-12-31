package agentcraft.dreamland.expansion.mixin;

import com.mojang.serialization.Codec;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Client only. Vanilla keeps the door to its list of sprite sources closed. */
@Mixin(SpriteSources.class)
public interface SpriteSourcesAccess {

	@Invoker("register")
	static SpriteSourceType dlx$register(String name, Codec<? extends SpriteSource> codec) {
		throw new AssertionError();
	}
}
