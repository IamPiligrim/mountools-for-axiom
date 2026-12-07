package org.mtools.mountools_for_axiom.client.mountain;

import imgui.moulberry92.ImGui;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;

/** A jagged, terraced peak with cliff-like rock bands. */
public class RockyPeakMountainTool extends AbstractMountainTool {

    private final int[] terraceSteps = {5};

    private final BlockSlot[] rockPalette = {
            new BlockSlot(Blocks.STONE.defaultBlockState()),
            new BlockSlot(Blocks.COBBLESTONE.defaultBlockState()),
            new BlockSlot(Blocks.ANDESITE.defaultBlockState()),
            new BlockSlot(Blocks.GRAVEL.defaultBlockState())
    };

    @Override
    public String name() {
        return "Mountain: Rocky Peak";
    }

    @Override
    protected boolean renderExtraOptions() {
        ImGui.separator();
        boolean changed = ImGui.sliderInt("Terrace Steps", terraceSteps, 1, 12);
        for (int i = 0; i < rockPalette.length; i++) {
            changed |= rockPalette[i].render("Rock " + (i + 1));
        }
        return changed;
    }

    @Override
    protected int columnHeight(int dx, int dz, double dist) {
        int radius = settings.radius[0];
        double t = Math.max(0.0, 1.0 - dist / radius);
        double shaped = Math.pow(t, 0.6);
        double noise = NoiseUtil.fbm(dx * settings.noiseScale[0], dz * settings.noiseScale[0], settings.seed[0], 4);

        double raw = shaped * settings.height[0] + noise * settings.roughness[0] * settings.height[0] * 0.4;
        raw = Math.max(0.0, raw);

        int steps = terraceSteps[0];
        if (steps <= 1) {
            return (int) Math.round(raw);
        }
        double terraceSize = settings.height[0] / (double) steps;
        return (int) (Math.floor(raw / terraceSize) * terraceSize);
    }

    @Override
    protected BlockState blockForLayer(int dx, int dz, int dy, int columnHeight) {
        double topFraction = (double) dy / columnHeight;
        boolean isTop = dy == columnHeight - 1;

        if (settings.snowCap[0] && topFraction >= 1.0 - settings.snowFraction[0]) {
            return isTop ? settings.snowBlock.state() : rockAt(dx, dz, dy);
        }
        return rockAt(dx, dz, dy);
    }

    private BlockState rockAt(int dx, int dz, int dy) {
        long h = (long) dx * 341873128712L + (long) dz * 132897987541L + (long) dy * 1013904223L + settings.seed[0];
        int index = (int) ((h ^ (h >>> 16)) & 0x7fffffff) % rockPalette.length;
        return rockPalette[index].state();
    }
}