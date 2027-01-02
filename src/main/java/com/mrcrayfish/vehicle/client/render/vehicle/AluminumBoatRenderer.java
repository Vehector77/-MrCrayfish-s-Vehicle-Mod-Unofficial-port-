package com.mrcrayfish.vehicle.client.render.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.client.model.ISpecialModel;
import com.mrcrayfish.vehicle.client.model.SpecialModels;
import com.mrcrayfish.vehicle.client.render.AbstractBoatRenderer;
import com.mrcrayfish.vehicle.common.Seat;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.entity.vehicle.AluminumBoatEntity;
import com.mrcrayfish.vehicle.init.ModEntities;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class AluminumBoatRenderer
extends AbstractBoatRenderer<AluminumBoatEntity> {
    private final ModelPart noWater;

    public AluminumBoatRenderer(Supplier<VehicleProperties> properties) {
        super(properties);
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition rootPartDefinition = meshDefinition.getRoot();
        rootPartDefinition.addOrReplaceChild("no_water", CubeListBuilder.create().texOffs(0, 0).addBox(-15.0f, -6.0f, -21.0f, 30.0f, 8.0f, 35.0f), PartPose.ZERO);
        this.noWater = rootPartDefinition.bake(128, 64);
    }

    @Override
    protected void render(@Nullable AluminumBoatEntity vehicle, PoseStack matrixStack, SubmitNodeCollector renderTypeBuffer, float partialTicks, int light) {
        this.renderDamagedPart(vehicle, SpecialModels.ALUMINUM_BOAT_BODY.getModel(), matrixStack, renderTypeBuffer, light);
        renderTypeBuffer.submitCustomGeometry(matrixStack, net.minecraft.client.renderer.rendertype.RenderTypes.waterMask(), (pose, buffer) -> {
            PoseStack ps = new PoseStack();
            ps.last().set(pose);
            this.noWater.render(ps, buffer, light, OverlayTexture.NO_OVERLAY);
        });
    }

    @Override
    public void applyPlayerModel(AluminumBoatEntity entity, Player player, PlayerModel model, float partialTicks) {
        model.rightLeg.xRot = (float)Math.toRadians(-85.0);
        model.rightLeg.yRot = (float)Math.toRadians(20.0);
        model.leftLeg.xRot = (float)Math.toRadians(-85.0);
        model.leftLeg.yRot = (float)Math.toRadians(-20.0);
    }

    @Override
    public void applyPlayerRender(AluminumBoatEntity entity, Player player, float partialTicks, PoseStack matrixStack) {
        int index = entity.getSeatTracker().getSeatIndex(player.getUUID());
        if (index != -1) {
            Vec3 pivot = com.mrcrayfish.vehicle.client.render.AbstractVehicleRenderer.getVehicleOriginFromPlayer(entity, player);
            float entityYaw = entity.yRotO + (entity.getYRot() - entity.yRotO) * partialTicks;
            matrixStack.translate(pivot.x, pivot.y, pivot.z);
            matrixStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
            float currentSpeedNormal = (entity.prevCurrentSpeed + (entity.currentSpeed - entity.prevCurrentSpeed) * partialTicks) / entity.getMaxSpeed();
            float turnAngleNormal = (entity.prevTurnAngle + (entity.turnAngle - entity.prevTurnAngle) * partialTicks) / (float)entity.getMaxTurnAngle();
            matrixStack.mulPose(Axis.XP.rotationDegrees(-8.0f * Math.min(1.0f, currentSpeedNormal)));
            matrixStack.mulPose(Axis.ZP.rotationDegrees(turnAngleNormal * currentSpeedNormal * -15.0f));
            matrixStack.mulPose(Axis.YP.rotationDegrees(entityYaw));
            matrixStack.translate(-pivot.x, -pivot.y, -pivot.z);
            matrixStack.translate(0.0, 0.1, 0.0);
        }
    }

    @Override
    @Nullable
    public EntityRayTracer.IRayTraceTransforms getRayTraceTransforms() {
        return (entityRayTracer, transforms, parts) -> {
            EntityRayTracer.createTransformListForPart((ISpecialModel)SpecialModels.ALUMINUM_BOAT_BODY, (HashMap<EntityRayTracer.RayTracePart, List<EntityRayTracer.MatrixTransformation>>)parts, (List<EntityRayTracer.MatrixTransformation>)transforms, new EntityRayTracer.MatrixTransformation[0]);
            EntityRayTracer.createFuelPartTransforms((EntityType<? extends VehicleEntity>)((EntityType)ModEntities.ALUMINUM_BOAT.get()), SpecialModels.FUEL_DOOR_CLOSED, parts, transforms);
        };
    }
}


