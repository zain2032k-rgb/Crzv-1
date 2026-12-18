package com.crzv.client.mixin;

import com.crzv.client.module.ClearWeather;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {
    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void crzv$rain(float delta, CallbackInfoReturnable<Float> cir) {
        if (ClearWeather.active() && (Object) this instanceof ClientWorld) cir.setReturnValue(0f);
    }

    @Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true)
    private void crzv$thunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (ClearWeather.active() && (Object) this instanceof ClientWorld) cir.setReturnValue(0f);
    }
}
