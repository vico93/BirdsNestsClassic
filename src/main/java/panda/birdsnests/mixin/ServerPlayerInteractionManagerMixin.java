package panda.birdsnests.mixin;

import net.minecraft.block.state.BlockState;
import net.minecraft.server.ServerPlayerInteractionManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import panda.birdsnests.LeafNestDrops;

/** Observe successful player breaks in both survival and creative modes. */
@Mixin(ServerPlayerInteractionManager.class)
public abstract class ServerPlayerInteractionManagerMixin {
    @Shadow
    public World world;

    @Unique
    private BlockState birdsnests$stateBeforePlayerBreak;

    @Inject(method = "tryMineBlock(Lnet/minecraft/util/math/BlockPos;)Z", at = @At("HEAD"))
    private void birdsnests$rememberBlockState(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        birdsnests$stateBeforePlayerBreak = world.getBlockState(pos);
    }

    @Inject(method = "tryMineBlock(Lnet/minecraft/util/math/BlockPos;)Z", at = @At("RETURN"))
    private void birdsnests$afterPlayerBreak(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState state = birdsnests$stateBeforePlayerBreak;
        birdsnests$stateBeforePlayerBreak = null;
        if (cir.getReturnValueZ() && state != null) {
            LeafNestDrops.onPlayerBreak(state.getBlock(), world, pos, state);
        }
    }
}
