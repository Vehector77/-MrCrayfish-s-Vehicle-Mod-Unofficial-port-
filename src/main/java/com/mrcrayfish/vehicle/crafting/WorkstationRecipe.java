package com.mrcrayfish.vehicle.crafting;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.vehicle.crafting.WorkstationIngredient;
import com.mrcrayfish.vehicle.init.ModRecipeSerializers;
import com.mrcrayfish.vehicle.init.ModRecipeTypes;
import com.mrcrayfish.vehicle.util.InventoryUtil;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class WorkstationRecipe
implements Recipe<RecipeInput> {
    public static final MapCodec<WorkstationRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("vehicle").forGetter(WorkstationRecipe::getVehicle), WorkstationIngredient.CODEC.listOf().fieldOf("materials").forGetter(WorkstationRecipe::getMaterials)).apply(inst, WorkstationRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, WorkstationRecipe> STREAM_CODEC = StreamCodec.of((buf, recipe) -> {
        buf.writeIdentifier(BuiltInRegistries.ENTITY_TYPE.getKey(recipe.getVehicle()));
        WorkstationIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, recipe.getMaterials());
    }, buf -> {
        EntityType<?> vehicle = BuiltInRegistries.ENTITY_TYPE.getValue(buf.readIdentifier());
        List<WorkstationIngredient> materials = WorkstationIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
        return new WorkstationRecipe(vehicle, materials);
    });
    private EntityType<?> vehicle;
    private ImmutableList<WorkstationIngredient> materials;

    public WorkstationRecipe(EntityType<?> vehicle, List<WorkstationIngredient> materials) {
        this.vehicle = vehicle;
        this.materials = ImmutableList.copyOf(materials);
    }

    public EntityType<?> getVehicle() {
        return this.vehicle;
    }

    public ImmutableList<WorkstationIngredient> getMaterials() {
        return this.materials;
    }

    public boolean matches(RecipeInput inv, Level worldIn) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput inv) {
        return ItemStack.EMPTY;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<WorkstationRecipe> getSerializer() {
        return ModRecipeSerializers.WORKSTATION.get();
    }

    @Override
    public RecipeType<WorkstationRecipe> getType() {
        return ModRecipeTypes.WORKSTATION.get();
    }

    @Override
    public net.minecraft.world.item.crafting.PlacementInfo placementInfo() {
        return net.minecraft.world.item.crafting.PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() {
        return net.minecraft.world.item.crafting.RecipeBookCategories.CRAFTING_MISC;
    }

    public boolean hasMaterials(Player player) {
        for (WorkstationIngredient ingredient : this.getMaterials()) {
            if (InventoryUtil.hasWorkstationIngredient(player, ingredient)) continue;
            return false;
        }
        return true;
    }

    public void consumeMaterials(Player player) {
        for (WorkstationIngredient ingredient : this.getMaterials()) {
            InventoryUtil.removeWorkstationIngredient(player, ingredient);
        }
    }
}

