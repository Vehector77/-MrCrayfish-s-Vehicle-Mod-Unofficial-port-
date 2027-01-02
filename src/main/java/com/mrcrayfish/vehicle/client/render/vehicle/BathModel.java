package com.mrcrayfish.vehicle.client.render.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.client.model.SpecialModels;
import com.mrcrayfish.vehicle.client.render.AbstractPlaneRenderer;
import com.mrcrayfish.vehicle.common.Seat;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.entity.vehicle.BathEntity;
import com.mrcrayfish.vehicle.util.Vector3fAxis;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

public class BathModel
extends AbstractPlaneRenderer<BathEntity> {
    public BathModel(Supplier<VehicleProperties> defaultProperties) {
        super(defaultProperties);
    }

    @Override
    protected void render(@Nullable BathEntity vehicle, PoseStack matrixStack, SubmitNodeCollector renderTypeBuffer, float partialTicks, int light) {
        matrixStack.mulPose(Axis.YP.rotationDegrees(90.0f));
        net.minecraft.world.level.block.Block bathBlock = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse(net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("refurbished_furniture") ? "refurbished_furniture:white_bath" : "cfm:bath"));
        net.minecraft.world.level.block.state.BlockState baseState = bathBlock.defaultBlockState();
        net.minecraft.world.level.block.state.properties.Property<?> partProp = null;
        for (var prop : bathBlock.getStateDefinition().getProperties()) {
            if (prop.getPossibleValues().size() == 2 && !prop.getName().equals("waterlogged") && !prop.getName().equals("enabled") && !prop.getName().equals("powered")) {
                partProp = prop;
                break;
            }
        }
        var modelSet = net.minecraft.client.Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        if (partProp != null) {
            var values = new java.util.ArrayList<>(partProp.getPossibleValues());
            renderBathHalf(vehicle, setPropertyRaw(baseState, partProp, values.get(0)), -0.5, modelSet, matrixStack, renderTypeBuffer, light);
            renderBathHalf(vehicle, setPropertyRaw(baseState, partProp, values.get(1)), 0.5, modelSet, matrixStack, renderTypeBuffer, light);
        } else {
            this.renderDamagedPart(vehicle, modelSet.get(baseState), matrixStack, renderTypeBuffer, light);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> net.minecraft.world.level.block.state.BlockState setPropertyRaw(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.state.properties.Property<T> prop, Object value) {
        return state.setValue(prop, (T) value);
    }

    private void renderBathHalf(@Nullable BathEntity vehicle, net.minecraft.world.level.block.state.BlockState state, double zOffset, net.minecraft.client.renderer.block.BlockStateModelSet modelSet, PoseStack matrixStack, SubmitNodeCollector renderTypeBuffer, int light) {
        matrixStack.pushPose();
        matrixStack.translate(0.0, 0.0, zOffset);
        this.renderDamagedPart(vehicle, modelSet.get(state), matrixStack, renderTypeBuffer, light);
        matrixStack.popPose();
    }

    @Override
    public void applyPlayerRender(BathEntity entity, Player player, float partialTicks, PoseStack matrixStack) {
        int index = entity.getSeatTracker().getSeatIndex(player.getUUID());
        if (index != -1) {
            Vec3 pivot = com.mrcrayfish.vehicle.client.render.AbstractVehicleRenderer.getVehicleOriginFromPlayer(entity, player);
            float entityYaw = entity.yRotO + (entity.getYRot() - entity.yRotO) * partialTicks;
            float bodyPitch = entity.prevBodyRotationX + (entity.bodyRotationX - entity.prevBodyRotationX) * partialTicks;
            float bodyRoll = entity.prevBodyRotationZ + (entity.bodyRotationZ - entity.prevBodyRotationZ) * partialTicks;
            matrixStack.translate(pivot.x, pivot.y + 0.5, pivot.z);
            matrixStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
            matrixStack.mulPose(Axis.XP.rotationDegrees(-bodyPitch));
            matrixStack.mulPose(Axis.ZP.rotationDegrees(-bodyRoll));
            matrixStack.mulPose(Axis.YP.rotationDegrees(entityYaw));
            matrixStack.translate(-pivot.x, -(pivot.y + 0.5), -pivot.z);
        }
    }

    @Override
    public void applyPlayerModel(BathEntity entity, Player player, PlayerModel model, float partialTicks) {
        model.rightLeg.xRot = (float)Math.toRadians(-85.0);
        model.rightLeg.yRot = (float)Math.toRadians(10.0);
        model.leftLeg.xRot = (float)Math.toRadians(-85.0);
        model.leftLeg.yRot = (float)Math.toRadians(-10.0);
        model.rightArm.xRot = (float)Math.toRadians(-80.0);
        model.rightArm.yRot = (float)Math.toRadians(5.0);
        model.rightArm.zRot = (float)Math.toRadians(0.0);
        model.leftArm.xRot = (float)Math.toRadians(-80.0);
        model.leftArm.yRot = (float)Math.toRadians(-5.0);
        model.leftArm.zRot = (float)Math.toRadians(0.0);
    }

    @Override
    @Nullable
    public EntityRayTracer.IRayTraceTransforms getRayTraceTransforms() {
        return (tracer, transforms, parts) -> EntityRayTracer.createTransformListForPart((Item)BuiltInRegistries.ITEM.getValue(Identifier.parse(net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("refurbished_furniture") ? "refurbished_furniture:white_bath" : "cfm:bath")), (HashMap<EntityRayTracer.RayTracePart, List<EntityRayTracer.MatrixTransformation>>)parts, (List<EntityRayTracer.MatrixTransformation>)transforms, EntityRayTracer.MatrixTransformation.createRotation(Vector3fAxis.POSITIVE_Y, 90.0f));
    }
}


