package com.mrcrayfish.vehicle.item;

import com.mrcrayfish.vehicle.entity.IWheelType;
import com.mrcrayfish.vehicle.item.IDyeable;
import com.mrcrayfish.vehicle.item.PartItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class WheelItem
extends PartItem
implements IDyeable {
    private IWheelType wheelType;

    public WheelItem(IWheelType wheelType, Item.Properties properties) {
        super(properties);
        this.wheelType = wheelType;
    }

    public IWheelType getWheelType() {
        return this.wheelType;
    }

    @Override
    @OnlyIn(value=Dist.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flagIn) {
        tooltip.accept(Component.translatable("vehicle.wheel_info.road").append(": ").withStyle(ChatFormatting.YELLOW).append(Component.literal(this.wheelType.getRoadMultiplier() + "x").withStyle(ChatFormatting.GRAY)));
        tooltip.accept(Component.translatable("vehicle.wheel_info.dirt").append(": ").withStyle(ChatFormatting.YELLOW).append(Component.literal(this.wheelType.getDirtMultiplier() + "x").withStyle(ChatFormatting.GRAY)));
        tooltip.accept(Component.translatable("vehicle.wheel_info.snow").append(": ").withStyle(ChatFormatting.YELLOW).append(Component.literal(this.wheelType.getSnowMultiplier() + "x").withStyle(ChatFormatting.GRAY)));
    }
}

