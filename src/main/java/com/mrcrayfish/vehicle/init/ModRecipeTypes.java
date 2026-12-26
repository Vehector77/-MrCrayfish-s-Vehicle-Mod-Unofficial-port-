package com.mrcrayfish.vehicle.init;

import com.mrcrayfish.vehicle.crafting.FluidExtractorRecipe;
import com.mrcrayfish.vehicle.crafting.FluidMixerRecipe;
import com.mrcrayfish.vehicle.crafting.WorkstationRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> REGISTER = DeferredRegister.create((Registry)BuiltInRegistries.RECIPE_TYPE, (String)"vehicle");
    public static final DeferredHolder<RecipeType<?>, RecipeType<FluidExtractorRecipe>> FLUID_EXTRACTOR = REGISTER.register("fluid_extractor", () -> RecipeType.simple((Identifier)Identifier.parse((String)"vehicle:fluid_extractor")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<FluidMixerRecipe>> FLUID_MIXER = REGISTER.register("fluid_mixer", () -> RecipeType.simple((Identifier)Identifier.parse((String)"vehicle:fluid_mixer")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<WorkstationRecipe>> WORKSTATION = REGISTER.register("workstation", () -> RecipeType.simple((Identifier)Identifier.parse((String)"vehicle:workstation")));
}

