package org.mtools.mountools_for_axiom.client.mountain;

import imgui.moulberry92.ImGui;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;

/** A flat-topped plateau with banded terracotta cliffs, in the style of a mesa biome. */
public class MesaMountainTool extends AbstractMountainTool {

    private final float[] plateauEdgeFraction = {0.15f};
    private final int[] bandThickness = {4};

    private final BlockSlot topBlock = new BlockSlot(Blocks.RED_SAND.defaultBlockState());
    private final BlockSlot[] bandPalette = {
            new BlockSlot(Blocks.TERRACOTTA.defaultBlockState()),
            new BlockSlot(BlockChoices.byId("orange_terracotta").defaultBlockState()),
            new BlockSlot(BlockChoices.byId("red_terracotta").defaultBlockState()),
            new BlockSlot(BlockChoices.byId("brown_terracotta").defaultBlockState()),
            new BlockSlot(BlockChoices.byId("yellow_terracotta").defaultBlockState()),
            new BlockSlot(BlockChoices.byId("white_terracotta").defaultBlockState())
    };

    @Override
    public String name() {
        return "Mountain: Mesa";
    }

    @Override
    protected boolean supportsSnowCap() {
        return false;
    }

    @Override
    protected boolean renderExtraOptions() {
        ImGui.separator();
        boolean changed = ImGui.sliderFloat("Plateau Edge", plateauEdgeFraction, 0.05f, 0.4f);
        changed |= ImGui.sliderInt("Band Thickness", bandThickness, 2, 8);
        changed |= topBlock.render("Top Block");
        for (int i = 0; i < bandPalette.length; i++) {
            changed |= bandPalette[i].render("Band " + (i + 1));
        }
        return changed;
    }

    @Override
    protected int columnHeight(int dx, int dz, double dist) {
        int radius = settings.radius[0];
        double t = Math.max(0.0, Math.min(1.0, 1.0 - dist / radius));
        double shaped = Math.min(1.0, t / (1.0 - plateauEdgeFraction[0]));
        double noise = NoiseUtil.fbm(dx * settings.noiseScale[0], dz * settings.noiseScale[0], settings.seed[0], 2);

        double h = shaped * settings.height[0] + noise * settings.roughness[0] * settings.height[0] * 0.08;
        return Math.max(0, (int) Math.round(h));
    }

    @Override
    protected BlockState blockForLayer(int dx, int dz, int dy, int columnHeight) {
        if (dy >= columnHeight - 2) {
            return topBlock.state();
        }
        int band = (dy / Math.max(1, bandThickness[0])) % bandPalette.length;
        return bandPalette[band].state();
    }
}