package com.mrcrayfish.vehicle.client.handler;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public class CameraHandler {
    private static CameraType originalCameraType = null;
    private static boolean wasMounted = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            LocalPlayer player = mc.player;
            if (player == null) {
                wasMounted = false;
                originalCameraType = null;
                return;
            }
            Entity vehicle = player.getVehicle();
            boolean isMounted = vehicle instanceof VehicleEntity;
            if (Config.CLIENT.autoPerspective.get()) {
                if (isMounted && !wasMounted) {
                    originalCameraType = mc.options.getCameraType();
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                } else if (!isMounted && wasMounted && originalCameraType != null) {
                    mc.options.setCameraType(originalCameraType);
                    originalCameraType = null;
                } else if (isMounted && mc.options.keyTogglePerspective.isDown()) {
                    originalCameraType = null;
                }
            } else {
                originalCameraType = null;
            }
            wasMounted = isMounted;
        });
    }
}
