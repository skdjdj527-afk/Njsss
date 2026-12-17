package net.umbra.fastmining;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Decides which hardness (if any) replaces the vanilla one.
 *
 * Rule: if the item in the main hand is the right tool for the block
 * (it speeds up breaking that block), the hardness becomes 0.4 (Netherrack).
 * Blocks already softer than 0.4 are left alone. Tough blocks use the values below.
 */
public final class MiningRules {
    /** Netherrack hardness. */
    public static final float DEFAULT_HARDNESS = 0.4F;

    private MiningRules() {}

    /** @return special hardness for tough blocks, or -1 if the block uses the default. */
    private static float specialHardness(BlockState state) {
        if (state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.CRYING_OBSIDIAN)
                || state.is(Blocks.ANCIENT_DEBRIS)
                || state.is(Blocks.NETHERITE_BLOCK)
                || state.is(Blocks.ENDER_CHEST)) {
            return 15.0F;
        }
        if (state.is(Blocks.RESPAWN_ANCHOR)
                || state.is(Blocks.VAULT)
                || state.is(Blocks.TRIAL_SPAWNER)) {
            return 25.0F;
        }
        if (state.is(Blocks.ANVIL)
                || state.is(Blocks.CHIPPED_ANVIL)
                || state.is(Blocks.DAMAGED_ANVIL)
                || state.is(Blocks.ENCHANTING_TABLE)) {
            return 5.0F;
        }
        return -1.0F;
    }

    private static boolean isExcluded(BlockState state) {
        return state.is(Blocks.BEDROCK)
                || state.is(Blocks.BARRIER)
                || state.is(Blocks.REINFORCED_DEEPSLATE);
    }

    /**
     * @return the hardness to use, or a negative value if vanilla should be left alone
     */
    public static float overrideHardness(BlockState state, float vanillaHardness, ItemStack tool) {
        // Unbreakable blocks (bedrock, barrier, command blocks, structure blocks, ...)
        if (vanillaHardness < 0.0F) return -1.0F;
        if (isExcluded(state)) return -1.0F;

        // Only with the right tool: the held item must speed up this block.
        if (tool.isEmpty() || tool.getDestroySpeed(state) <= 1.0F) return -1.0F;

        float special = specialHardness(state);
        float target = special >= 0.0F ? special : DEFAULT_HARDNESS;

        // Never make a block slower than vanilla.
        return Math.min(vanillaHardness, target);
    }
}
