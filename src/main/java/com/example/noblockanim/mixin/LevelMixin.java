package com.example.noblockanim.mixin;

import com.example.noblockanim.NoBlockAnimMod;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class LevelMixin {

    @Inject(method = "getGameTime", at = @At("HEAD"), cancellable = true)
    private void freezeGameTime(CallbackInfoReturnable<Long> cir) {
        if (NoBlockAnimMod.IS_RENDERING_FROZEN) {
            cir.setReturnValue(0L);
        }
    }
}
