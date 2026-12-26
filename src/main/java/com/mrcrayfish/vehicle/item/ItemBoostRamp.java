package com.mrcrayfish.vehicle.item;

import com.mrcrayfish.vehicle.block.BoostRampBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class ItemBoostRamp
extends BlockItem {
    public ItemBoostRamp(Block block) {
        super(block, new Item.Properties().useBlockDescriptionPrefix().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath()))));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
        com.mrcrayfish.vehicle.block.ObjectEntityBlock.appendHoverText(this.getBlock(), stack, context, lines, flag);
        lines.forEach(tooltip);
    }

    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        BlockState state;
        Block block;
        if (context.getClickedFace() == Direction.UP && (block = (state = context.getLevel().getBlockState(context.getClickedPos())).getBlock()) instanceof BoostRampBlock) {
            if (!((Boolean)state.getValue((Property)BoostRampBlock.STACKED)).booleanValue()) {
                context.getLevel().setBlockAndUpdate(context.getClickedPos(), (BlockState)block.defaultBlockState().setValue(BoostRampBlock.DIRECTION, ((state.getValue(BoostRampBlock.DIRECTION)))).setValue(BoostRampBlock.STACKED, Boolean.valueOf(true)));
            }
            return InteractionResult.SUCCESS;
        }
        return super.onItemUseFirst(stack, context);
    }
}

