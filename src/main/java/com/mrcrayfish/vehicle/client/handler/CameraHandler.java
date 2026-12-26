package com.mrcrayfish.vehicle.client.handler;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.entity.HelicopterEntity;
import com.mrcrayfish.vehicle.entity.PlaneEntity;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

public class CameraHandler {
    private CameraType originalCameraType = null;

    @SubscribeEvent
    public void onEntityMount(EntityMountEvent event) {
        if (!((Boolean)Config.CLIENT.autoPerspective.get()).booleanValue()) {
            return;
        }
        if (!event.getLevel().isClientSide()) {
            return;
        }
        if (!event.getEntityMounting().equals((Object)Minecraft.getInstance().player)) {
            return;
        }
        if (event.isMounting()) {
            Entity entity = event.getEntityBeingMounted();
            if (!(entity instanceof VehicleEntity)) {
                return;
            }
            this.originalCameraType = Minecraft.getInstance().options.getCameraType();
            Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (this.originalCameraType != null) {
            Minecraft.getInstance().options.setCameraType(this.originalCameraType);
            this.originalCameraType = null;
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.Key event) {
        if (!((Boolean)Config.CLIENT.autoPerspective.get()).booleanValue()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Entity entity = player.getVehicle();
        if (!(entity instanceof VehicleEntity)) {
            return;
        }
        if (!Minecraft.getInstance().options.keyTogglePerspective.isDown()) {
            return;
        }
        this.originalCameraType = null;
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (player.getVehicle() != null) {
            return;
        }
        this.originalCameraType = null;
    }

    @SubscribeEvent
    public void onFovUpdate(ComputeFovModifierEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Entity ridingEntity = player.getVehicle();
        if (ridingEntity instanceof VehicleEntity) {
            event.setNewFovModifier(1.0f);
        }
    }

    @SubscribeEvent
    public void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON) {
            return;
        }
        Entity entity = event.getCamera().entity();
        if (entity == null || !(entity.getVehicle() instanceof VehicleEntity vehicle)) {
            return;
        }
        float partialTicks = (float) event.getPartialTick();
        if (vehicle instanceof PlaneEntity plane) {
            float bodyPitch = Mth.lerp(partialTicks, plane.prevBodyRotationX, plane.bodyRotationX);
            float bodyRoll = Mth.lerp(partialTicks, plane.prevBodyRotationZ, plane.bodyRotationZ);
            event.setPitch(Mth.clamp(event.getPitch() - bodyPitch, -89.9f, 89.9f));
            event.setRoll(event.getRoll() - bodyRoll * 0.65f);
        } else if (vehicle instanceof HelicopterEntity heli) {
            float bodyRotX = Mth.lerp(partialTicks, heli.prevBodyRotationX, heli.bodyRotationX);
            event.setRoll(event.getRoll() + bodyRotX * 0.5f);
        }
    }
}

