package com.crzv.client.mixin;

import com.crzv.client.module.ClearLiquids;
import com.crzv.client.module.Freelook;
import com.crzv.client.module.Modules;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "getSubmersionType", at = @At("RETURN"), cancellable = true)
    private void crzv$clearLiquids(CallbackInfoReturnable<CameraSubmersionType> cir) {
        CameraSubmersionType t = cir.getReturnValue();
        if ((t == CameraSubmersionType.WATER && ClearLiquids.water())
                || (t == CameraSubmersionType.LAVA && ClearLiquids.lava())) {
            cir.setReturnValue(CameraSubmersionType.NONE);
        }
    }

    @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
    private void crzv$freelook(Args args) {
        Freelook f = Modules.FREELOOK;
        if (f != null && f.active) {
            args.set(0, f.yaw);
            args.set(1, f.pitch);
        }
    }
}
