package com.crzv.client.mixin;

import com.crzv.client.module.Freelook;
import com.crzv.client.module.Modules;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void crzv$freelook(double dx, double dy, CallbackInfo ci) {
        Freelook f = Modules.FREELOOK;
        if (f != null && f.active && (Object) this instanceof ClientPlayerEntity) {
            f.rotate(dx, dy);
            ci.cancel();
        }
    }
}
