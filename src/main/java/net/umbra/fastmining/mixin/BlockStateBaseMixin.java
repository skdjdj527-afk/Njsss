package net.umbra.fastmining.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.umbra.fastmining.MiningRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {

    @Inject(method = "getDestroyProgress", at = @At("HEAD"), cancellable = true)
    private void umbra$fastMining(Player player, BlockGetter level, BlockPos pos,
                                  CallbackInfoReturnable<Float> cir) {
        BlockState state = (BlockState) (Object) this;
        float vanilla = state.getDestroySpeed(level, pos);
        ItemStack tool = player.getMainHandItem();
        float hardness = MiningRules.overrideHardness(state, vanilla, tool);
        if (hardness < 0.0F) return;

        // Same formula as vanilla, with our hardness.
        int divisor = player.hasCorrectToolForDrops(state) ? 30 : 100;
        cir.setReturnValue(player.getDestroySpeed(state) / hardness / (float) divisor);
    }
}
