package com.mrcrayfish.vehicle.recipe;

import com.google.common.collect.Lists;
import com.mrcrayfish.vehicle.init.ModRecipeSerializers;
import com.mrcrayfish.vehicle.item.IDyeable;
import java.util.ArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;

public class RecipeColorSprayCan
extends CustomRecipe {
    public RecipeColorSprayCan() {
        super();
    }

    public boolean matches(CraftingInput input, Level worldIn) {
        ItemStack dyeableItem = ItemStack.EMPTY;
        ArrayList dyes = Lists.newArrayList();
        for (int i = 0; i < input.size(); ++i) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof IDyeable) {
                if (!dyeableItem.isEmpty()) {
                    return false;
                }
                dyeableItem = stack.copy();
                continue;
            }
            if (!stack.is(ConventionalItemTags.DYES)) {
                return false;
            }
            dyes.add(stack);
        }
        return !dyeableItem.isEmpty() && !dyes.isEmpty();
    }

    public ItemStack assemble(CraftingInput input) {
        ItemStack dyeableItem = ItemStack.EMPTY;
        ArrayList<net.minecraft.world.item.DyeColor> dyes = Lists.newArrayList();
        for (int i = 0; i < input.size(); ++i) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof IDyeable) {
                if (!dyeableItem.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                dyeableItem = stack.copy();
                continue;
            }
            if (!(stack.getItem() instanceof DyeItem)) {
                return ItemStack.EMPTY;
            }
            dyes.add(stack.getOrDefault(net.minecraft.core.component.DataComponents.DYE, net.minecraft.world.item.DyeColor.WHITE));
        }
        return !dyeableItem.isEmpty() && !dyes.isEmpty() ? IDyeable.dyeStack(dyeableItem, dyes) : ItemStack.EMPTY;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<RecipeColorSprayCan> getSerializer() {
        return ModRecipeSerializers.COLOR_SPRAY_CAN.get();
    }
}

