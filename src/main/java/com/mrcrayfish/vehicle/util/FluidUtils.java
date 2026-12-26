package com.mrcrayfish.vehicle.util;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.joml.Matrix4f;

public class FluidUtils {
    private static final Map<Identifier, Integer> CACHE_FLUID_COLOR = new HashMap<Identifier, Integer>();

    @OnlyIn(value=Dist.CLIENT)
    public static void clearCacheFluidColor() {
        CACHE_FLUID_COLOR.clear();
    }

    @OnlyIn(value=Dist.CLIENT)
    public static int getAverageFluidColor(Fluid fluid) {
        Integer cachedColor = CACHE_FLUID_COLOR.get(BuiltInRegistries.FLUID.getKey(fluid));
        if (cachedColor != null) {
            return cachedColor;
        }
        int fluidColor = -1;
        net.minecraft.client.renderer.block.FluidModel fm = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        TextureAtlasSprite sprite = fm.stillMaterial().sprite();
        if (sprite != null) {
            long totalRed = 0L;
            long totalGreen = 0L;
            long totalBlue = 0L;
            int pixelCount = 0;
            for (int i = 0; i < sprite.contents().height(); ++i) {
                for (int j = 0; j < sprite.contents().width(); ++j) {
                    int color = sprite.getPixelRGBA(0, j, i);
                    int alpha = color >> 24 & 0xFF;
                    if (alpha == 0) continue;
                    int red = color >> 16 & 0xFF;
                    int green = color >> 8 & 0xFF;
                    int blue = color & 0xFF;
                    totalRed += (long)(red * red);
                    totalGreen += (long)(green * green);
                    totalBlue += (long)(blue * blue);
                    pixelCount++;
                }
            }
            if (pixelCount > 0) {
                int r = (int)Math.sqrt(totalRed / (long)pixelCount) & 0xFF;
                int g = (int)Math.sqrt(totalGreen / (long)pixelCount) & 0xFF;
                int b = (int)Math.sqrt(totalBlue / (long)pixelCount) & 0xFF;
                if (fm.fluidTintSource() != null) {
                    int tint = fm.fluidTintSource().color(fluid.defaultFluidState());
                    r = (r * (tint >> 16 & 0xFF)) / 255;
                    g = (g * (tint >> 8 & 0xFF)) / 255;
                    b = (b * (tint & 0xFF)) / 255;
                }
                fluidColor = r << 16 | g << 8 | b;
            }
        }
        CACHE_FLUID_COLOR.put(BuiltInRegistries.FLUID.getKey(fluid), fluidColor);
        return fluidColor;
    }

    public static int transferFluid(net.neoforged.neoforge.transfer.ResourceHandler<net.neoforged.neoforge.transfer.fluid.FluidResource> source, net.neoforged.neoforge.transfer.ResourceHandler<net.neoforged.neoforge.transfer.fluid.FluidResource> target, int maxAmount) {
        if (maxAmount <= 0 || source.size() == 0) return 0;
        net.neoforged.neoforge.transfer.fluid.FluidResource resource = source.getResource(0);
        if (resource.isEmpty()) return 0;
        int canTransfer;
        try (net.neoforged.neoforge.transfer.transaction.Transaction tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
            int extracted = source.extract(resource, maxAmount, tx);
            if (extracted <= 0) return 0;
            canTransfer = target.insert(resource, extracted, tx);
            if (canTransfer == extracted) {
                tx.commit();
                return canTransfer;
            }
        }
        if (canTransfer > 0) {
            try (net.neoforged.neoforge.transfer.transaction.Transaction tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                int extracted = source.extract(resource, canTransfer, tx);
                if (extracted > 0 && target.insert(resource, extracted, tx) == extracted) {
                    tx.commit();
                    return extracted;
                }
            }
        }
        return 0;
    }

    public static int transferFluid(IFluidHandler source, IFluidHandler target, int maxAmount) {
        int filled;
        FluidStack drained = source.drain(maxAmount, IFluidHandler.FluidAction.SIMULATE);
        if (drained.getAmount() > 0 && (filled = target.fill(drained, IFluidHandler.FluidAction.SIMULATE)) > 0) {
            drained = source.drain(filled, IFluidHandler.FluidAction.EXECUTE);
            return target.fill(drained, IFluidHandler.FluidAction.EXECUTE);
        }
        return 0;
    }

    @OnlyIn(value=Dist.CLIENT)
    public static void drawFluidTankInGUI(GuiGraphicsExtractor graphics, FluidStack fluid, int x, int y, double percent, int height) {
        if (fluid == null || fluid.isEmpty()) {
            return;
        }
        int fillHeight = Math.max(0, Math.min(height, (int)Math.round(percent * (double)height)));
        if (fillHeight > 0) {
            int color = 0xFF000000 | FluidUtils.getAverageFluidColor(fluid.getFluid());
            graphics.fill(x, y + (height - fillHeight), x + 16, y + height, color);
        }
    }

    @OnlyIn(value=Dist.CLIENT)
    public static void drawFluidInLevel(FluidTank tank, Level world, BlockPos pos, PoseStack matrixStack, SubmitNodeCollector collector, float x, float y, float z, float width, float height, float depth, int light, FluidSides sides) {
        if (tank.isEmpty()) {
            return;
        }
        net.minecraft.client.renderer.block.FluidModel fm = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(tank.getFluid().getFluid().defaultFluidState());
        TextureAtlasSprite sprite = fm.stillMaterial().sprite();
        int waterColor = fm.fluidTintSource() != null ? fm.fluidTintSource().color(world.getFluidState(pos)) : -1;
        float red = (float)(waterColor >> 16 & 0xFF) / 255.0f;
        float green = (float)(waterColor >> 8 & 0xFF) / 255.0f;
        float blue = (float)(waterColor & 0xFF) / 255.0f;
        float side = 0.9f;
        float minU = sprite.getU0();
        float maxU = Math.min(minU + (sprite.getU1() - minU) * depth, sprite.getU1());
        float minV = sprite.getV0();
        float maxV = Math.min(minV + (sprite.getV1() - minV) * height, sprite.getV1());
        final float fMaxU = maxU;
        final float fMaxVSide = maxV;
        final float fMaxVUp = Math.min(minV + (sprite.getV1() - minV) * width, sprite.getV1());
        collector.submitCustomGeometry(matrixStack, Sheets.translucentBlockItemSheet(), (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            if (sides.test(Direction.WEST)) {
                buffer.addVertex(matrix, x + width, y, z).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(fMaxU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x, y, z).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(minU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x, y + height, z).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(minU, fMaxVSide).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x + width, y + height, z).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(fMaxU, fMaxVSide).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            }
            if (sides.test(Direction.EAST)) {
                buffer.addVertex(matrix, x, y, z + depth).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(fMaxU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x + width, y, z + depth).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(minU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x + width, y + height, z + depth).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(minU, fMaxVSide).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x, y + height, z + depth).setColor(red - 0.25f, green - 0.25f, blue - 0.25f, 1.0f).setUv(fMaxU, fMaxVSide).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            }
            if (sides.test(Direction.SOUTH)) {
                buffer.addVertex(matrix, x + width, y, z + depth).setColor(red * side, green * side, blue * side, 1.0f).setUv(fMaxU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x + width, y, z).setColor(red * side, green * side, blue * side, 1.0f).setUv(minU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x + width, y + height, z).setColor(red * side, green * side, blue * side, 1.0f).setUv(minU, fMaxVSide).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x + width, y + height, z + depth).setColor(red * side, green * side, blue * side, 1.0f).setUv(fMaxU, fMaxVSide).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            }
            if (sides.test(Direction.NORTH)) {
                buffer.addVertex(matrix, x, y, z).setColor(red * side, green * side, blue * side, 1.0f).setUv(minU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x, y, z + depth).setColor(red * side, green * side, blue * side, 1.0f).setUv(fMaxU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x, y + height, z + depth).setColor(red * side, green * side, blue * side, 1.0f).setUv(fMaxU, fMaxVSide).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x, y + height, z).setColor(red * side, green * side, blue * side, 1.0f).setUv(minU, fMaxVSide).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            }
            if (sides.test(Direction.UP)) {
                buffer.addVertex(matrix, x, y + height, z).setColor(red, green, blue, 1.0f).setUv(fMaxU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x, y + height, z + depth).setColor(red, green, blue, 1.0f).setUv(minU, minV).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x + width, y + height, z + depth).setColor(red, green, blue, 1.0f).setUv(minU, fMaxVUp).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
                buffer.addVertex(matrix, x + width, y + height, z).setColor(red, green, blue, 1.0f).setUv(fMaxU, fMaxVUp).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(light & 0xFFFF, light >> 16).setNormal(0.0f, 1.0f, 0.0f);
            }
        });
    }

    public static class FluidSides {
        private final EnumMap<Direction, Boolean> map = new EnumMap(Direction.class);

        public FluidSides(Direction ... sides) {
            Stream.of(Direction.values()).forEach(direction -> this.map.put((Direction)direction, false));
            Stream.of(sides).forEach(direction -> this.map.put((Direction)direction, true));
        }

        public boolean test(Direction direction) {
            return this.map.get(direction);
        }
    }
}

