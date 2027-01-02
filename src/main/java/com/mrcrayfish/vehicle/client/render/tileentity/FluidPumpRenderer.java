package com.mrcrayfish.vehicle.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.vehicle.block.FluidPumpBlock;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.init.ModItems;
import com.mrcrayfish.vehicle.tileentity.PumpTileEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FluidPumpRenderer
implements BlockEntityRenderer<PumpTileEntity, SimpleBlockEntityRenderState<PumpTileEntity>> {
    public FluidPumpRenderer(BlockEntityRendererProvider.Context dispatcher) {
    }

    @Override
    public SimpleBlockEntityRenderState<PumpTileEntity> createRenderState() {
        return new SimpleBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(PumpTileEntity be, SimpleBlockEntityRenderState<PumpTileEntity> state, float partialTicks, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumblingOverlay);
        state.blockEntity = be;
        state.partialTicks = partialTicks;
    }

    @Override
    public void submit(SimpleBlockEntityRenderState<PumpTileEntity> renderState, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        PumpTileEntity tileEntity = renderState.blockEntity;
        Player player = Minecraft.getInstance().player;
        if (tileEntity == null || player == null || player.getMainHandItem().getItem() != ModItems.WRENCH.get()) {
            return;
        }
        this.renderInteractableBox(tileEntity, matrixStack, collector);
        HitResult hit = Minecraft.getInstance().hitResult;
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockHitResult result = (BlockHitResult)hit;
        if (!result.getBlockPos().equals(tileEntity.getBlockPos())) {
            return;
        }
        BlockPos pos = tileEntity.getBlockPos();
        BlockState state = tileEntity.getBlockState();
        FluidPumpBlock fluidPumpBlock = (FluidPumpBlock)state.getBlock();
        if (!fluidPumpBlock.isLookingAtHousing(state, hit.getLocation().add(-pos.getX(), -pos.getY(), -pos.getZ()))) {
            return;
        }
        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.5, 0.5);
        Direction direction = (Direction)state.getValue((Property)FluidPumpBlock.DIRECTION);
        matrixStack.translate((double)(-direction.getStepX()) * 0.35, (double)(-direction.getStepY()) * 0.35, (double)(-direction.getStepZ()) * 0.35);
        matrixStack.mulPose(camera.orientation);
        matrixStack.scale(-0.015f, -0.015f, 0.015f);
        Font fontRenderer = Minecraft.getInstance().font;
        MutableComponent text = Component.translatable(tileEntity.getPowerMode().getKey());
        float x = (float)(-fontRenderer.width(text)) / 2.0f;
        collector.submitText(matrixStack, x, 0.0f, text.getVisualOrderText(), false, Font.DisplayMode.SEE_THROUGH, 0xF000F0, -1, 0, 0);
        matrixStack.popPose();
    }

    private void renderInteractableBox(PumpTileEntity tileEntity, PoseStack matrixStack, SubmitNodeCollector collector) {
        HitResult hit = Minecraft.getInstance().hitResult;
        if (hit != null && hit.getType() == HitResult.Type.BLOCK && ((BlockHitResult)hit).getBlockPos().equals(tileEntity.getBlockPos())) {
            BlockPos pos = tileEntity.getBlockPos();
            BlockState state = tileEntity.getBlockState();
            FluidPumpBlock fluidPumpBlock = (FluidPumpBlock)state.getBlock();
            if (fluidPumpBlock.isLookingAtHousing(state, hit.getLocation().add(-pos.getX(), -pos.getY(), -pos.getZ()))) {
                return;
            }
        }
        BlockState state = tileEntity.getBlockState();
        VoxelShape shape = FluidPumpBlock.PUMP_BOX[((Direction)state.getValue((Property)FluidPumpBlock.DIRECTION)).getOpposite().get3DDataValue()];
        collector.submitCustomGeometry(matrixStack, RenderTypes.lines(), (pose, builder) -> {
            PoseStack tmp = new PoseStack();
            tmp.last().pose().set(pose.pose());
            tmp.last().normal().set(pose.normal());
            EntityRayTracer.renderShape(tmp, builder, shape, 1.0f, 0.77f, 0.29f, 1.0f);
        });
    }
}
