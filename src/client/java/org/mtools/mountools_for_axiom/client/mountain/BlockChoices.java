package org.mtools.mountools_for_axiom.client.mountain;

import imgui.moulberry92.ImGui;
import imgui.moulberry92.type.ImInt;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

import java.util.ArrayList;
import java.util.List;

/**
 * Curated, ordered palette of blocks the mountain tools can be built from, plus a small ImGui
 * combo helper for picking one. Every block a tool uses by default is present in this list so its
 * default {@link BlockSlot} always resolves to the right entry.
 */
public final class BlockChoices {

    private static final BlockState[] STATES;
    private static final String[] NAMES;

    static {
        List<BlockState> states = new ArrayList<>();
        List<String> names = new ArrayList<>();

        // Stone family
        add(states, names, "Stone", Blocks.STONE);
        add(states, names, "Cobblestone", Blocks.COBBLESTONE);
        add(states, names, "Mossy Cobblestone", Blocks.MOSSY_COBBLESTONE);
        add(states, names, "Stone Bricks", Blocks.STONE_BRICKS);
        add(states, names, "Deepslate", Blocks.DEEPSLATE);
        add(states, names, "Andesite", Blocks.ANDESITE);
        add(states, names, "Diorite", Blocks.DIORITE);
        add(states, names, "Granite", Blocks.GRANITE);
        add(states, names, "Tuff", Blocks.TUFF);
        add(states, names, "Calcite", Blocks.CALCITE);
        add(states, names, "Dripstone Block", Blocks.DRIPSTONE_BLOCK);
        add(states, names, "Basalt", Blocks.BASALT);
        add(states, names, "Blackstone", Blocks.BLACKSTONE);
        add(states, names, "Obsidian", Blocks.OBSIDIAN);
        add(states, names, "Gravel", Blocks.GRAVEL);

        // Dirt / surface
        add(states, names, "Grass Block", Blocks.GRASS_BLOCK);
        add(states, names, "Dirt", Blocks.DIRT);
        add(states, names, "Coarse Dirt", Blocks.COARSE_DIRT);
        add(states, names, "Podzol", Blocks.PODZOL);
        add(states, names, "Mycelium", Blocks.MYCELIUM);
        add(states, names, "Moss Block", Blocks.MOSS_BLOCK);
        add(states, names, "Mud", Blocks.MUD);
        add(states, names, "Clay", Blocks.CLAY);

        // Sand
        add(states, names, "Sand", Blocks.SAND);
        add(states, names, "Red Sand", Blocks.RED_SAND);
        add(states, names, "Sandstone", Blocks.SANDSTONE);
        add(states, names, "Red Sandstone", Blocks.RED_SANDSTONE);

        // Snow / ice
        add(states, names, "Snow Block", Blocks.SNOW_BLOCK);
        add(states, names, "Powder Snow", Blocks.POWDER_SNOW);
        add(states, names, "Ice", Blocks.ICE);
        add(states, names, "Packed Ice", Blocks.PACKED_ICE);
        add(states, names, "Blue Ice", Blocks.BLUE_ICE);

        // Terracotta
        add(states, names, "Terracotta", Blocks.TERRACOTTA);
        add(states, names, "White Terracotta", Blocks.WHITE_TERRACOTTA);
        add(states, names, "Orange Terracotta", Blocks.ORANGE_TERRACOTTA);
        add(states, names, "Yellow Terracotta", Blocks.YELLOW_TERRACOTTA);
        add(states, names, "Red Terracotta", Blocks.RED_TERRACOTTA);
        add(states, names, "Brown Terracotta", Blocks.BROWN_TERRACOTTA);

        // Hot / nether
        add(states, names, "Netherrack", Blocks.NETHERRACK);
        add(states, names, "Magma Block", Blocks.MAGMA_BLOCK);
        add(states, names, "Lava", Blocks.LAVA);

        STATES = states.toArray(new BlockState[0]);
        NAMES = names.toArray(new String[0]);
    }

    private BlockChoices() {
    }

    private static void add(List<BlockState> states, List<String> names, String name, net.minecraft.block.Block block) {
        states.add(block.getDefaultState());
        names.add(name);
    }

    /** Renders a block-picker combo bound to {@code index}; returns true if the selection changed. */
    public static boolean combo(String label, ImInt index) {
        return ImGui.combo(label, index, NAMES);
    }

    /** The block for the given palette index, clamped to a valid entry. */
    public static BlockState stateFor(int index) {
        if (index < 0 || index >= STATES.length) {
            return STATES[0];
        }
        return STATES[index];
    }

    /** Palette index of the given state, or 0 if it is not part of the curated list. */
    public static int indexOf(BlockState state) {
        for (int i = 0; i < STATES.length; i++) {
            if (STATES[i] == state || STATES[i].equals(state)) {
                return i;
            }
        }
        return 0;
    }
}