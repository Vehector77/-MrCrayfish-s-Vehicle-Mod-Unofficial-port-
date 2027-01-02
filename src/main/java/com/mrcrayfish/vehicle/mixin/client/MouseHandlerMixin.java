package com.mrcrayfish.vehicle.mixin.client;

import com.mrcrayfish.vehicle.client.EntityRayTracer;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Inject(method = "onButton(JLnet/minecraft/client/input/MouseButtonInfo;I)V", at = @At("HEAD"), cancellable = true)
    private void vehicleOnMouseButton(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
        if (EntityRayTracer.instance().onMouseButton(buttonInfo.button(), action)) {
            ci.cancel();
        }
    }
}
