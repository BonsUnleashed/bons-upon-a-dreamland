package agentcraft.dreamland.expansion.client.particle;

import agentcraft.dreamland.expansion.ExConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;

/**
 * The expansion's ambient particles (#8): one class, eleven styles. Spores and pollen drift with a slowly turning wind
 * (shared by every particle, so a whole cloud moves together); glints and motes glow full bright.
 */
public class DriftParticle extends TextureSheetParticle {

	public enum Style {
		//              size  life  gravity  r     g     b     alpha glow  wind
		SPORE(          0.10F, 140, 0.0008F, 0.82F, 0.86F, 0.74F, 0.85F, false, 1.0F),
		CLOUD(          0.22F,  36, -0.002F, 0.78F, 0.84F, 0.70F, 0.70F, false, 0.4F),
		TAR_MIST(       0.30F,  90, -0.004F, 0.32F, 0.20F, 0.38F, 0.45F, false, 0.6F),
		GOLDEN_MOTE(    0.07F, 120, -0.0006F, 1.00F, 0.84F, 0.36F, 0.95F, true, 0.3F),
		POLLEN(         0.08F, 160, 0.0005F, 1.00F, 0.93F, 0.97F, 0.90F, false, 1.2F),
		HIVE_DUST(      0.09F, 110, 0.0012F, 0.93F, 0.74F, 0.40F, 0.80F, false, 0.2F),
		GLINT(          0.08F,  40, -0.003F, 0.88F, 0.97F, 1.00F, 1.00F, true, 0.0F),
		// 2.0: spores in the breath of a vent (shot upward, glowing) and falling plum petals
		VENT(           0.11F,  70, 0.004F, 0.55F, 1.00F, 0.86F, 0.95F, true, 0.5F),
		PETAL(          0.12F, 260, 0.0016F, 1.00F, 0.86F, 0.93F, 1.00F, false, 1.1F),
		// 2.1: ice crystals that glitter in the morning air, and the sparks of the reef (only in water)
		DUST(           0.05F, 110, 0.0010F, 1.00F, 0.92F, 0.98F, 1.00F, true, 0.8F),
		REEF(           0.05F, 170, -0.0003F, 0.66F, 1.00F, 0.93F, 0.85F, true, 0.0F);

		final float size, gravity, r, g, b, alpha, wind;
		final int life;
		final boolean glow;

		Style(float size, int life, float gravity, float r, float g, float b, float alpha, boolean glow, float wind) {
			this.size = size;
			this.life = life;
			this.gravity = gravity;
			this.r = r;
			this.g = g;
			this.b = b;
			this.alpha = alpha;
			this.glow = glow;
			this.wind = wind;
		}
	}

	private final Style style;
	private final SpriteSet sprites;
	private final float spin;

	protected DriftParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites, Style style) {
		super(level, x, y, z, vx, vy, vz);
		this.style = style;
		this.sprites = sprites;
		this.xd = vx;
		this.yd = vy;
		this.zd = vz;
		if (style == Style.VENT) {
			this.xd *= 0.05D;
			this.zd *= 0.05D;
			this.yd = 0.38D + random.nextFloat() * 0.34D;
		}
		this.quadSize = style.size * (0.7F + random.nextFloat() * 0.6F);
		this.lifetime = (int) (style.life * (0.7F + random.nextFloat() * 0.6F));
		this.gravity = style.gravity;
		this.rCol = style.r * (0.9F + random.nextFloat() * 0.1F);
		this.gCol = style.g * (0.9F + random.nextFloat() * 0.1F);
		this.bCol = style.b * (0.9F + random.nextFloat() * 0.1F);
		this.alpha = style.alpha;
		this.spin = (random.nextFloat() - 0.5F) * 0.08F;
		this.hasPhysics = style != Style.GLINT;
		this.setSpriteFromAge(sprites);
	}

	@Override
	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		if (this.age++ >= this.lifetime) {
			this.remove();
			return;
		}
		this.oRoll = this.roll;
		this.roll += spin;
		this.yd -= gravity;
		if (style.wind > 0.0F && ExConfig.WIND_DRIFT.get()) {
			double t = level.getGameTime() / 2400.0D;
			double angle = Math.sin(t) * 2.4D + Math.sin(t * 2.7D + 1.3D) * 0.9D;
			double strength = 0.004D * style.wind * (0.6D + 0.4D * Math.sin(t * 5.1D));
			this.xd += Math.cos(angle) * strength;
			this.zd += Math.sin(angle) * strength;
		}
		if (style == Style.PETAL) {
			// tumbles from side to side on its way down, and lies still on the ground
			if (this.onGround) {
				this.oRoll = this.roll;
				this.age += 3;
			} else {
				this.xd += Math.sin((this.age + this.lifetime) * 0.13D) * 0.0022D;
				this.roll += Math.sin(this.age * 0.17D) * 0.05F;
			}
		}
		this.move(this.xd, this.yd, this.zd);
		this.xd *= 0.96D;
		this.yd *= 0.96D;
		this.zd *= 0.96D;
		// fade in and out
		float f = (float) this.age / (float) this.lifetime;
		this.alpha = style.alpha * Mth.clamp(Math.min(f * 6.0F, (1.0F - f) * 3.0F), 0.0F, 1.0F);
		if (style == Style.DUST) {
			this.alpha *= 0.45F + 0.55F * Mth.sin((this.age + this.lifetime) * 0.7F) * Mth.sin((this.age + this.lifetime) * 0.7F);
		} else if (style == Style.REEF && (this.age & 3) == 0 && !wet(level, x, y, z)) {
			this.remove();
		}
		this.setSpriteFromAge(sprites);
	}

	private static boolean wet(ClientLevel level, double x, double y, double z) {
		return level.getFluidState(BlockPos.containing(x, y, z)).is(FluidTags.WATER);
	}

	@Override
	protected int getLightColor(float partialTick) {
		return style.glow ? 0xF000F0 : super.getLightColor(partialTick);
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	public static final class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;
		private final Style style;

		public Provider(SpriteSet sprites, Style style) {
			this.sprites = sprites;
			this.style = style;
		}

		/**
		 * particle_scale thins every particle of this kind here, wherever it comes from: the biome ambience (biome
		 * modifiers), the spore clouds and sifting of AmbientEffects, the Purity Ward glints (sweep 2026-10-07: only
		 * AmbientEffects read it, so 0 left most of them on).
		 */
		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
			double scale = ExConfig.PARTICLE_SCALE.get();
			if (scale <= 0.0D || (scale < 1.0D && level.random.nextDouble() >= scale)) {
				return null;
			}
			if (style == Style.REEF && !wet(level, x, y, z)) {
				return null;
			}
			return new DriftParticle(level, x, y, z, vx, vy, vz, sprites, style);
		}
	}
}
