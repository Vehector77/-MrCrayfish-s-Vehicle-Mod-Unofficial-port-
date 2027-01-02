package com.mrcrayfish.vehicle.inventory.container.slot;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public class FuelSlot
extends Slot {
    public FuelSlot(Container inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    public boolean mayPlace(ItemStack stack) {
        if (FuelSlot.isBucket(stack)) return true;
        if (this.container instanceof net.minecraft.world.level.block.entity.BlockEntity be && be.getLevel() != null) {
            return be.getLevel().fuelValues().isFuel(stack);
        }
        return false;
    }

    public int getMaxStackSize(ItemStack stack) {
        return FuelSlot.isBucket(stack) ? 1 : super.getMaxStackSize(stack);
    }

    public static boolean isBucket(ItemStack stack) {
        return stack.getItem() == Items.BUCKET;
    }
}

