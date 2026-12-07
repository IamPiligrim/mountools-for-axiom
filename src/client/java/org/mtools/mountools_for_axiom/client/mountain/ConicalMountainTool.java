package org.mtools.mountools_for_axiom.client.mountain;

import imgui.moulberry92.ImGui;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;

/** A smooth, rounded natural-looking peak. */
public class ConicalMountainTool extends AbstractMountainTool {

    private final int[] smoothingOctaves = {2};

    private final BlockSlot topBlock = new BlockSlot(Blocks.GRASS_BLOCK.defaultBlockState());
    private final BlockSlot soilBlock = new BlockSlot(Blocks.DIRT.defaultBlockState());
    private final BlockSlot baseBlock = new BlockSlot(Blocks.STONE.defaultBlockState());

    @Override
    public String name() {
        return "Mountain: Conical";
    }

    @Override
    protected boolean renderExtraOptions() {
        ImGui.separator();
        boolean changed = ImGui.sliderInt("Smoothing Octaves", smoothingOctaves, 1, 5);
        changed |= topBlock.render("Top Block");
        changed |= soilBlock.render("Sub-surface Block");
        changed |= baseBlock.render("Base Block");
        return changed;
    }

    @Override
    protected int columnHeight(int dx, int dz, double dist) {
        int radius = settings.radius[0];
        double t = Math.max(0.0, 1.0 - dist / radius);
        double shaped = t * t * (3 - 2 * t);
        double noise = NoiseUtil.fbm(dx * settings.noiseScale[0], dz * settings.noiseScale[0],
                settings.seed[0], smoothingOctaves[0]);
        double h = shaped * settings.height[0] + noise * settings.roughness[0] * settings.height[0] * 0.15;
        return Math.max(0, (int) Math.round(h));
    }

    @Override
    protected BlockState blockForLayer(int dx, int dz, int dy, int columnHeight) {
        double topFraction = (double) dy / columnHeight;
        boolean isTop = dy == columnHeight - 1;

        if (settings.snowCap[0] && topFraction >= 1.0 - settings.snowFraction[0]) {
            return isTop ? settings.snowBlock.state() : baseBlock.state();
        }
        if (isTop) {
            return topBlock.state();
        }
        if (dy >= columnHeight - 4) {
            return soilBlock.state();
        }
        return baseBlock.state();
    }
}