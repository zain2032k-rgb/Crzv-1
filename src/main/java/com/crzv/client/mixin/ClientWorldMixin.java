package com.crzv.client.mixin;

import com.crzv.client.module.CustomSky;
import com.crzv.client.module.Modules;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    /** Makes distance fog blend into the custom sky's horizon colour. */
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void crzv$skyColor(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        if (!CustomSky.shouldRender()) return;
        CustomSky s = Modules.CUSTOM_SKY;
        float[] c = CustomSky.bottom(s.type(), s.time());
        float br = Math.min(1f, s.bright());
        cir.setReturnValue(new Vec3d(Math.min(1f, c[0] * br), Math.min(1f, c[1] * br), Math.min(1f, c[2] * br)));
    }
}
