package com.mrcrayfish.vehicle.datagen;

import com.mrcrayfish.vehicle.crafting.WorkstationIngredient;
import com.mrcrayfish.vehicle.crafting.WorkstationRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ICondition;

public class WorkstationRecipeBuilder {
    private final Identifier entityId;
    private final List<WorkstationIngredient> ingredients;
    private final List<ICondition> conditions = new ArrayList<ICondition>();

    public WorkstationRecipeBuilder(Identifier entityId, List<WorkstationIngredient> ingredients) {
        this.entityId = entityId;
        this.ingredients = ingredients;
    }

    public static WorkstationRecipeBuilder crafting(Identifier entityId, List<WorkstationIngredient> ingredients) {
        return new WorkstationRecipeBuilder(entityId, ingredients);
    }

    public WorkstationRecipeBuilder addCondition(ICondition condition) {
        this.conditions.add(condition);
        return this;
    }

    public void save(RecipeOutput output, String name) {
        this.save(output, Identifier.parse((String)name));
    }

    public void save(RecipeOutput output, Identifier id) {
        RecipeOutput target = this.conditions.isEmpty() ? output : output.withConditions(this.conditions.toArray(new ICondition[0]));
        EntityType entityType = (EntityType)BuiltInRegistries.ENTITY_TYPE.get(this.entityId);
        target.accept(id, (Recipe)new WorkstationRecipe(entityType, this.ingredients), null);
    }
}

