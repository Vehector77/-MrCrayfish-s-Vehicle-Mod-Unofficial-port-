package com.mrcrayfish.vehicle.client.render.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.client.model.ISpecialModel;
import com.mrcrayfish.vehicle.client.model.SpecialModels;
import com.mrcrayfish.vehicle.client.render.AbstractLandVehicleRenderer;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.entity.vehicle.CouchEntity;
import com.mrcrayfish.vehicle.util.Vector3fAxis;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.player.Player;

public class SofaCarRenderer
extends AbstractLandVehicleRenderer<CouchEntity> {
    public SofaCarRenderer(Supplier<VehicleProperties> defaultProperties) {
        super(defaultProperties);
    }

    @Override
    protected void render(@Nullable CouchEntity vehicle, PoseStack matrixStack, SubmitNodeCollector renderTypeBuffer, float partialTicks, int light) {
        matrixStack.pushPose();
        matrixStack.translate(0.0, 0.0625, 0.0);
        this.renderDamagedPart(vehicle, SpecialModels.RED_SOFA_CLASSIC.getModel(), matrixStack, renderTypeBuffer, light);
        matrixStack.popPose();
    }

    @Override
    public void applyPlayerModel(CouchEntity entity, Player player, PlayerModel model, float partialTicks) {
        model.rightArm.xRot = (float)Math.toRadians(-55.0);
        model.rightArm.yRot = (float)Math.toRadians(25.0);
        model.leftArm.xRot = (float)Math.toRadians(-55.0);
        model.leftArm.yRot = (float)Math.toRadians(-25.0);
        model.rightLeg.xRot = (float)Math.toRadians(-90.0);
        model.rightLeg.yRot = (float)Math.toRadians(15.0);
        model.leftLeg.xRot = (float)Math.toRadians(-90.0);
        model.leftLeg.yRot = (float)Math.toRadians(-15.0);
    }

    @Override
    @Nullable
    public EntityRayTracer.IRayTraceTransforms getRayTraceTransforms() {
        return (tracer, transforms, parts) -> EntityRayTracer.createTransformListForPart(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("refurbished_furniture") ? "refurbished_furniture:red_sofa" : "cfm:rainbow_sofa")), (HashMap<EntityRayTracer.RayTracePart, List<EntityRayTracer.MatrixTransformation>>)parts, (List<EntityRayTracer.MatrixTransformation>)transforms, EntityRayTracer.MatrixTransformation.createRotation(Vector3fAxis.POSITIVE_Y, 90.0f), EntityRayTracer.MatrixTransformation.createTranslation(0.0f, 0.0625f, 0.0f));
    }
}

