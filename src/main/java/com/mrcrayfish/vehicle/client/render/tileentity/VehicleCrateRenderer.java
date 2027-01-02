package com.mrcrayfish.vehicle.client.render.tileentity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.block.RotatedObjectBlock;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.client.model.SpecialModels;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.init.ModBlocks;
import com.mrcrayfish.vehicle.tileentity.VehicleCrateTileEntity;
import com.mrcrayfish.vehicle.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.lang3.tuple.Pair;

public class VehicleCrateRenderer
implements BlockEntityRenderer<VehicleCrateTileEntity, SimpleBlockEntityRenderState<VehicleCrateTileEntity>> {
    public VehicleCrateRenderer(BlockEntityRendererProvider.Context dispatcher) {
    }

    @Override
    public SimpleBlockEntityRenderState<VehicleCrateTileEntity> createRenderState() {
        return new SimpleBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(VehicleCrateTileEntity be, SimpleBlockEntityRenderState<VehicleCrateTileEntity> state, float partialTicks, net.minecraft.world.phys.Vec3 cameraPos, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumblingOverlay);
        state.blockEntity = be;
        state.partialTicks = partialTicks;
    }

    @Override
    public int getViewDistance() {
        return 65536;
    }

    @Override
    public void submit(SimpleBlockEntityRenderState<VehicleCrateTileEntity> renderState, PoseStack matrixStack, SubmitNodeCollector renderTypeBuffer, net.minecraft.client.renderer.state.level.CameraRenderState camera) {
        VehicleCrateTileEntity crate = renderState.blockEntity;
        if (crate == null || crate.getLevel() == null) return;
        float partialTicks = renderState.partialTicks;
        int light = renderState.lightCoords;
        BlockState state = crate.getLevel().getBlockState(crate.getBlockPos());
        if (state.getBlock() != ModBlocks.VEHICLE_CRATE.get()) {
            return;
        }
        matrixStack.pushPose();
        Direction facing = (Direction)state.getValue((Property)RotatedObjectBlock.DIRECTION);
        matrixStack.translate(0.5, 0.5, 0.5);
        matrixStack.mulPose(Axis.YP.rotationDegrees((float)facing.get2DDataValue() * -90.0f + 180.0f));
        matrixStack.translate(-0.5, -0.5, -0.5);
        matrixStack.pushPose();
        light = net.minecraft.util.LightCoordsUtil.getLightCoords(crate.getLevel(), crate.getBlockPos().above());
        if (crate.isOpened() && crate.getTimer() > 150) {
            double progress = Math.min(1.0, (double)Math.max(0.0f, (float)(crate.getTimer() - 150) + 5.0f * partialTicks) / 50.0);
            matrixStack.translate(0.0, -0.25 * progress, 0.0);
        }
        for (int i = 0; i < 4; ++i) {
            matrixStack.pushPose();
            matrixStack.translate(0.5, 0.0, 0.5);
            matrixStack.mulPose(Axis.YP.rotationDegrees(90.0f * (float)i));
            matrixStack.translate(0.0, 0.0, 0.5);
            if (crate.isOpened()) {
                double progress = Math.min(1.0, (double)Math.max(0.0f, (float)(crate.getTimer() - i * 20) + 5.0f * partialTicks) / 90.0);
                double angle = progress * progress * 90.0;
                double rotation = 1.0 - Math.cos(Math.toRadians(angle));
                matrixStack.mulPose(Axis.XP.rotationDegrees((float)rotation * 90.0f));
            }
            matrixStack.translate(0.0, 0.5, 0.0);
            matrixStack.translate(0.0, 0.0, -0.1249375);
            RenderUtil.renderColoredModel(SpecialModels.VEHICLE_CRATE_SIDE.getModel(), ItemDisplayContext.NONE, false, matrixStack, renderTypeBuffer, -1, light, OverlayTexture.NO_OVERLAY);
            matrixStack.popPose();
        }
        if (!crate.isOpened()) {
            matrixStack.pushPose();
            matrixStack.translate(0.5, 0.5, 0.5);
            matrixStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
            matrixStack.translate(0.0, 0.0, 0.3750625);
            RenderUtil.renderColoredModel(SpecialModels.VEHICLE_CRATE_TOP.getModel(), ItemDisplayContext.NONE, false, matrixStack, renderTypeBuffer, -1, light, OverlayTexture.NO_OVERLAY);
            matrixStack.popPose();
        }
        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.5, 0.5);
        matrixStack.mulPose(Axis.XP.rotationDegrees(90.0f));
        matrixStack.translate(0.0, 0.0, 0.37424999999999997);
        RenderUtil.renderColoredModel(SpecialModels.VEHICLE_CRATE_SIDE.getModel(), ItemDisplayContext.NONE, false, matrixStack, renderTypeBuffer, -1, light, OverlayTexture.NO_OVERLAY);
        matrixStack.popPose();
        matrixStack.popPose();
        if (crate.getEntity() != null && crate.isOpened()) {
            matrixStack.translate(0.5f, 0.0f, 0.5f);
            double progress = Math.min(1.0, (double)Math.max(0.0f, (float)(crate.getTimer() - 150) + 5.0f * partialTicks) / 100.0);
            Pair<Float, Float> scaleAndOffset = EntityRayTracer.instance().getCrateScaleAndOffset((EntityType<? extends VehicleEntity>)crate.getEntity().getType());
            float scaleStart = ((Float)scaleAndOffset.getLeft()).floatValue();
            float scale = scaleStart + (1.0f - scaleStart) * (float)progress;
            matrixStack.translate(0.0, 0.0, (double)((Float)scaleAndOffset.getRight()).floatValue() * (1.0 - progress) * (double)scale);
            if (crate.getTimer() >= 150) {
                matrixStack.translate(0.0, Math.sin(Math.PI * progress) * 5.0, 0.0);
                matrixStack.mulPose(Axis.YP.rotationDegrees((float)(720.0 * progress)));
            }
            matrixStack.translate(0.0, 0.125 * (1.0 - progress), 0.0);
            matrixStack.scale(scale, scale, scale);
            var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
            var entityState = dispatcher.extractEntity(crate.getEntity(), partialTicks);
            dispatcher.submit(entityState, new net.minecraft.client.renderer.state.level.CameraRenderState(), 0.0, 0.0, 0.0, matrixStack, renderTypeBuffer);
        }
        matrixStack.popPose();
    }
}

