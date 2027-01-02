package com.mrcrayfish.vehicle.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.client.handler.FuelingHandler;
import com.mrcrayfish.vehicle.client.handler.SprayCanHandler;
import com.mrcrayfish.vehicle.client.render.AbstractVehicleRenderer;
import com.mrcrayfish.vehicle.client.render.VehicleRenderRegistry;
import com.mrcrayfish.vehicle.common.Seat;
import com.mrcrayfish.vehicle.entity.LandVehicleEntity;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.init.ModDataKeys;
import java.util.Optional;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class PlayerModelHandler {
    public static <T extends Entity> void onPreRender(Player player, PoseStack matrixStack, float partialTicks) {
        Entity ridingEntity = player.getVehicle();
        if (ridingEntity instanceof VehicleEntity) {
            VehicleEntity vehicle = (VehicleEntity)ridingEntity;
            PlayerModelHandler.applyPassengerTransformations(vehicle, player, matrixStack, partialTicks);
            PlayerModelHandler.applyWheelieTransformations(vehicle, player, matrixStack, partialTicks);
        }
    }

    public static void applyPassengerTransformations(VehicleEntity vehicle, Player player, PoseStack matrixStack, float partialTicks) {
        AbstractVehicleRenderer render = VehicleRenderRegistry.getRenderer(vehicle.getType());
        if (render != null) {
            render.applyPlayerRender(vehicle, player, partialTicks, matrixStack);
        }
    }

    public static void applyWheelieTransformations(VehicleEntity vehicle, Player player, PoseStack matrixStack, float partialTicks) {
        if (!(vehicle instanceof LandVehicleEntity)) {
            return;
        }
        LandVehicleEntity landVehicle = (LandVehicleEntity)vehicle;
        if (!landVehicle.canWheelie()) {
            return;
        }
        int seatIndex = vehicle.getSeatTracker().getSeatIndex(player.getUUID());
        if (seatIndex == -1) {
            return;
        }
        VehicleProperties properties = landVehicle.getProperties();
        if (properties.getRearAxelVec() == null) {
            return;
        }
        Vec3 pivot = AbstractVehicleRenderer.getVehicleOriginFromPlayer(vehicle, player);
        float entityYaw = (vehicle.yRotO + (vehicle.getYRot() - vehicle.yRotO) * partialTicks) - (landVehicle.prevAdditionalYaw + (landVehicle.additionalYaw - landVehicle.prevAdditionalYaw) * partialTicks);
        double rearZ = properties.getRearAxelVec().z * 0.0625 * properties.getBodyPosition().getScale();
        matrixStack.translate(pivot.x, pivot.y, pivot.z);
        matrixStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
        matrixStack.translate(0.0, 0.0, rearZ);
        float wheelieProgress = Mth.lerp((float)partialTicks, (float)landVehicle.prevWheelieCount, (float)landVehicle.wheelieCount) / 4.0f;
        wheelieProgress = (float)(1.0 - Math.pow(1.0 - (double)wheelieProgress, 2.0));
        matrixStack.mulPose(Axis.XP.rotationDegrees(-30.0f * wheelieProgress));
        matrixStack.translate(0.0, 0.0, -rearZ);
        matrixStack.mulPose(Axis.YP.rotationDegrees(entityYaw));
        matrixStack.translate(-pivot.x, -pivot.y, -pivot.z);
    }

    public static void onSetupAngles(Player player, PlayerModel model, float partialTick) {
        if (player.equals((Object)Minecraft.getInstance().player) && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON) {
            return;
        }
        if (((Optional<?>)ModDataKeys.GAS_PUMP.getValue(player)).isPresent()) {
            FuelingHandler.applyFuelingPose(player, model);
            return;
        }
        SprayCanHandler.applySprayCanPose(player, model);
        PlayerModelHandler.applyPassengerPose(player, model, partialTick);
    }

    private static void applyPassengerPose(Player player, PlayerModel model, float partialTicks) {
        Entity ridingEntity = player.getVehicle();
        if (!(ridingEntity instanceof VehicleEntity)) {
            return;
        }
        VehicleEntity vehicle = (VehicleEntity)ridingEntity;
        AbstractVehicleRenderer render = VehicleRenderRegistry.getRenderer(vehicle.getType());
        if (render != null) {
            render.applyPlayerModel(vehicle, player, (PlayerModel)model, partialTicks);
        }
    }
}

