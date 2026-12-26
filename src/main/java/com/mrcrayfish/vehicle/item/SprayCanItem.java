package com.mrcrayfish.vehicle.item;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.item.IDyeable;
import com.mrcrayfish.vehicle.util.RenderUtil;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

public class SprayCanItem
extends Item
implements IDyeable {
    public SprayCanItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        if ((com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread() && net.minecraft.client.Minecraft.getInstance().hasShiftDown())) {
            RenderUtil.lines((FormattedText)Component.translatable((String)(this.getDescriptionId() + ".info")), 150).forEach(tooltip);
        } else {
            if (this.hasColor(stack)) {
                tooltip.accept(Component.literal((String)String.format("#%06X", this.getColor(stack))).withStyle(ChatFormatting.BLUE));
            } else {
                tooltip.accept(Component.translatable((String)(this.getDescriptionId() + ".empty")).withStyle(ChatFormatting.RED));
            }
            tooltip.accept(Component.translatable((String)"vehicle.info_help").withStyle(ChatFormatting.YELLOW));
        }
    }

    public static CompoundTag getStackTag(ItemStack stack) {
        CustomData data = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, (Object)CustomData.EMPTY);
        CompoundTag compound = data.copyTag();
        Item item = stack.getItem();
        if (item instanceof SprayCanItem) {
            SprayCanItem sprayCan = (SprayCanItem)item;
            if (!compound.contains("RemainingSprays")) {
                compound.putInt("RemainingSprays", sprayCan.getCapacity(stack));
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of((CompoundTag)compound));
            }
        }
        return compound;
    }

    public boolean isBarVisible(ItemStack stack) {
        CustomData data = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, (Object)CustomData.EMPTY);
        CompoundTag compound = data.copyTag();
        if (compound.contains("RemainingSprays")) {
            int remainingSprays = compound.getIntOr("RemainingSprays", 0);
            return this.hasColor(stack) && remainingSprays < this.getCapacity(stack);
        }
        return true;
    }

    public int getBarWidth(ItemStack stack) {
        CustomData data = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, (Object)CustomData.EMPTY);
        CompoundTag compound = data.copyTag();
        if (compound.contains("RemainingSprays")) {
            return Math.round(13.0f * ((float)compound.getIntOr("RemainingSprays", 0) / (float)this.getCapacity(stack)));
        }
        return 0;
    }

    public float getRemainingSprays(ItemStack stack) {
        CustomData data = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, (Object)CustomData.EMPTY);
        CompoundTag compound = data.copyTag();
        if (compound.contains("RemainingSprays")) {
            return (float)compound.getIntOr("RemainingSprays", 0) / (float)this.getCapacity(stack);
        }
        return 0.0f;
    }

    public int getCapacity(ItemStack stack) {
        CustomData data = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, (Object)CustomData.EMPTY);
        CompoundTag compound = data.copyTag();
        if (compound.contains("Capacity")) {
            return compound.getIntOr("Capacity", 0);
        }
        return (Integer)Config.SERVER.sprayCanCapacity.get();
    }

    public void refill(ItemStack stack) {
        CompoundTag compound = SprayCanItem.getStackTag(stack);
        compound.putInt("RemainingSprays", this.getCapacity(stack));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of((CompoundTag)compound));
    }
}

