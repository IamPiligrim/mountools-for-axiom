package org.mtools.mountools_for_axiom.client.mountain;

import imgui.moulberry92.ImGui;
import imgui.moulberry92.type.ImInt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Curated, ordered palette of blocks the mountain tools can be built from, plus a small ImGui
 * combo helper for picking one. Every block a tool uses by default is present in this list so its
 * default {@link BlockSlot} always resolves to the right entry.
 */
public final class BlockChoices {

    private static final Logger LOGGER = LoggerFactory.getLogger("mountools_for_axiom");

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
        add(states, names, "White Terracotta", byId("white_terracotta"));
        add(states, names, "Orange Terracotta", byId("orange_terracotta"));
        add(states, names, "Yellow Terracotta", byId("yellow_terracotta"));
        add(states, names, "Red Terracotta", byId("red_terracotta"));
        add(states, names, "Brown Terracotta", byId("brown_terracotta"));

        // Hot / nether
        add(states, names, "Netherrack", Blocks.NETHERRACK);
        add(states, names, "Magma Block", Blocks.MAGMA_BLOCK);
        add(states, names, "Lava", Blocks.LAVA);

        STATES = states.toArray(new BlockState[0]);
        NAMES = names.toArray(new String[0]);
    }

    private BlockChoices() {
    }

    private static void add(List<BlockState> states, List<String> names, String name, Block block) {
        states.add(block.defaultBlockState());
        names.add(name);
    }

    /**
     * The vanilla block with the given registry path (e.g. {@code "red_terracotta"}), looked up by id
     * instead of through a {@link Blocks} constant.
     *
     * <p>Use this for any block whose constant is not present in every supported Minecraft version.
     * The five dyed terracotta constants ({@code Blocks.RED_TERRACOTTA}, ...) exist in 26.1 but were
     * folded into {@code Blocks.DYED_TERRACOTTA} in 26.2, so a direct reference compiled against one
     * of them throws {@link NoSuchFieldError} on the other. Registry ids stay the same, which is
     * what lets a single jar run on 26.1, 26.2 and 26.3.
     *
     * <p>Falls back to plain terracotta (with a warning) if the id is unknown, rather than
     * silently placing air.
     */
    public static Block byId(String path) {
        return BuiltInRegistries.BLOCK.getOptional(Identifier.withDefaultNamespace(path)).orElseGet(() -> {
            LOGGER.warn("Unknown block 'minecraft:{}', using terracotta instead.", path);
            return Blocks.TERRACOTTA;
        });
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