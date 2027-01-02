package com.mrcrayfish.vehicle.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class CommonUtils {
    public static CompoundTag getOrCreateStackTag(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return data.copyTag();
    }

    public static void writeItemStackToTag(HolderLookup.Provider registries, CompoundTag compound, String key, ItemStack stack) {
        if (!stack.isEmpty()) {
            ItemStack.CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, registries), stack).result().ifPresent(tag -> compound.put(key, tag));
        }
    }

    public static ItemStack readItemStackFromTag(HolderLookup.Provider registries, CompoundTag compound, String key) {
        if (compound.contains(key)) {
            return ItemStack.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, registries), compound.getCompoundOrEmpty(key)).result().orElse(ItemStack.EMPTY);
        }
        return ItemStack.EMPTY;
    }

    public static java.util.Optional<net.minecraft.world.entity.EntityType<?>> entityTypeByString(String id) {
        net.minecraft.resources.Identifier rl = net.minecraft.resources.Identifier.tryParse(id);
        return rl != null ? net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(rl) : java.util.Optional.empty();
    }

    public static void sendInfoMessage(Player player, String message) {
        if (player instanceof ServerPlayer sp) {
            sp.sendSystemMessage(Component.translatable(message), true);
        }
    }

    public static boolean isMouseWithin(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}

