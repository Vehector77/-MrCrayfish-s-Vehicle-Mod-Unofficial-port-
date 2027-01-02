package com.mrcrayfish.vehicle.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class FluidPipeItem
extends BlockItem {
    public FluidPipeItem(Block block) {
        super(block, new Item.Properties().useBlockDescriptionPrefix().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath()))));
    }

    @Override
    public void appendHoverText(net.minecraft.world.item.ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
        com.mrcrayfish.vehicle.block.ObjectEntityBlock.appendHoverText(this.getBlock(), stack, context, lines, flag);
        lines.forEach(tooltip);
    }
}

