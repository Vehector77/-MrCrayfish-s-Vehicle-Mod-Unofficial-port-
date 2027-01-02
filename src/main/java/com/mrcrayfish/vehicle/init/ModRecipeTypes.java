package com.mrcrayfish.vehicle.init;

import com.mrcrayfish.vehicle.crafting.FluidExtractorRecipe;
import com.mrcrayfish.vehicle.crafting.FluidMixerRecipe;
import com.mrcrayfish.vehicle.crafting.WorkstationRecipe;
import com.mrcrayfish.vehicle.fabric.DeferredHolder;
import com.mrcrayfish.vehicle.fabric.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

public class ModRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> REGISTER = DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, "vehicle");
    public static final DeferredHolder<RecipeType<?>, RecipeType<FluidExtractorRecipe>> FLUID_EXTRACTOR = REGISTER.register("fluid_extractor", () -> simple("vehicle:fluid_extractor"));
    public static final DeferredHolder<RecipeType<?>, RecipeType<FluidMixerRecipe>> FLUID_MIXER = REGISTER.register("fluid_mixer", () -> simple("vehicle:fluid_mixer"));
    public static final DeferredHolder<RecipeType<?>, RecipeType<WorkstationRecipe>> WORKSTATION = REGISTER.register("workstation", () -> simple("vehicle:workstation"));

    private static <T extends Recipe<?>> RecipeType<T> simple(String id) {
        return new RecipeType<>() {
            @Override
            public String toString() {
                return id;
            }
        };
    }
}
