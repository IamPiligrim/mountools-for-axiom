package org.mtools.mountools_for_axiom.client.mountain;

import imgui.moulberry92.type.ImInt;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One user-selectable block in a tool's palette: a labelled ImGui combo backed by an index into
 * {@link BlockChoices}. Constructed with a default block so tools keep their original look until
 * the user picks something else.
 */
public final class BlockSlot {

    private final ImInt index;

    public BlockSlot(BlockState defaultState) {
        this.index = new ImInt(BlockChoices.indexOf(defaultState));
    }

    /** Renders the picker; returns true if the selection changed this frame. */
    public boolean render(String label) {
        return BlockChoices.combo(label, index);
    }

    /** The currently selected block. */
    public BlockState state() {
        return BlockChoices.stateFor(index.get());
    }
}
