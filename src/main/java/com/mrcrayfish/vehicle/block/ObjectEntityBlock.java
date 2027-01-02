package com.mrcrayfish.vehicle.block;

import com.mrcrayfish.vehicle.util.RenderUtil;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public abstract class ObjectEntityBlock
extends BaseEntityBlock {
    public ObjectEntityBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
        ObjectEntityBlock.appendHoverText((Block)this, stack, context, list, flag);
    }

    public static void appendHoverText(Block block, ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
        if ((com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread() && net.minecraft.client.Minecraft.getInstance().hasShiftDown())) {
            list.addAll(RenderUtil.lines((FormattedText)Component.translatable((String)(block.getDescriptionId() + ".info")), 150));
        } else {
            list.add((Component)Component.translatable((String)"vehicle.info_help").withStyle(ChatFormatting.YELLOW));
        }
    }
}

