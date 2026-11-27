package panda.birdsnests;

import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Shared, server-authoritative nest chance checks for player breaks and decay. */
public final class LeafNestDrops {
    private LeafNestDrops() {
    }

    public static void onPlayerBreak(Block block, World world, BlockPos pos, BlockState state) {
        if (block instanceof AbstractLeavesBlock && isDecayable(state)
                && BirdsNests.config.nestRarity > 0
                && world.random.nextInt(BirdsNests.config.nestRarity) == 0) {
            dropNest(world, pos);
        }
    }

    public static void onNaturalDecay(World world, BlockPos pos) {
        if (!BirdsNests.config.allowDecayDrops || !isDecayable(world.getBlockState(pos))) {
            return;
        }

        int rarity = BirdsNests.config.decayRarity();
        if (rarity > 0 && world.random.nextInt(rarity) == 0) {
            dropNest(world, pos);
        }
    }

    private static boolean isDecayable(BlockState state) {
        return state.values().containsKey(AbstractLeavesBlock.DECAYABLE)
                && state.get(AbstractLeavesBlock.DECAYABLE);
    }

    private static void dropNest(World world, BlockPos pos) {
        ItemStack stack = new ItemStack(BirdsNests.nest, 1, BirdsNests.config.use32 ? 1 : 0);
        double x = pos.getX() + world.random.nextFloat() * 0.5D + 0.25D;
        double y = pos.getY() + world.random.nextFloat() * 0.5D + 0.25D;
        double z = pos.getZ() + world.random.nextFloat() * 0.5D + 0.25D;
        world.addEntity(new ItemEntity(world, x, y, z, stack));
    }
}
