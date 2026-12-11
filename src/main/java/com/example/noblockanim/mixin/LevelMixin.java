package com.example.noblockanim.mixin;

import com.example.noblockanim.NoBlockAnimMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.createmod.catnip.animation.AnimationTickHolder", remap = false)
public class LevelMixin {

    @Inject(method = "getRenderTime()F", at = @At("HEAD"), cancellable = true, require = 0)
    private static void freezeRenderTime(CallbackInfoReturnable<Float> cir) {
        if (NoBlockAnimMod.IS_RENDERING_FROZEN) {
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = "getRenderTime(Lnet/minecraft/world/level/LevelAccessor;)F", at = @At("HEAD"), cancellable = true, require = 0)
    private static void freezeRenderTimeLevel(CallbackInfoReturnable<Float> cir) {
        if (NoBlockAnimMod.IS_RENDERING_FROZEN) {
            cir.setReturnValue(0.0F);
        }
    }
}
