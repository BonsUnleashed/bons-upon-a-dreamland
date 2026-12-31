package agentcraft.dreamland.expansion.world.feature;

/** Smooth seed noise that gathers scenery into areas: dense here, none over there, the same answer in every chunk and on every thread. */
public final class Groves {

	private Groves() {
	}

	/** 0..1, smooth over about `scale` blocks. */
	public static double at(long seed, int salt, double x, double z, double scale) {
		double u = x / scale, w = z / scale;
		int iu = (int) Math.floor(u), iw = (int) Math.floor(w);
		double fu = u - iu, fw = w - iw;
		fu = fu * fu * (3 - 2 * fu);
		fw = fw * fw * (3 - 2 * fw);
		double a = hash(seed, salt, iu, iw), b = hash(seed, salt, iu + 1, iw), c = hash(seed, salt, iu, iw + 1), d = hash(seed, salt, iu + 1, iw + 1);
		return (a + (b - a) * fu) * (1 - fw) + (c + (d - c) * fu) * fw;
	}

	private static double hash(long seed, int salt, int x, int z) {
		long h = seed * 6364136223846793005L + salt * 1442695040888963407L + x * 341873128712L + z * 132897987541L;
		h ^= h >>> 31;
		h *= 0x9E3779B97F4A7C15L;
		h ^= h >>> 29;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 32;
		return (h & 0xFFFFFFL) / (double) 0x1000000L;
	}
}
