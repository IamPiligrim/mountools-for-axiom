package org.mtools.mountools_for_axiom.client.mountain;

import imgui.moulberry92.ImGui;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.ThreadLocalRandom;

/** Settings shared by every mountain tool; each tool instance owns its own copy. */
public class MountainSettings {

    public final int[] radius = {24};
    public final int[] height = {32};
    public final float[] roughness = {0.35f};
    public final float[] noiseScale = {0.06f};
    public final int[] seed = {ThreadLocalRandom.current().nextInt(1_000_000)};
    public final boolean[] snowCap = {true};
    public final float[] snowFraction = {0.25f};
    public final BlockSlot snowBlock = new BlockSlot(Blocks.SNOW_BLOCK.defaultBlockState());

    /**
     * Renders the sliders shared by all mountain tools. Returns true if any value changed,
     * so the caller knows to invalidate its cached preview.
     */
    public boolean renderCommonOptions(boolean supportsSnowCap) {
        boolean changed = false;
        changed |= ImGui.sliderInt("Radius", radius, 4, 64);
        changed |= ImGui.sliderInt("Height", height, 4, 96);
        changed |= ImGui.sliderFloat("Roughness", roughness, 0.0f, 1.0f);
        changed |= ImGui.sliderFloat("Noise Scale", noiseScale, 0.01f, 0.3f);
        changed |= ImGui.sliderInt("Seed", seed, 0, 999_999);
        if (ImGui.button("Randomize Seed")) {
            seed[0] = ThreadLocalRandom.current().nextInt(1_000_000);
            changed = true;
        }
        if (supportsSnowCap) {
            // ImGui.checkbox returns whether it was clicked this frame (not the new value); the
            // boolean arg only sets the drawn state. So flip our own flag on a click.
            if (ImGui.checkbox("Snow Cap", snowCap[0])) {
                snowCap[0] = !snowCap[0];
                changed = true;
            }
            if (snowCap[0]) {
                changed |= ImGui.sliderFloat("Snow Fraction", snowFraction, 0.05f, 0.6f);
                changed |= snowBlock.render("Snow Block");
            }
        }
        return changed;
    }
}