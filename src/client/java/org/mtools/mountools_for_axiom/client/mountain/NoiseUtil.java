package org.mtools.mountools_for_axiom.client.mountain;

/**
 * Small self-contained value-noise generator used to perturb mountain profiles.
 * Deterministic for a given (x, z, seed) so previews match the final build.
 */
public final class NoiseUtil {

    private NoiseUtil() {
    }

    private static double hash(int x, int z, long seed) {
        long h = seed;
        h = h * 6364136223846793005L + x * 1442695040888963407L;
        h = h * 6364136223846793005L + z * 1442695040888963407L;
        h ^= (h >>> 33);
        h *= 0xff51afd7ed558ccdL;
        h ^= (h >>> 33);
        return ((h & 0xFFFFFFFFL) / (double) 0xFFFFFFFFL) * 2.0 - 1.0;
    }

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double valueNoise(double x, double z, long seed) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        double tx = smooth(x - x0);
        double tz = smooth(z - z0);
        double v00 = hash(x0, z0, seed);
        double v10 = hash(x0 + 1, z0, seed);
        double v01 = hash(x0, z0 + 1, seed);
        double v11 = hash(x0 + 1, z0 + 1, seed);
        double a = v00 + (v10 - v00) * tx;
        double b = v01 + (v11 - v01) * tx;
        return a + (b - a) * tz;
    }

    /** Fractal Brownian motion sample in roughly [-1, 1]. */
    public static double fbm(double x, double z, long seed, int octaves) {
        double total = 0;
        double amplitude = 1;
        double frequency = 1;
        double maxAmplitude = 0;
        int count = Math.max(1, octaves);
        for (int i = 0; i < count; i++) {
            total += valueNoise(x * frequency, z * frequency, seed + i * 1013L) * amplitude;
            maxAmplitude += amplitude;
            amplitude *= 0.5;
            frequency *= 2.0;
        }
        return maxAmplitude > 0 ? total / maxAmplitude : 0;
    }
}