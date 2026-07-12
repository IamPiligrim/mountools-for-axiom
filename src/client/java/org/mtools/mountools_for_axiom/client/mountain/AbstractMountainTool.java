package org.mtools.mountools_for_axiom.client.mountain;

import com.moulberry.axiomclientapi.CustomTool;
import com.moulberry.axiomclientapi.Effects;
import imgui.moulberry92.ImGui;
import com.moulberry.axiomclientapi.regions.BlockRegion;
import com.moulberry.axiomclientapi.regions.BooleanRegion;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.mtools.mountools_for_axiom.client.AxiomIntegration;

/**
 * Shared placement/preview/build flow for every mountain tool: aim and press use to anchor a
 * preview, confirm to carve it into the world, delete/re-select to cancel.
 *
 * Subclasses only need to describe one mountain's shape (columnHeight) and materials
 * (blockForLayer); everything else (raycasting, previewing, pushing the change) lives here.
 */
public abstract class AbstractMountainTool implements CustomTool {

    protected final MountainSettings settings = new MountainSettings();

    private BlockPos anchor;
    private BooleanRegion previewRegion;
    private boolean previewDirty = true;

    @Override
    public void reset() {
        anchor = null;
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
        BlockPos hitPos = hit.getBlockPos();
        this.anchor = hit.getSide() == Direction.UP ? hitPos.up() : hitPos;
        this.previewDirty = true;
        return true;
    }

    @Override
    public boolean callConfirm() {
        if (anchor == null) {
            return false;
        }

        BlockRegion region = AxiomIntegration.regionProvider().createBlock();
        int r = settings.radius[0];
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double dist = Math.sqrt((double) dx * dx + (double) dz * dz);
                if (dist > r) {
                    continue;
                }
                int columnHeight = columnHeight(dx, dz, dist);
                for (int dy = 0; dy < columnHeight; dy++) {
                    BlockState state = blockForLayer(dx, dz, dy, columnHeight);
                    if (state != null) {
                        region.addBlock(anchor.getX() + dx, anchor.getY() + dy, anchor.getZ() + dz, state);
                    }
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
        if (anchor == null) {
            return false;
        }
        reset();
        return true;
    }

    @Override
    public void render(Camera camera, float partialTick, long nanos, MatrixStack matrices, Matrix4f projectionMatrix) {
        if (anchor == null) {
            return;
        }
        if (previewDirty || previewRegion == null) {
            rebuildPreview();
        }
        if (previewRegion != null) {
            // The region stores absolute world coordinates, so no extra offset is applied here:
            // Axiom already subtracts the camera position internally. Passing the camera position
            // (as looked correct at a glance) cancels that out and pushes the preview off-screen.
            previewRegion.render(camera, Vec3d.ZERO, matrices, projectionMatrix, nanos, Effects.OUTLINE);
        }
    }

    @Override
    public void displayImguiOptions() {
        if (anchor == null) {
            ImGui.textWrapped("Right-click the ground to place the mountain preview.");
        } else {
            ImGui.textWrapped("Preview placed. Press Enter to build, Delete to cancel, or right-click to move it.");
        }
        ImGui.separator();

        boolean changed = settings.renderCommonOptions(supportsSnowCap());
        changed |= renderExtraOptions();
        if (changed) {
            previewDirty = true;
        }
    }

    private void rebuildPreview() {
        if (previewRegion != null) {
            previewRegion.close();
        }
        previewRegion = AxiomIntegration.regionProvider().createBoolean();
        int r = settings.radius[0];
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double dist = Math.sqrt((double) dx * dx + (double) dz * dz);
                if (dist > r) {
                    continue;
                }
                int h = columnHeight(dx, dz, dist);
                if (h <= 0) {
                    continue;
                }
                previewRegion.add(anchor.getX() + dx, anchor.getY() + h - 1, anchor.getZ() + dz);
            }
        }
        previewDirty = false;
    }

    /** Whether the generic snow-cap controls/behaviour apply to this mountain type. */
    protected boolean supportsSnowCap() {
        return true;
    }

    /** Hook for subclass-specific ImGui controls. Return true if a value changed. */
    protected boolean renderExtraOptions() {
        return false;
    }

    /** Height (in blocks, exclusive) of the solid column at offset (dx, dz) from the anchor. */
    protected abstract int columnHeight(int dx, int dz, double dist);

    /** Block to place at local layer dy (0 = ground) of a column of the given total height. */
    protected abstract BlockState blockForLayer(int dx, int dz, int dy, int columnHeight);
}