package com.mrcrayfish.vehicle.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.vehicle.tileentity.FuelDrumTileEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.joml.Matrix4f;

public class FuelDrumRenderer
implements BlockEntityRenderer<FuelDrumTileEntity, SimpleBlockEntityRenderState<FuelDrumTileEntity>> {
    private final Font font;

    public FuelDrumRenderer(BlockEntityRendererProvider.Context dispatcher) {
        this.font = dispatcher.font();
    }

    @Override
    public SimpleBlockEntityRenderState<FuelDrumTileEntity> createRenderState() {
        return new SimpleBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(FuelDrumTileEntity be, SimpleBlockEntityRenderState<FuelDrumTileEntity> state, float partialTicks, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumblingOverlay);
        state.blockEntity = be;
        state.partialTicks = partialTicks;
    }

    @Override
    public void submit(SimpleBlockEntityRenderState<FuelDrumTileEntity> renderState, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        FuelDrumTileEntity fuelDrumTileEntity = renderState.blockEntity;
        if (fuelDrumTileEntity == null || Minecraft.getInstance().player == null) return;
        HitResult hit = Minecraft.getInstance().hitResult;
        if (Minecraft.getInstance().player.isCrouching() && fuelDrumTileEntity.hasFluid() && hit != null && hit.getType() == HitResult.Type.BLOCK && ((BlockHitResult)hit).getBlockPos().equals(fuelDrumTileEntity.getBlockPos())) {
            this.drawFluidLabel(this.font, fuelDrumTileEntity, fuelDrumTileEntity.getFluidTank(), matrixStack, collector, camera);
        }
    }

    private void drawFluidLabel(Font fontRendererIn, FuelDrumTileEntity fuelDrumTileEntity, FluidTank tank, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (tank.getFluid().isEmpty() || fuelDrumTileEntity.getLevel() == null) {
            return;
        }
        FluidStack stack = tank.getFluid();
        FluidModel fm = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(stack.getFluid().defaultFluidState());
        TextureAtlasSprite sprite = fm.stillMaterial().sprite();
        if (sprite == null) {
            return;
        }
        int fluidColor = fm.fluidTintSource() != null ? fm.fluidTintSource().color(fuelDrumTileEntity.getLevel().getFluidState(fuelDrumTileEntity.getBlockPos())) : -1;
        float red = (float)(fluidColor >> 16 & 0xFF) / 255.0f;
        float green = (float)(fluidColor >> 8 & 0xFF) / 255.0f;
        float blue = (float)(fluidColor & 0xFF) / 255.0f;

        float level = (float)tank.getFluidAmount() / (float)tank.getCapacity();
        float width = 30.0f;
        float fuelWidth = width * level;
        float offsetWidth = width / 2.0f;

        matrixStack.pushPose();
        matrixStack.translate(0.5f, 1.25f, 0.5f);
        matrixStack.mulPose(camera.orientation);
        matrixStack.scale(0.025f, -0.025f, 0.025f);

        /* Background border (4 non-overlapping strips) & remaining bar (+X right, +Y down, +Z towards camera, CCW winding) */
        collector.submitCustomGeometry(matrixStack, RenderTypes.debugQuads(), (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            // Top border
            buffer.addVertex(matrix, -offsetWidth - 1.0f, -2.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth - 1.0f, -1.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth + width + 1.0f, -1.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth + width + 1.0f, -2.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            // Bottom border
            buffer.addVertex(matrix, -offsetWidth - 1.0f, 4.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth - 1.0f, 5.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth + width + 1.0f, 5.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth + width + 1.0f, 4.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            // Left border
            buffer.addVertex(matrix, -offsetWidth - 1.0f, -1.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth - 1.0f, 4.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth, 4.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth, -1.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            // Right border
            buffer.addVertex(matrix, -offsetWidth + width, -1.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth + width, 4.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth + width + 1.0f, 4.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);
            buffer.addVertex(matrix, -offsetWidth + width + 1.0f, -1.0f, 0.0f).setColor(0.5f, 0.5f, 0.5f, 1.0f);

            // Remaining empty bar
            if (fuelWidth < width) {
                buffer.addVertex(matrix, -offsetWidth + fuelWidth, -1.0f, 0.0f).setColor(0.35f, 0.35f, 0.35f, 1.0f);
                buffer.addVertex(matrix, -offsetWidth + fuelWidth, 4.0f, 0.0f).setColor(0.35f, 0.35f, 0.35f, 1.0f);
                buffer.addVertex(matrix, -offsetWidth + width, 4.0f, 0.0f).setColor(0.35f, 0.35f, 0.35f, 1.0f);
                buffer.addVertex(matrix, -offsetWidth + width, -1.0f, 0.0f).setColor(0.35f, 0.35f, 0.35f, 1.0f);
            }
        });

        /* Fluid texture bar (CCW winding facing camera) */
        if (fuelWidth > 0.0f) {
            float minU = sprite.getU0();
            float maxU = minU + (sprite.getU1() - minU) * level;
            float minV = sprite.getV0();
            float maxV = minV + (sprite.getV1() - minV) * 4.0f * 0.0625f;
            collector.submitCustomGeometry(matrixStack, Sheets.translucentBlockItemSheet(), (pose, buffer) -> {
                Matrix4f matrix = pose.pose();
                buffer.addVertex(matrix, -offsetWidth, -1.0f, 0.10f).setColor(red, green, blue, 1.0f).setUv(minU, minV).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0.0f, 0.0f, 1.0f);
                buffer.addVertex(matrix, -offsetWidth, 4.0f, 0.10f).setColor(red, green, blue, 1.0f).setUv(minU, maxV).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0.0f, 0.0f, 1.0f);
                buffer.addVertex(matrix, -offsetWidth + fuelWidth, 4.0f, 0.10f).setColor(red, green, blue, 1.0f).setUv(maxU, maxV).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0.0f, 0.0f, 1.0f);
                buffer.addVertex(matrix, -offsetWidth + fuelWidth, -1.0f, 0.10f).setColor(red, green, blue, 1.0f).setUv(maxU, minV).setOverlay(OverlayTexture.NO_OVERLAY).setUv2(0xF0, 0xF0).setNormal(0.0f, 0.0f, 1.0f);
            });
        }

        /* Fluid Name */
        matrixStack.translate(0.0f, 0.0f, 0.15f);
        matrixStack.scale(0.5f, 0.5f, 0.5f);
        String name = stack.getHoverName().getString();
        float x = (float)(-fontRendererIn.width(name)) / 2.0f;
        collector.submitText(matrixStack, x, -14.0f, Component.literal(name).getVisualOrderText(), false, Font.DisplayMode.NORMAL, 0xF000F0, 0xFFFFFFFF, 0, 0);
        matrixStack.popPose();
    }
}
