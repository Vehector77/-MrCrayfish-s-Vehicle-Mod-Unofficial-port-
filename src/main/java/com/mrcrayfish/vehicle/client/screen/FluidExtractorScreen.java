package com.mrcrayfish.vehicle.client.screen;

import com.google.common.collect.Lists;
import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.crafting.FluidEntry;
import com.mrcrayfish.vehicle.inventory.container.FluidExtractorContainer;
import com.mrcrayfish.vehicle.tileentity.FluidExtractorTileEntity;
import com.mrcrayfish.vehicle.util.FluidUtils;
import com.mrcrayfish.vehicle.util.RenderUtil;
import java.util.Arrays;
import java.util.Collections;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.mrcrayfish.vehicle.fabric.fluid.FluidStack;

public class FluidExtractorScreen
extends AbstractContainerScreen<FluidExtractorContainer> {
    private static final Identifier GUI = Identifier.parse((String)"vehicle:textures/gui/fluid_extractor.png");
    private Inventory playerInventory;
    private FluidExtractorTileEntity fluidExtractorTileEntity;

    public FluidExtractorScreen(FluidExtractorContainer container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title, 176, 166);
        this.playerInventory = playerInventory;
        this.fluidExtractorTileEntity = container.getFluidExtractor();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(matrixStack, mouseX, mouseY, partialTicks);
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        if (this.fluidExtractorTileEntity.getFluidStackTank() != null) {
            FluidStack stack = this.fluidExtractorTileEntity.getFluidStackTank();
            if (this.isMouseWithinRegion(startX + 127, startY + 14, 16, 59, mouseX, mouseY)) {
                if (stack.getAmount() > 0) {
                    matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Arrays.asList(stack.getHoverName(), Component.literal(ChatFormatting.GRAY.toString() + this.fluidExtractorTileEntity.getFluidLevel() + "/" + this.fluidExtractorTileEntity.getCapacity() + " mB")), Component::getVisualOrderText), mouseX, mouseY);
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
        if (this.fluidExtractorTileEntity.getRemainingFuel() >= 0) {
            int remainingFuel = (int)(14.0 * ((double)this.fluidExtractorTileEntity.getRemainingFuel() / (double)this.fluidExtractorTileEntity.getFuelMaxProgress()));
            matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + 64, startY + 53 + 14 - remainingFuel, 176, 14 - remainingFuel, 14, remainingFuel + 1, 256, 256);
        }
        if (this.fluidExtractorTileEntity.canExtract()) {
            int left = startX + 93 + 1;
            int top = startY + 34;
            int right = left + 23 - 1;
            int bottom = top + 16;
            FluidEntry fluidExtract = this.fluidExtractorTileEntity.getCurrentRecipe().getResult();
            int fluidColor = -1;
            if (fluidExtract != null) {
                fluidColor = 0xFF000000 | FluidUtils.getAverageFluidColor(fluidExtract.getFluid());
            }
            matrixStack.fillGradient(left, top, right, bottom, -1, fluidColor);
            matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + 93, startY + 34, 176, 14, 23, 16, 256, 256);
            double extractionPercentage = (double)this.fluidExtractorTileEntity.getExtractionProgress() / (double)((Integer)Config.SERVER.extractorExtractTime.get()).intValue();
            int extractionProgress = (int)(22.0 * extractionPercentage + 1.0);
            matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + 93 + extractionProgress, startY + 34, 93 + extractionProgress, 34, 23 - extractionProgress, 17, 256, 256);
        }
        this.drawFluidTank(this.fluidExtractorTileEntity.getFluidStackTank(), matrixStack, startX + 127, startY + 14, (double)this.fluidExtractorTileEntity.getFluidLevel() / (double)this.fluidExtractorTileEntity.getCapacity(), 59);
    }

    private void drawFluidTank(FluidStack fluid, GuiGraphicsExtractor matrixStack, int x, int y, double level, int height) {
        FluidUtils.drawFluidTankInGUI(matrixStack, fluid, x, y, level, height);
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, x, y, 176, 44, 16, 59, 256, 256);
    }

    private boolean isMouseWithinRegion(int x, int y, int width, int height, int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}

