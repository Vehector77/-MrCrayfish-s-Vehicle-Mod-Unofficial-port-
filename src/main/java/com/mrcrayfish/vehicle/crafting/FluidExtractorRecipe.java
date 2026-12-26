package com.mrcrayfish.vehicle.crafting;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.vehicle.crafting.FluidEntry;
import com.mrcrayfish.vehicle.init.ModRecipeSerializers;
import com.mrcrayfish.vehicle.init.ModRecipeTypes;
import com.mrcrayfish.vehicle.util.InventoryUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public class FluidExtractorRecipe
implements Recipe<SingleRecipeInput> {
    public static final com.mojang.serialization.Codec<net.minecraft.world.item.Item> INGREDIENT_ITEM_CODEC = RecordCodecBuilder.create(inst -> inst.group(
        net.minecraft.core.registries.BuiltInRegistries.ITEM.byNameCodec().fieldOf("id").forGetter(item -> item)
    ).apply(inst, item -> item));
    public static final MapCodec<FluidExtractorRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(INGREDIENT_ITEM_CODEC.fieldOf("ingredient").forGetter(r -> r.ingredientItem), FluidEntry.CODEC.fieldOf("result").forGetter(FluidExtractorRecipe::getResult)).apply(inst, FluidExtractorRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidExtractorRecipe> STREAM_CODEC = StreamCodec.of((buf, recipe) -> {
        ItemStack.STREAM_CODEC.encode(buf, recipe.getIngredient());
        FluidEntry.STREAM_CODEC.encode(buf, recipe.getResult());
    }, buf -> {
        ItemStack ingredient = (ItemStack)ItemStack.STREAM_CODEC.decode(buf);
        FluidEntry result = (FluidEntry)FluidEntry.STREAM_CODEC.decode(buf);
        return new FluidExtractorRecipe(ingredient, result);
    });
    private final net.minecraft.world.item.Item ingredientItem;
    private ItemStack ingredient;
    private FluidEntry result;

    public FluidExtractorRecipe(net.minecraft.world.item.Item ingredientItem, FluidEntry result) {
        this.ingredientItem = ingredientItem;
        this.result = result;
    }

    public FluidExtractorRecipe(ItemStack ingredient, FluidEntry result) {
        this.ingredientItem = ingredient.getItem();
        this.ingredient = ingredient;
        this.result = result;
    }

    public ItemStack getIngredient() {
        if (this.ingredient == null) {
            this.ingredient = new ItemStack(this.ingredientItem);
        }
        return this.ingredient;
    }

    public FluidEntry getResult() {
        return this.result;
    }

    public boolean matches(SingleRecipeInput input, Level worldIn) {
        ItemStack source = input.getItem(0);
        return InventoryUtil.areItemStacksEqualIgnoreCount(source, this.getIngredient());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput inv) {
        return ItemStack.EMPTY;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<FluidExtractorRecipe> getSerializer() {
        return ModRecipeSerializers.FLUID_EXTRACTOR.get();
    }

    @Override
    public RecipeType<FluidExtractorRecipe> getType() {
        return ModRecipeTypes.FLUID_EXTRACTOR.get();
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
}

