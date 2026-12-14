package dev.pulsevisual.mixin;

import dev.oversight.visuals.utility.XrayController;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateXrayMixin {
    @Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
    private void oversight$hideUnlistedBlocks(CallbackInfoReturnable<RenderShape> cir) {
        if (XrayController.shouldHide((BlockState) (Object) this)) {
            cir.setReturnValue(RenderShape.INVISIBLE);
        }
    }

    @Inject(method = "isSolidRender", at = @At("HEAD"), cancellable = true)
    private void oversight$allowOreFaces(net.minecraft.world.level.BlockGetter level,
                                         net.minecraft.core.BlockPos pos,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (XrayController.shouldHide((BlockState) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
