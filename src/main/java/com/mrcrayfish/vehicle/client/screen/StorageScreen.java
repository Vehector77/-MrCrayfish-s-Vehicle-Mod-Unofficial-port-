package com.mrcrayfish.vehicle.client.screen;

import com.mrcrayfish.vehicle.inventory.container.StorageContainer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public class StorageScreen
extends AbstractContainerScreen<StorageContainer> {
    private static final Identifier CHEST_GUI_TEXTURE = Identifier.parse((String)"textures/gui/container/generic_54.png");
    private final Inventory playerInventory;
    private final int inventoryRows;

    public StorageScreen(StorageContainer container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title, 176, 114 + (container.getStorageInventory().getContainerSize() / 9) * 18);
        this.playerInventory = playerInventory;
        this.inventoryRows = container.getStorageInventory().getContainerSize() / 9;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(matrixStack, mouseX, mouseY, partialTicks);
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
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, CHEST_GUI_TEXTURE, startX, startY, 0, 0, this.imageWidth, this.inventoryRows * 18 + 17, 256, 256);
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, CHEST_GUI_TEXTURE, startX, startY + this.inventoryRows * 18 + 17, 0, 126, this.imageWidth, 96, 256, 256);
    }
}

