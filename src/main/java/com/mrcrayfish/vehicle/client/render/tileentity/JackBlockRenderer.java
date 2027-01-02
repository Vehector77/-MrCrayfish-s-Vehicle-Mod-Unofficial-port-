package com.mrcrayfish.vehicle.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.client.render.AbstractVehicleRenderer;
import com.mrcrayfish.vehicle.client.render.VehicleRenderRegistry;
import com.mrcrayfish.vehicle.entity.EntityJack;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.init.ModBlocks;
import com.mrcrayfish.vehicle.tileentity.JackTileEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class JackBlockRenderer
implements BlockEntityRenderer<JackTileEntity, SimpleBlockEntityRenderState<JackTileEntity>> {
    public JackBlockRenderer(BlockEntityRendererProvider.Context dispatcher) {
    }

    @Override
    public SimpleBlockEntityRenderState<JackTileEntity> createRenderState() {
        return new SimpleBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(JackTileEntity be, SimpleBlockEntityRenderState<JackTileEntity> state, float partialTicks, Vec3 cameraPos, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumblingOverlay);
        state.blockEntity = be;
        state.partialTicks = partialTicks;
    }

    @Override
    public int getViewDistance() {
        return 65536;
    }

    @Override
    public void submit(SimpleBlockEntityRenderState<JackTileEntity> renderState, PoseStack matrixStack, SubmitNodeCollector renderTypeBuffer, net.minecraft.client.renderer.state.level.CameraRenderState camera) {
        JackTileEntity jack = renderState.blockEntity;
        if (jack == null || !jack.hasLevel()) {
            return;
        }
        float partialTicks = renderState.partialTicks;
        int light = renderState.lightCoords;
        Entity passenger;
        matrixStack.pushPose();
        BlockPos pos = jack.getBlockPos();
        BlockState state = jack.getLevel().getBlockState(pos);
        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.0, 0.5);
        matrixStack.mulPose(Axis.YP.rotationDegrees(180.0f));
        matrixStack.translate(-0.5, 0.0, -0.5);
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.5, 0.5);
        com.mrcrayfish.vehicle.util.RenderUtil.renderColoredModel(model, ItemDisplayContext.NONE, false, matrixStack, renderTypeBuffer, -1, light, OverlayTexture.NO_OVERLAY);
        matrixStack.popPose();
        matrixStack.popPose();
        matrixStack.pushPose();
        float progress = ((float)jack.prevLiftProgress + (float)(jack.liftProgress - jack.prevLiftProgress) * partialTicks) / 20.0f;
        matrixStack.translate(0.0, 0.5 * (double)progress, 0.0);
        BlockState defaultState = ((Block)ModBlocks.JACK_HEAD.get()).defaultBlockState();
        BlockStateModel model2 = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(defaultState);
        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.5, 0.5);
        com.mrcrayfish.vehicle.util.RenderUtil.renderColoredModel(model2, ItemDisplayContext.NONE, false, matrixStack, renderTypeBuffer, -1, light, OverlayTexture.NO_OVERLAY);
        matrixStack.popPose();
        matrixStack.popPose();
        matrixStack.pushPose();
        EntityJack jackEntity = jack.getJack();
        if (jackEntity != null && jackEntity.getPassengers().size() > 0 && (passenger = (Entity)jackEntity.getPassengers().get(0)) instanceof VehicleEntity && passenger.isAlive()) {
            matrixStack.translate(0.0, 0.0625, 0.0);
            matrixStack.translate(0.5, 0.5, 0.5);
            float progress2 = ((float)jack.prevLiftProgress + (float)(jack.liftProgress - jack.prevLiftProgress) * partialTicks) / 20.0f;
            matrixStack.translate(0.0, 0.5 * (double)progress2, 0.0);
            VehicleEntity vehicle = (VehicleEntity)passenger;
            Vec3 heldOffset = vehicle.getProperties().getHeldOffset().yRot(passenger.getYRot() * ((float)Math.PI / 180));
            matrixStack.translate(-heldOffset.z * 0.0625, -heldOffset.y * 0.0625, -heldOffset.x * 0.0625);
            matrixStack.mulPose(Axis.YP.rotationDegrees(-passenger.getYRot()));
            AbstractVehicleRenderer wrapper = VehicleRenderRegistry.getRenderer(vehicle.getType());
            if (wrapper != null) {
                wrapper.setupTransformsAndRender(vehicle, matrixStack, renderTypeBuffer, partialTicks, light);
            }
        }
        matrixStack.popPose();
        matrixStack.popPose();
    }
}

