package com.mrcrayfish.vehicle.item;

import com.mrcrayfish.vehicle.util.RenderUtil;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;

public class HammerItem
extends Item {
    public HammerItem(Item.Properties properties) {
        super(properties.sword(ToolMaterial.WOOD, 3.0f, -3.0f));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        if ((com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread() && Minecraft.getInstance().hasShiftDown())) {
            RenderUtil.lines((FormattedText)Component.translatable((String)(this.getDescriptionId() + ".info")), 150).forEach(tooltip);
        } else {
            tooltip.accept(Component.translatable((String)"vehicle.info_help").withStyle(ChatFormatting.YELLOW));
        }
    }
}

