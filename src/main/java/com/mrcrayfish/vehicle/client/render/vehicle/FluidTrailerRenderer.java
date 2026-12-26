package com.mrcrayfish.vehicle.client.render.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.client.model.ISpecialModel;
import com.mrcrayfish.vehicle.client.model.SpecialModels;
import com.mrcrayfish.vehicle.client.render.AbstractTrailerRenderer;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.entity.trailer.FluidTrailerEntity;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.joml.Matrix4f;

public class FluidTrailerRenderer
extends AbstractTrailerRenderer<FluidTrailerEntity> {
    public FluidTrailerRenderer(Supplier<VehicleProperties> defaultProperties) {
        super(defaultProperties);
    }

    @Override
    public void render(@Nullable FluidTrailerEntity vehicle, PoseStack matrixStack, SubmitNodeCollector renderTypeBuffer, float partialTicks, int light) {
        this.renderDamagedPart(vehicle, SpecialModels.FLUID_TRAILER.getModel(), matrixStack, renderTypeBuffer, light);
        this.renderWheel(vehicle, matrixStack, renderTypeBuffer, false, -0.71875f, -0.5f, -0.15625f, 1.25f, partialTicks, light);
        this.renderWheel(vehicle, matrixStack, renderTypeBuffer, true, 0.71875f, -0.5f, -0.15625f, 1.25f, partialTicks, light);
        if (vehicle != null && vehicle.getTank() != null) {
            float height = 9.9f * ((float)vehicle.getTank().getFluidAmount() / (float)vehicle.getTank().getCapacity()) * 0.0625f;
            this.drawFluid(vehicle, vehicle.getTank(), matrixStack, renderTypeBuffer, -0.3875f, -0.1875f, -0.99f, 0.7625f, height, 1.67f, light);
        }
    }

    private void drawFluid(FluidTrailerEntity vehicle, FluidTank tank, PoseStack matrixStack, SubmitNodeCollector renderTypeBuffer, float x, float y, float z, float width, float height, float depth, int light) {
        Fluid fluid = tank.getFluid().getFluid();
        if (fluid == Fluids.EMPTY) {
            return;
        }
        net.minecraft.client.renderer.block.FluidModel fm = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        TextureAtlasSprite sprite = fm.stillMaterial().sprite();
        int fluidColor = fm.fluidTintSource() != null ? fm.fluidTintSource().color(fluid.defaultFluidState()) : -1;
        float red = (float)(fluidColor >> 16 & 0xFF) / 255.0f;
        float green = (float)(fluidColor >> 8 & 0xFF) / 255.0f;
        float blue = (float)(fluidColor & 0xFF) / 255.0f;
        float minU = sprite.getU0();
        float maxU = Math.min(minU + (sprite.getU1() - minU) * width, sprite.getU1());
        float minV = sprite.getV0();
        float maxV = Math.min(minV + (sprite.getV1() - minV) * height, sprite.getV1());
        final float fMaxU1 = maxU;
        final float fMaxV1 = maxV;
        final float fMaxU2 = Math.min(minU + (sprite.getU1() - minU) * depth, sprite.getU1());
        final float fMaxV2 = Math.min(minV + (sprite.getV1() - minV) * width, sprite.getV1());
        renderTypeBuffer.submitCustomGeometry(matrixStack, net.minecraft.client.renderer.Sheets.translucentBlockItemSheet(), (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            buffer.addVertex(matrix, x + width, y, z).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(fMaxU1, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x, y, z).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(minU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x, y + height, z).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(minU, fMaxV1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x + width, y + height, z).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(fMaxU1, fMaxV1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x, y, z + depth).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(fMaxU1, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x + width, y, z + depth).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(minU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x + width, y + height, z + depth).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(minU, fMaxV1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x, y + height, z + depth).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(fMaxU1, fMaxV1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x, y + height, z).setColor(red, green, blue, 1.0f).setUv(fMaxU2, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x, y + height, z + depth).setColor(red, green, blue, 1.0f).setUv(minU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x + width, y + height, z + depth).setColor(red, green, blue, 1.0f).setUv(minU, fMaxV2).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            buffer.addVertex(matrix, x + width, y + height, z).setColor(red, green, blue, 1.0f).setUv(fMaxU2, fMaxV2).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
        });
    }

    @Override
    @Nullable
    public EntityRayTracer.IRayTraceTransforms getRayTraceTransforms() {
        return (tracer, transforms, parts) -> EntityRayTracer.createTransformListForPart((ISpecialModel)SpecialModels.FLUID_TRAILER, (HashMap<EntityRayTracer.RayTracePart, List<EntityRayTracer.MatrixTransformation>>)parts, (List<EntityRayTracer.MatrixTransformation>)transforms, new EntityRayTracer.MatrixTransformation[0]);
    }
}

