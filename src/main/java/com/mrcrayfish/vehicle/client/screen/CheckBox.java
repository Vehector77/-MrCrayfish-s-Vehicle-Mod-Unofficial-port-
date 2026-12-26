package com.mrcrayfish.vehicle.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public class CheckBox
extends AbstractWidget {
    private static final Identifier GUI = Identifier.parse((String)"vehicle:textures/gui/components.png");
    private boolean toggled = false;

    public CheckBox(int left, int top, Component title) {
        super(left, top, 8, 8, title);
    }

    public void setToggled(boolean toggled) {
        this.toggled = toggled;
    }

    public boolean isToggled() {
        return this.toggled;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY, float partialTicks) {
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, this.getX(), this.getY(), 0, 0, 8, 8, 256, 256);
        if (this.toggled) {
            matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, this.getX(), this.getY() - 1, 8, 0, 9, 8, 256, 256);
        }
        matrixStack.text(Minecraft.getInstance().font, this.getMessage().getString(), this.getX() + 12, this.getY(), 0xFFFFFFFF);
    }

    @Override
    public void onClick(net.minecraft.client.input.MouseButtonEvent event, boolean isDoubleClick) {
        this.toggled = !this.toggled;
    }

    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}

