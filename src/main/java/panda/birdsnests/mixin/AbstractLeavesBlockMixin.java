package panda.birdsnests.mixin;

import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import panda.birdsnests.LeafNestDrops;

/** Natural leaf decay funnels through this vanilla method after its decay checks. */
@Mixin(AbstractLeavesBlock.class)
public abstract class AbstractLeavesBlockMixin {
    @Inject(method = "breakLeaves(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V", at = @At("HEAD"))
    private void birdsnests$afterNaturalDecayCheck(World world, BlockPos pos, CallbackInfo ci) {
        if (!world.isClient) {
            LeafNestDrops.onNaturalDecay(world, pos);
        }
    }
}
