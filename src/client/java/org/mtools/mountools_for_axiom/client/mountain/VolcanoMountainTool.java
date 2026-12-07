package org.mtools.mountools_for_axiom.client.mountain;

import imgui.moulberry92.ImGui;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;

/** A cone with a lava-filled crater carved into its peak. */
public class VolcanoMountainTool extends AbstractMountainTool {

    private final float[] craterRadiusFraction = {0.35f};
    private final float[] craterDepthFraction = {0.55f};
    private final boolean[] lavaEnabled = {true};
    private final float[] lavaFillFraction = {0.6f};

    private final BlockSlot lavaBlock = new BlockSlot(Blocks.LAVA.defaultBlockState());
    private final BlockSlot glowBlock = new BlockSlot(Blocks.MAGMA_BLOCK.defaultBlockState());
    private final BlockSlot rockMain = new BlockSlot(Blocks.BLACKSTONE.defaultBlockState());
    private final BlockSlot rockAlt = new BlockSlot(Blocks.BASALT.defaultBlockState());

    @Override
    public String name() {
        return "Mountain: Volcano";
    }

    @Override
    protected boolean supportsSnowCap() {
        return false;
    }

    @Override
    protected boolean renderExtraOptions() {
        ImGui.separator();
        boolean changed = ImGui.sliderFloat("Crater Radius", craterRadiusFraction, 0.1f, 0.6f);
        changed |= ImGui.sliderFloat("Crater Depth", craterDepthFraction, 0.1f, 0.9f);
        // ImGui.checkbox returns whether it was clicked this frame (not the new value); flip our flag.
        if (ImGui.checkbox("Lava", lavaEnabled[0])) {
            lavaEnabled[0] = !lavaEnabled[0];
            changed = true;
        }
        if (lavaEnabled[0]) {
            changed |= ImGui.sliderFloat("Lava Fill", lavaFillFraction, 0.1f, 1.0f);
            changed |= lavaBlock.render("Lava Block");
        }
        changed |= rockMain.render("Rock Block");
        changed |= rockAlt.render("Rock Block (alt)");
        changed |= glowBlock.render("Glow Block");
        return changed;
    }

    private double coneHeightAt(double dist) {
        int radius = settings.radius[0];
        double t = Math.max(0.0, 1.0 - dist / radius);
        return t * t * (3 - 2 * t) * settings.height[0];
    }

    private double craterRadius() {
        return craterRadiusFraction[0] * settings.radius[0];
    }

    private int craterFloorHeight() {
        double rimReference = coneHeightAt(craterRadius());
        return Math.max(1, (int) Math.round(rimReference * (1.0 - craterDepthFraction[0])));
    }

    private int craterLavaLevel(int floorHeight) {
        double rimReference = coneHeightAt(craterRadius());
        return floorHeight + (int) Math.round((rimReference - floorHeight) * lavaFillFraction[0]);
    }

    @Override
    protected int columnHeight(int dx, int dz, double dist) {
        if (dist < craterRadius()) {
            int floorHeight = craterFloorHeight();
            return lavaEnabled[0] ? Math.max(floorHeight, craterLavaLevel(floorHeight)) : floorHeight;
        }

        double noise = NoiseUtil.fbm(dx * settings.noiseScale[0], dz * settings.noiseScale[0], settings.seed[0], 3);
        double h = coneHeightAt(dist) + noise * settings.roughness[0] * settings.height[0] * 0.15;
        return Math.max(0, (int) Math.round(h));
    }

    @Override
    protected BlockState blockForLayer(int dx, int dz, int dy, int columnHeight) {
        double dist = Math.sqrt((double) dx * dx + (double) dz * dz);

        if (dist < craterRadius()) {
            int floorHeight = craterFloorHeight();
            if (lavaEnabled[0] && dy >= floorHeight) {
                return lavaBlock.state();
            }
            return dy == floorHeight - 1 ? speckle(dx, dz, dy, true) : speckle(dx, dz, dy, false);
        }

        boolean isTop = dy == columnHeight - 1;
        return speckle(dx, dz, dy, isTop);
    }

    private BlockState speckle(int dx, int dz, int dy, boolean nearGlow) {
        long h = (long) dx * 341873128712L + (long) dz * 132897987541L + (long) dy * 1013904223L + settings.seed[0];
        int bucket = (int) ((h ^ (h >>> 16)) & 0x7fffffff) % 10;
        if (nearGlow && bucket < 3) {
            return glowBlock.state();
        }
        return bucket < 6 ? rockMain.state() : rockAlt.state();
    }
}