package com.mrcrayfish.vehicle.client.screen;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.client.render.AbstractVehicleRenderer;
import com.mrcrayfish.vehicle.client.render.CachedVehicle;
import com.mrcrayfish.vehicle.common.entity.PartPosition;
import com.mrcrayfish.vehicle.entity.EngineType;
import com.mrcrayfish.vehicle.inventory.container.EditVehicleContainer;
import com.mrcrayfish.vehicle.util.CommonUtils;
import java.util.Arrays;
import java.util.Collections;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public class EditVehicleScreen
extends AbstractContainerScreen<EditVehicleContainer> {
    private static final Identifier GUI_TEXTURES = Identifier.parse((String)"vehicle:textures/gui/edit_vehicle.png");
    private final Inventory playerInventory;
    private final Container vehicleInventory;
    private final CachedVehicle cachedVehicle;
    private boolean showHelp = true;
    private int windowZoom = 10;
    private int windowX;
    private int windowY;
    private float windowRotationX;
    private float windowRotationY;
    private boolean mouseGrabbed;
    private int mouseGrabbedButton;
    private int mouseClickedX;
    private int mouseClickedY;

    public EditVehicleScreen(EditVehicleContainer container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title, 176, 184);
        this.playerInventory = playerInventory;
        this.vehicleInventory = container.getVehicleInventory();
        this.cachedVehicle = new CachedVehicle(container.getVehicle().getType());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(matrixStack, mouseX, mouseY, partialTicks);
        int left = (this.width - this.imageWidth) / 2;
        int top = (this.height - this.imageHeight) / 2;
        matrixStack.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURES, left, top, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        if (this.cachedVehicle.getProperties().getEngineType() != EngineType.NONE) {
            if (this.vehicleInventory.getItem(0).isEmpty()) {
                matrixStack.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURES, left + 8, top + 17, 176, 0, 16, 16, 256, 256);
            }
        } else if (this.vehicleInventory.getItem(0).isEmpty()) {
            matrixStack.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURES, left + 8, top + 17, 176, 32, 16, 16, 256, 256);
        }
        if (this.cachedVehicle.getProperties().canChangeWheels()) {
            if (this.vehicleInventory.getItem(1).isEmpty()) {
                matrixStack.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURES, left + 8, top + 35, 176, 16, 16, 16, 256, 256);
            }
        } else if (this.vehicleInventory.getItem(1).isEmpty()) {
            matrixStack.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURES, left + 8, top + 35, 176, 32, 16, 16, 256, 256);
        }
        AbstractVehicleRenderer<com.mrcrayfish.vehicle.entity.PoweredVehicleEntity> renderer = (AbstractVehicleRenderer<com.mrcrayfish.vehicle.entity.PoweredVehicleEntity>)this.cachedVehicle.getRenderer();
        if (renderer != null) {
            Quaternionf quaternion = Axis.XP.rotationDegrees(170.0f);
            quaternion.mul((Quaternionfc)Axis.XP.rotationDegrees(this.windowRotationY - (float)(this.mouseGrabbed && this.mouseGrabbedButton == 1 ? mouseY - this.mouseClickedY : 0)));
            quaternion.mul((Quaternionfc)Axis.YP.rotationDegrees(this.windowRotationX + (float)(this.mouseGrabbed && this.mouseGrabbedButton == 1 ? mouseX - this.mouseClickedX : 0)));
            quaternion.mul((Quaternionfc)Axis.YP.rotationDegrees(135.0f));
            PartPosition position = this.cachedVehicle.getProperties().getDisplayPosition();
            var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
            var entityState = dispatcher.extractEntity(((EditVehicleContainer)this.menu).getVehicle(), partialTicks);
            if (entityState instanceof com.mrcrayfish.vehicle.client.render.EntityVehicleRenderer.VehicleRenderState<?> vs) {
                vs.renderInGui = true;
            }
            entityState.shadowRadius = 0.0f;
            entityState.nameTag = null;
            float renderScale = Math.max(1.0f, ((float)this.windowZoom / 10.0f) * 22.0f * (float)position.getScale());
            float yOffset = Math.min(0.75f, 16.0f / renderScale);
            float panX = (this.windowX - (float)(this.mouseGrabbed && this.mouseGrabbedButton == 0 ? mouseX - this.mouseClickedX : 0)) / renderScale;
            float panY = (this.windowY - (float)(this.mouseGrabbed && this.mouseGrabbedButton == 0 ? mouseY - this.mouseClickedY : 0)) / renderScale;
            matrixStack.entity(entityState, renderScale, new org.joml.Vector3f((float)position.getX() - panX, (float)position.getY() + yOffset - panY, (float)position.getZ()), quaternion, null, left + 26, top + 17, left + 168, top + 87);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY) {
        matrixStack.text(this.font, this.title, 8, 6, 0xFF404040, false);
        matrixStack.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, 0xFF404040, false);
        if (this.showHelp) {
            matrixStack.pose().pushMatrix();
            matrixStack.pose().scale(0.5f, 0.5f);
            matrixStack.text(this.font, I18n.get("container.edit_vehicle.window_help"), 56, 38, 0xFFFFFFFF);
            matrixStack.pose().popMatrix();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        if (CommonUtils.isMouseWithin((int)mouseX, (int)mouseY, startX + 26, startY + 17, 142, 70)) {
            if (scrollY < 0.0 && this.windowZoom > 0) {
                this.showHelp = false;
                --this.windowZoom;
            } else if (scrollY > 0.0) {
                this.showHelp = false;
                ++this.windowZoom;
            }
        }
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        if (CommonUtils.isMouseWithin((int)mouseX, (int)mouseY, startX + 26, startY + 17, 142, 70) && !this.mouseGrabbed && (button == 0 || button == 1)) {
            this.mouseGrabbed = true;
            this.mouseGrabbedButton = button == 1 ? 1 : 0;
            this.mouseClickedX = (int)mouseX;
            this.mouseClickedY = (int)mouseY;
            this.showHelp = false;
            return true;
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (this.mouseGrabbed) {
            if (this.mouseGrabbedButton == 0 && button == 0) {
                this.mouseGrabbed = false;
                this.windowX = (int)((double)this.windowX - (mouseX - (double)this.mouseClickedX));
                this.windowY = (int)((double)this.windowY - (mouseY - (double)this.mouseClickedY));
            } else if (this.mouseGrabbedButton == 1 && button == 1) {
                this.mouseGrabbed = false;
                this.windowRotationX = (float)((double)this.windowRotationX + (mouseX - (double)this.mouseClickedX));
                this.windowRotationY = (float)((double)this.windowRotationY - (mouseY - (double)this.mouseClickedY));
            }
        }
        return super.mouseReleased(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(matrixStack, mouseX, mouseY, partialTicks);
        this.extractTooltip(matrixStack, mouseX, mouseY);
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        if (this.vehicleInventory.getItem(0).isEmpty() && CommonUtils.isMouseWithin(mouseX, mouseY, startX + 7, startY + 16, 18, 18)) {
            if (this.cachedVehicle.getProperties().getEngineType() != EngineType.NONE) {
                matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Collections.singletonList(Component.literal("Engine")), Component::getVisualOrderText), mouseX, mouseY);
            } else {
                matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Arrays.asList(Component.literal("Engine"), Component.literal(ChatFormatting.GRAY + "Not applicable")), Component::getVisualOrderText), mouseX, mouseY);
            }
        }
        if (this.vehicleInventory.getItem(1).isEmpty() && CommonUtils.isMouseWithin(mouseX, mouseY, startX + 7, startY + 34, 18, 18)) {
            if (this.cachedVehicle.getProperties().canChangeWheels()) {
                matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Collections.singletonList(Component.literal("Wheels")), Component::getVisualOrderText), mouseX, mouseY);
            } else {
                matrixStack.setTooltipForNextFrame(this.font, Lists.transform(Arrays.asList(Component.literal("Wheels"), Component.literal(ChatFormatting.GRAY + "Not applicable")), Component::getVisualOrderText), mouseX, mouseY);
            }
        }
    }
}

