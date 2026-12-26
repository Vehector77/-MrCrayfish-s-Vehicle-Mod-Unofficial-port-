package com.mrcrayfish.vehicle.crafting;

import com.mrcrayfish.vehicle.crafting.WorkstationRecipe;
import com.mrcrayfish.vehicle.init.ModRecipeTypes;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class WorkstationRecipes {
    @Nullable
    public static WorkstationRecipe getRecipe(EntityType<?> entityType, Level world) {
        if (!(world instanceof net.minecraft.server.level.ServerLevel sl)) {
            return null;
        }
        return sl.recipeAccess().getRecipes().stream()
            .map(net.minecraft.world.item.crafting.RecipeHolder::value)
            .filter(WorkstationRecipe.class::isInstance)
            .map(WorkstationRecipe.class::cast)
            .filter(recipe -> recipe.getVehicle() == entityType)
            .findFirst()
            .orElse(null);
    }
}

