package com.mrcrayfish.vehicle.client.screen;

import com.google.common.collect.Lists;
import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.init.ModFluids;
import com.mrcrayfish.vehicle.inventory.container.FluidMixerContainer;
import com.mrcrayfish.vehicle.tileentity.FluidMixerTileEntity;
import com.mrcrayfish.vehicle.util.FluidUtils;
import com.mrcrayfish.vehicle.util.RenderUtil;
import java.util.Arrays;
import java.util.Collections;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.material.Fluid;
import com.mrcrayfish.vehicle.fabric.fluid.FluidStack;

public class FluidMixerScreen
extends AbstractContainerScreen<FluidMixerContainer> {
    private static final Identifier GUI = Identifier.parse((String)"vehicle:textures/gui/fluid_mixer.png");
    private Inventory playerInventory;
    private FluidMixerTileEntity fluidMixerTileEntity;

    public FluidMixerScreen(FluidMixerContainer container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title, 176, 180);
        this.playerInventory = playerInventory;
        this.fluidMixerTileEntity = container.getFluidExtractor();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY, float partialTicks) {
        FluidStack stack;
        super.extractRenderState(matrixStack, mouseX, mouseY, partialTicks);
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        if (this.fluidMixerTileEntity.getBlazeFluidStack() != null) {
            stack = this.fluidMixerTileEntity.getBlazeFluidStack();
            if (this.isMouseWithinRegion(startX + 33, startY + 17, 16, 29, mouseX, mouseY)) {
                if (stack.getAmount() > 0) {
                    matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Arrays.asList(stack.getHoverName(), Component.literal(ChatFormatting.GRAY.toString() + this.fluidMixerTileEntity.getBlazeLevel() + "/" + this.fluidMixerTileEntity.getBlazeTank().getCapacity() + " mB")), Component::getVisualOrderText), mouseX, mouseY);
                } else {
                    matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Collections.singletonList(Component.literal("No Fluid")), Component::getVisualOrderText), mouseX, mouseY);
                }
            }
        }
        if (this.fluidMixerTileEntity.getEnderSapFluidStack() != null) {
            stack = this.fluidMixerTileEntity.getEnderSapFluidStack();
            if (this.isMouseWithinRegion(startX + 33, startY + 52, 16, 29, mouseX, mouseY)) {
                if (stack.getAmount() > 0) {
                    matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Arrays.asList(stack.getHoverName(), Component.literal(ChatFormatting.GRAY.toString() + this.fluidMixerTileEntity.getEnderSapLevel() + "/" + this.fluidMixerTileEntity.getEnderSapTank().getCapacity() + " mB")), Component::getVisualOrderText), mouseX, mouseY);
                } else {
                    matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Collections.singletonList(Component.literal("No Fluid")), Component::getVisualOrderText), mouseX, mouseY);
                }
            }
        }
        if (this.fluidMixerTileEntity.getFueliumFluidStack() != null) {
            stack = this.fluidMixerTileEntity.getFueliumFluidStack();
            if (this.isMouseWithinRegion(startX + 151, startY + 20, 16, 59, mouseX, mouseY)) {
                if (stack.getAmount() > 0) {
                    matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Arrays.asList(stack.getHoverName(), Component.literal(ChatFormatting.GRAY.toString() + this.fluidMixerTileEntity.getFueliumLevel() + "/" + this.fluidMixerTileEntity.getFueliumTank().getCapacity() + " mB")), Component::getVisualOrderText), mouseX, mouseY);
                } else {
                    matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Collections.singletonList(Component.literal("No Fluid")), Component::getVisualOrderText), mouseX, mouseY);
                }
            }
        }
        this.extractTooltip(matrixStack, mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY) {
        matrixStack.text(this.font, this.title, 8, 6, 0xFF404040, false);
        matrixStack.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0xFF404040, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(matrixStack, mouseX, mouseY, partialTicks);
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX, startY, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        if (this.fluidMixerTileEntity.getRemainingFuel() >= 0) {
            int remainingFuel = (int)(14.0 * ((double)this.fluidMixerTileEntity.getRemainingFuel() / (double)this.fluidMixerTileEntity.getFuelMaxProgress()));
            matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + 9, startY + 31 + 14 - remainingFuel, 176, 14 - remainingFuel, 14, remainingFuel + 1, 256, 256);
        }
        if (this.fluidMixerTileEntity.canMix()) {
            int colorFade;
            int alpha;
            int blazeColorRGB = FluidUtils.getAverageFluidColor(this.fluidMixerTileEntity.getBlazeFluidStack().getFluid());
            int sapColorRGB = FluidUtils.getAverageFluidColor(this.fluidMixerTileEntity.getEnderSapFluidStack().getFluid());
            int blazeColor = 0x82000000 | blazeColorRGB;
            int sapColor = 0x82000000 | sapColorRGB;
            int redBlaze = blazeColor >> 16 & 0xFF;
            int greenBlaze = blazeColor >> 8 & 0xFF;
            int blueBlaze = blazeColor & 0xFF;
            int redSap = sapColor >> 16 & 0xFF;
            int greenSap = sapColor >> 8 & 0xFF;
            int blueSap = sapColor & 0xFF;
            int statrColorRGB = ((redBlaze + redSap) / 2 & 0xFF) << 16 | ((greenBlaze + greenSap) / 2 & 0xFF) << 8 | (blueBlaze + blueSap) / 2 & 0xFF;
            int statrColor = 0x82000000 | statrColorRGB;
            int fluidColor = 0x82000000 | FluidUtils.getAverageFluidColor((Fluid)ModFluids.FUELIUM.get());
            double extractionPercentage = (double)this.fluidMixerTileEntity.getExtractionProgress() / (double)((Integer)Config.SERVER.mixerMixTime.get()).intValue();
            double lenghtItem = 76.0;
            double lenghtHorizontal = 12.0;
            double lenghtVerticle = 8.0;
            double lenghtNode = 10.0;
            double lenghtTotal = lenghtItem + lenghtHorizontal + lenghtVerticle + lenghtNode * 2.0;
            double percentageStart = 0.0;
            double percentageHorizontal = Mth.clamp((double)((extractionPercentage - percentageStart) / (lenghtHorizontal / lenghtTotal)), (double)0.0, (double)1.0);
            int left = startX + 51;
            int top = startY + 27;
            matrixStack.fill(left, top, (int)((double)left + 12.0 * percentageHorizontal), top + 8, blazeColor);
            matrixStack.fill(left, top += 36, (int)((double)left + 12.0 * percentageHorizontal), top + 8, sapColor);
            percentageStart += lenghtHorizontal / lenghtTotal;
            left += 12;
            top -= 37;
            if (extractionPercentage >= percentageStart) {
                alpha = (int)(130.0 * Mth.clamp((double)((extractionPercentage - percentageStart) / (lenghtNode / lenghtTotal)), (double)0.0, (double)1.0));
                colorFade = alpha << 24 | blazeColorRGB;
                matrixStack.fill(left, top, left + 10, top + 10, colorFade);
                colorFade = alpha << 24 | sapColorRGB;
                matrixStack.fill(left, top += 36, left + 10, top + 10, colorFade);
            }
            percentageStart += lenghtNode / lenghtTotal;
            ++left;
            top -= 26;
            if (extractionPercentage >= percentageStart) {
                double percentageVerticle = Mth.clamp((double)((extractionPercentage - percentageStart) / (lenghtVerticle / lenghtTotal)), (double)0.0, (double)1.0);
                matrixStack.fill(left, top, left + 8, (int)((double)top + 8.0 * percentageVerticle), blazeColor);
                matrixStack.fill(left, (int)((double)(top += 26) - 8.0 * percentageVerticle), left + 8, top, sapColor);
            }
            percentageStart += lenghtVerticle / lenghtTotal;
            --left;
            top -= 18;
            if (extractionPercentage >= percentageStart) {
                alpha = (int)(130.0 * Mth.clamp((double)((extractionPercentage - percentageStart) / (lenghtNode / lenghtTotal)), (double)0.0, (double)1.0));
                colorFade = alpha << 24 | statrColorRGB;
                matrixStack.fill(left, top, left + 10, top + 10, colorFade);
            }
            if (extractionPercentage >= (percentageStart += lenghtNode / lenghtTotal)) {
                left = startX + 73;
                top = startY + 36;
                int right = left + 76;
                int bottom = top + 26;
                double percentageItem = Mth.clamp((double)((extractionPercentage - percentageStart) / (lenghtItem / lenghtTotal)), (double)0.0, (double)1.0);
                matrixStack.fillGradient(left, top, right, bottom, statrColor, fluidColor);
                matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, left, top, 176, 14, 76, 26, 256, 256);
                int extractionProgress = (int)(76.0 * percentageItem + 1.0);
                matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, left + extractionProgress, top, 73 + extractionProgress, 36, 76 - extractionProgress, 26, 256, 256);
            }
        }
        this.drawSmallFluidTank(this.fluidMixerTileEntity.getBlazeFluidStack(), matrixStack, startX + 33, startY + 17, (double)this.fluidMixerTileEntity.getBlazeLevel() / (double)this.fluidMixerTileEntity.getBlazeTank().getCapacity());
        this.drawSmallFluidTank(this.fluidMixerTileEntity.getEnderSapFluidStack(), matrixStack, startX + 33, startY + 52, (double)this.fluidMixerTileEntity.getEnderSapLevel() / (double)this.fluidMixerTileEntity.getEnderSapTank().getCapacity());
        this.drawFluidTank(this.fluidMixerTileEntity.getFueliumFluidStack(), matrixStack, startX + 151, startY + 20, (double)this.fluidMixerTileEntity.getFueliumLevel() / (double)this.fluidMixerTileEntity.getFueliumTank().getCapacity());
    }

    private void drawFluidTank(FluidStack fluid, GuiGraphicsExtractor matrixStack, int x, int y, double level) {
        FluidUtils.drawFluidTankInGUI(matrixStack, fluid, x, y, level, 59);
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, x, y, 176, 44, 16, 59, 256, 256);
    }

    private void drawSmallFluidTank(FluidStack fluid, GuiGraphicsExtractor matrixStack, int x, int y, double level) {
        FluidUtils.drawFluidTankInGUI(matrixStack, fluid, x, y, level, 29);
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, x, y, 176, 44, 16, 29, 256, 256);
    }

    private boolean isMouseWithinRegion(int x, int y, int width, int height, int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}

