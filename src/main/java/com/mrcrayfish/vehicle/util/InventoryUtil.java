package com.mrcrayfish.vehicle.util;

import com.mrcrayfish.vehicle.crafting.WorkstationIngredient;
import java.util.Random;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class InventoryUtil {
    private static final Random RANDOM = new Random();

    public static void writeInventoryToNBT(net.minecraft.world.level.storage.ValueOutput output, String tagName, Container inventory, HolderLookup.Provider registries) {
        CompoundTag tmp = new CompoundTag();
        writeInventoryToNBT(tmp, tagName, inventory, registries);
        output.store(tagName, CompoundTag.CODEC, tmp.getListOrEmpty(tagName).isEmpty() ? new CompoundTag() : tmp);
    }

    public static <T extends Container> T readInventoryToNBT(net.minecraft.world.level.storage.ValueInput input, String tagName, T t, HolderLookup.Provider registries) {
        input.read(tagName, CompoundTag.CODEC).ifPresent(tmp -> readInventoryToNBT(tmp, tagName, t, registries));
        return t;
    }

    public static void writeInventoryToNBT(CompoundTag compound, String tagName, Container inventory, HolderLookup.Provider registries) {
        ListTag tagList = new ListTag();
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) continue;
            CompoundTag stackTag = new CompoundTag();
            stackTag.putByte("Slot", (byte)i);
            ItemStack.CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, registries), stack).result().ifPresent(tag -> {
                if (tag instanceof CompoundTag ct) stackTag.merge(ct);
            });
            tagList.add(stackTag);
        }
        compound.put(tagName, (Tag)tagList);
    }

    public static <T extends Container> T readInventoryToNBT(CompoundTag compound, String tagName, T t, HolderLookup.Provider registries) {
        if (compound.contains(tagName)) {
            ListTag tagList = compound.getListOrEmpty(tagName);
            for (int i = 0; i < tagList.size(); ++i) {
                CompoundTag tagCompound = tagList.getCompoundOrEmpty(i);
                byte slot = tagCompound.getByteOr("Slot", (byte)-1);
                if (slot < 0 || slot >= t.getContainerSize()) continue;
                t.setItem((int)slot, ItemStack.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, registries), tagCompound).result().orElse(ItemStack.EMPTY));
            }
        }
        return t;
    }

    public static void dropInventoryItems(Level worldIn, double x, double y, double z, Container inventory) {
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            ItemStack itemstack = inventory.getItem(i);
            if (itemstack.isEmpty()) continue;
            InventoryUtil.spawnItemStack(worldIn, x, y, z, itemstack);
        }
    }

    public static void spawnItemStack(Level worldIn, double x, double y, double z, ItemStack stack) {
        float offsetX = -0.25f + RANDOM.nextFloat() * 0.5f;
        float offsetY = RANDOM.nextFloat() * 0.8f;
        float offsetZ = -0.25f + RANDOM.nextFloat() * 0.5f;
        while (!stack.isEmpty()) {
            ItemEntity entity = new ItemEntity(worldIn, x + (double)offsetX, y + (double)offsetY, z + (double)offsetZ, stack.split(RANDOM.nextInt(21) + 10));
            entity.setDeltaMovement(RANDOM.nextGaussian() * 0.05, RANDOM.nextGaussian() * 0.05 + 0.2, RANDOM.nextGaussian() * 0.05);
            entity.setDefaultPickUpDelay();
            worldIn.addFreshEntity(entity);
        }
    }

    public static int getItemAmount(Player player, Item item) {
        int amount = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty() || stack.getItem() != item) continue;
            amount += stack.getCount();
        }
        return amount;
    }

    public static boolean hasItemAndAmount(Player player, Item item, int amount) {
        int count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack == null || stack.getItem() != item) continue;
            count += stack.getCount();
        }
        return amount <= count;
    }

    public static boolean removeItemWithAmount(Player player, Item item, int amount) {
        if (InventoryUtil.hasItemAndAmount(player, item, amount)) {
            for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
                ItemStack stack = player.getInventory().getItem(i);
                if (stack.isEmpty() || stack.getItem() != item) continue;
                if (amount - stack.getCount() < 0) {
                    stack.shrink(amount);
                    return true;
                }
                player.getInventory().getNonEquipmentItems().set(i, ItemStack.EMPTY);
                if ((amount -= stack.getCount()) != 0) continue;
                return true;
            }
        }
        return false;
    }

    public static int getItemStackAmount(Player player, ItemStack find) {
        int count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.isEmpty() || !InventoryUtil.areItemStacksEqualIgnoreCount(stack, find)) continue;
            count += stack.getCount();
        }
        return count;
    }

    public static boolean hasItemStack(Player player, ItemStack find) {
        int count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.isEmpty() || !InventoryUtil.areItemStacksEqualIgnoreCount(stack, find)) continue;
            count += stack.getCount();
        }
        return find.getCount() <= count;
    }

    public static boolean hasWorkstationIngredient(Player player, WorkstationIngredient find) {
        int count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.isEmpty() || !find.test(stack)) continue;
            count += stack.getCount();
        }
        return find.getCount() <= count;
    }

    public static boolean removeItemStack(Player player, ItemStack find) {
        int amount = find.getCount();
        for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty() || !InventoryUtil.areItemStacksEqualIgnoreCount(stack, find)) continue;
            if (amount - stack.getCount() < 0) {
                stack.shrink(amount);
                return true;
            }
            player.getInventory().getNonEquipmentItems().set(i, ItemStack.EMPTY);
            if ((amount -= stack.getCount()) != 0) continue;
            return true;
        }
        return false;
    }

    public static boolean removeWorkstationIngredient(Player player, WorkstationIngredient find) {
        int amount = find.getCount();
        for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty() || !find.test(stack)) continue;
            if (amount - stack.getCount() < 0) {
                stack.shrink(amount);
                return true;
            }
            player.getInventory().getNonEquipmentItems().set(i, ItemStack.EMPTY);
            if ((amount -= stack.getCount()) != 0) continue;
            return true;
        }
        return false;
    }

    public static boolean areItemStacksEqualIgnoreCount(ItemStack source, ItemStack target) {
        return ItemStack.isSameItemSameComponents((ItemStack)source, (ItemStack)target);
    }
}

