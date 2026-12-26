package com.mrcrayfish.vehicle.init;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.vehicle.crafting.FluidExtractorRecipe;
import com.mrcrayfish.vehicle.crafting.FluidMixerRecipe;
import com.mrcrayfish.vehicle.crafting.WorkstationRecipe;
import com.mrcrayfish.vehicle.recipe.RecipeColorSprayCan;
import com.mrcrayfish.vehicle.recipe.RecipeRefillSprayCan;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTER = DeferredRegister.create((Registry)BuiltInRegistries.RECIPE_SERIALIZER, (String)"vehicle");
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RecipeColorSprayCan>> COLOR_SPRAY_CAN = REGISTER.register("color_spray_can", () -> new RecipeSerializer<>(MapCodec.unit(RecipeColorSprayCan::new), StreamCodec.of((buf, val) -> {}, buf -> new RecipeColorSprayCan())));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RecipeRefillSprayCan>> REFILL_SPRAY_CAN = REGISTER.register("refill_spray_can", () -> new RecipeSerializer<>(MapCodec.unit(RecipeRefillSprayCan::new), StreamCodec.of((buf, val) -> {}, buf -> new RecipeRefillSprayCan())));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FluidExtractorRecipe>> FLUID_EXTRACTOR = REGISTER.register("fluid_extractor", () -> new RecipeSerializer<>(FluidExtractorRecipe.CODEC, FluidExtractorRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FluidMixerRecipe>> FLUID_MIXER = REGISTER.register("fluid_mixer", () -> new RecipeSerializer<>(FluidMixerRecipe.CODEC, FluidMixerRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WorkstationRecipe>> WORKSTATION = REGISTER.register("workstation", () -> new RecipeSerializer<>(WorkstationRecipe.CODEC, WorkstationRecipe.STREAM_CODEC));
}

