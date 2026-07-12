package org.mtools.mountools_for_axiom.client.mountain;

import com.moulberry.axiomclientapi.CustomTool;
import com.moulberry.axiomclientapi.Effects;
import com.moulberry.axiomclientapi.regions.BlockRegion;
import com.moulberry.axiomclientapi.regions.BooleanRegion;
import imgui.moulberry92.ImGui;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.mtools.mountools_for_axiom.client.AxiomIntegration;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * A free-form "drawing" tool: each right-click drops a metaball at the aimed block. Overlapping
 * balls blend into one smooth, organically merged mass (an implicit iso-surface), letting you
 * sculpt ridges and blobby hills point by point. Enter builds the mass; Delete removes the last
 * ball placed so the shape can be refined incrementally.
 *
 * Unlike the other tools this is a true 3D volume (it can bulge and merge), so it does not extend
 * the height-map based {@link AbstractMountainTool}.
 */
public class MetaballMountainTool implements CustomTool {

    /** Voxels outside a ball's nominal radius still get some field, so pad the scan box a little. */
    private static final int MARGIN = 3;
    /** Safety ceiling on the scanned bounding box so a huge brush can't freeze the client. */
    private static final long MAX_VOLUME = 4_000_000L;

    private record Ball(int x, int y, int z, int radius) {
    }

    private final List<Ball> balls = new ArrayList<>();

    private final int[] ballRadius = {8};
    private final float[] threshold = {1.0f};
    private final float[] roughness = {0.3f};
    private final float[] noiseScale = {0.08f};
    private final int[] seed = {ThreadLocalRandom.current().nextInt(1_000_000)};
    private final boolean[] snowCap = {false};
    private final float[] snowFraction = {0.2f};

    private final BlockSlot surfaceBlock = new BlockSlot(Blocks.GRASS_BLOCK.getDefaultState());
    private final BlockSlot interiorBlock = new BlockSlot(Blocks.STONE.getDefaultState());
    private final BlockSlot snowBlock = new BlockSlot(Blocks.SNOW_BLOCK.getDefaultState());

    private BooleanRegion previewRegion;
    private boolean previewDirty = true;

    @Override
    public String name() {
        return "Mountain: Metaball";
    }

    @Override
    public void reset() {
        balls.clear();
        if (previewRegion != null) {
            previewRegion.close();
            previewRegion = null;
        }
        previewDirty = true;
    }

    @Override
    public boolean callUseTool() {
        BlockHitResult hit = AxiomIntegration.toolService().raycastBlock();
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockPos pos = hit.getSide() == Direction.UP ? hit.getBlockPos().up() : hit.getBlockPos();
        balls.add(new Ball(pos.getX(), pos.getY(), pos.getZ(), ballRadius[0]));
        previewDirty = true;
        return true;
    }

    @Override
    public boolean callConfirm() {
        Volume volume = computeVolume();
        if (volume == null) {
            // Nothing placed, an empty result, or a box past the safety ceiling: leave state intact.
            return false;
        }

        BlockRegion region = AxiomIntegration.regionProvider().createBlock();
        for (int lx = 0; lx < volume.sizeX; lx++) {
            for (int ly = 0; ly < volume.sizeY; ly++) {
                for (int lz = 0; lz < volume.sizeZ; lz++) {
                    if (!volume.inside(lx, ly, lz)) {
                        continue;
                    }
                    boolean surface = !volume.inside(lx, ly + 1, lz);
                    region.addBlock(volume.minX + lx, volume.minY + ly, volume.minZ + lz,
                            blockFor(surface, volume.minY + ly, volume.minInsideY, volume.maxInsideY));
                }
            }
        }

        if (!region.isEmpty()) {
            AxiomIntegration.toolService().pushBlockRegionChange(region);
        }
        reset();
        return true;
    }

    @Override
    public boolean callDelete() {
        if (balls.isEmpty()) {
            return false;
        }
        balls.remove(balls.size() - 1);
        previewDirty = true;
        return true;
    }

    @Override
    public void render(Camera camera, float partialTick, long nanos, MatrixStack matrices, Matrix4f projectionMatrix) {
        if (balls.isEmpty()) {
            return;
        }
        if (previewDirty || previewRegion == null) {
            rebuildPreview();
        }
        if (previewRegion != null) {
            // Region holds absolute world coordinates; Axiom subtracts the camera internally, so the
            // extra offset must be zero (see AbstractMountainTool for the same gotcha).
            previewRegion.render(camera, Vec3d.ZERO, matrices, projectionMatrix, nanos, Effects.OUTLINE);
        }
    }

    @Override
    public void displayImguiOptions() {
        if (balls.isEmpty()) {
            ImGui.textWrapped("Right-click to drop metaballs; overlapping ones merge. Enter builds, Delete removes the last ball.");
        } else {
            ImGui.textWrapped(balls.size() + " ball(s) placed. Right-click to add more, Enter to build, Delete to remove the last.");
        }
        ImGui.separator();

        // Ball radius applies to the next ball placed; existing balls keep the size they were dropped
        // with, so changing it does not need a preview rebuild.
        ImGui.sliderInt("Ball Radius", ballRadius, 3, 32);

        boolean fieldChanged = false;
        fieldChanged |= ImGui.sliderFloat("Threshold", threshold, 0.4f, 2.0f);
        fieldChanged |= ImGui.sliderFloat("Roughness", roughness, 0.0f, 1.0f);
        fieldChanged |= ImGui.sliderFloat("Noise Scale", noiseScale, 0.01f, 0.3f);
        fieldChanged |= ImGui.sliderInt("Seed", seed, 0, 999_999);
        if (ImGui.button("Randomize Seed")) {
            seed[0] = ThreadLocalRandom.current().nextInt(1_000_000);
            fieldChanged = true;
        }

        if (ImGui.checkbox("Snow Cap", snowCap[0])) {
            snowCap[0] = !snowCap[0];
        }
        if (snowCap[0]) {
            ImGui.sliderFloat("Snow Fraction", snowFraction, 0.05f, 0.6f);
            snowBlock.render("Snow Block");
        }
        surfaceBlock.render("Surface Block");
        interiorBlock.render("Interior Block");

        // Snow/blocks only recolour the result; only the field shape changes which voxels are solid.
        if (fieldChanged) {
            previewDirty = true;
        }
    }

    private BlockState blockFor(boolean surface, int worldY, int minInsideY, int maxInsideY) {
        if (!surface) {
            return interiorBlock.state();
        }
        if (snowCap[0]) {
            double span = Math.max(1, maxInsideY - minInsideY);
            double fraction = (worldY - minInsideY) / span;
            if (fraction >= 1.0 - snowFraction[0]) {
                return snowBlock.state();
            }
        }
        return surfaceBlock.state();
    }

    private void rebuildPreview() {
        if (previewRegion != null) {
            previewRegion.close();
            previewRegion = null;
        }
        Volume volume = computeVolume();
        if (volume == null) {
            previewDirty = false;
            return;
        }
        previewRegion = AxiomIntegration.regionProvider().createBoolean();
        // Preview only the outer shell (solid voxels touching empty space) to keep the outline light.
        for (int lx = 0; lx < volume.sizeX; lx++) {
            for (int ly = 0; ly < volume.sizeY; ly++) {
                for (int lz = 0; lz < volume.sizeZ; lz++) {
                    if (!volume.inside(lx, ly, lz)) {
                        continue;
                    }
                    if (volume.inside(lx + 1, ly, lz) && volume.inside(lx - 1, ly, lz)
                            && volume.inside(lx, ly + 1, lz) && volume.inside(lx, ly - 1, lz)
                            && volume.inside(lx, ly, lz + 1) && volume.inside(lx, ly, lz - 1)) {
                        continue;
                    }
                    previewRegion.add(volume.minX + lx, volume.minY + ly, volume.minZ + lz);
                }
            }
        }
        previewDirty = false;
    }

    /** Scans the metaball field into a solid/empty grid, or returns null if empty or oversized. */
    private Volume computeVolume() {
        if (balls.isEmpty()) {
            return null;
        }
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (Ball b : balls) {
            int reach = b.radius() + MARGIN;
            minX = Math.min(minX, b.x() - reach);
            minY = Math.min(minY, b.y() - reach);
            minZ = Math.min(minZ, b.z() - reach);
            maxX = Math.max(maxX, b.x() + reach);
            maxY = Math.max(maxY, b.y() + reach);
            maxZ = Math.max(maxZ, b.z() + reach);
        }

        int sizeX = maxX - minX + 1;
        int sizeY = maxY - minY + 1;
        int sizeZ = maxZ - minZ + 1;
        long volume = (long) sizeX * sizeY * sizeZ;
        if (volume <= 0 || volume > MAX_VOLUME) {
            return null;
        }

        boolean[] inside = new boolean[(int) volume];
        int minInsideY = Integer.MAX_VALUE;
        int maxInsideY = Integer.MIN_VALUE;
        for (int lx = 0; lx < sizeX; lx++) {
            int px = minX + lx;
            for (int lz = 0; lz < sizeZ; lz++) {
                int pz = minZ + lz;
                // Perturb the iso-level per column so the merged surface reads as rough terrain.
                double noise = NoiseUtil.fbm(px * noiseScale[0], pz * noiseScale[0], seed[0], 3);
                double localThreshold = threshold[0] + noise * roughness[0] * 0.6;
                for (int ly = 0; ly < sizeY; ly++) {
                    int py = minY + ly;
                    double field = 0.0;
                    for (Ball b : balls) {
                        double ddx = px - b.x();
                        double ddy = py - b.y();
                        double ddz = pz - b.z();
                        double d2 = ddx * ddx + ddy * ddy + ddz * ddz;
                        field += (double) b.radius() * b.radius() / (d2 + 1.0);
                    }
                    if (field >= localThreshold) {
                        inside[(lx * sizeY + ly) * sizeZ + lz] = true;
                        minInsideY = Math.min(minInsideY, py);
                        maxInsideY = Math.max(maxInsideY, py);
                    }
                }
            }
        }

        if (maxInsideY < minInsideY) {
            return null;
        }
        return new Volume(minX, minY, minZ, sizeX, sizeY, sizeZ, inside, minInsideY, maxInsideY);
    }

    /** A scanned metaball field: a solid/empty grid plus the bounds needed to place it in the world. */
    private static final class Volume {
        final int minX, minY, minZ, sizeX, sizeY, sizeZ, minInsideY, maxInsideY;
        final boolean[] inside;

        Volume(int minX, int minY, int minZ, int sizeX, int sizeY, int sizeZ,
               boolean[] inside, int minInsideY, int maxInsideY) {
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
            this.sizeX = sizeX;
            this.sizeY = sizeY;
            this.sizeZ = sizeZ;
            this.inside = inside;
            this.minInsideY = minInsideY;
            this.maxInsideY = maxInsideY;
        }

        /** Solid test in local grid coordinates; out-of-bounds counts as empty. */
        boolean inside(int lx, int ly, int lz) {
            if (lx < 0 || ly < 0 || lz < 0 || lx >= sizeX || ly >= sizeY || lz >= sizeZ) {
                return false;
            }
            return inside[(lx * sizeY + ly) * sizeZ + lz];
        }
    }
}