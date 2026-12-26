package com.mrcrayfish.vehicle.client;

import com.mrcrayfish.vehicle.crafting.FluidExtractorRecipe;
import com.mrcrayfish.vehicle.crafting.FluidMixerRecipe;
import com.mrcrayfish.vehicle.crafting.WorkstationRecipe;
import com.mrcrayfish.vehicle.init.ModRecipeTypes;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

public class ClientRecipes {
    @Nullable
    private static RecipeMap syncedRecipes = null;

    @SubscribeEvent
    public void onRecipesReceived(RecipesReceivedEvent event) {
        syncedRecipes = event.getRecipeMap();
    }

    @SubscribeEvent
    public void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        syncedRecipes = null;
    }

    public static Collection<RecipeHolder<?>> getRecipes() {
        if (syncedRecipes != null) {
            return syncedRecipes.values();
        }
        var server = Minecraft.getInstance().getSingleplayerServer();
        if (server != null) {
            return server.getRecipeManager().getRecipes();
        }
        return Collections.emptyList();
    }

    public static List<WorkstationRecipe> getWorkstationRecipes() {
        if (syncedRecipes != null) {
            return syncedRecipes.byType(ModRecipeTypes.WORKSTATION.get()).stream()
                    .map(RecipeHolder::value)
                    .collect(Collectors.toList());
        }
        return getRecipes().stream()
                .map(RecipeHolder::value)
                .filter(WorkstationRecipe.class::isInstance)
                .map(WorkstationRecipe.class::cast)
                .collect(Collectors.toList());
    }

    @Nullable
    public static WorkstationRecipe getWorkstationRecipe(EntityType<?> entityType) {
        return getWorkstationRecipes().stream()
                .filter(r -> r.getVehicle() == entityType)
                .findFirst()
                .orElse(null);
    }

    public static List<FluidMixerRecipe> getFluidMixerRecipes() {
        if (syncedRecipes != null) {
            return syncedRecipes.byType(ModRecipeTypes.FLUID_MIXER.get()).stream()
                    .map(RecipeHolder::value)
                    .collect(Collectors.toList());
        }
        return getRecipes().stream()
                .map(RecipeHolder::value)
                .filter(FluidMixerRecipe.class::isInstance)
                .map(FluidMixerRecipe.class::cast)
                .collect(Collectors.toList());
    }

    public static List<FluidExtractorRecipe> getFluidExtractorRecipes() {
        if (syncedRecipes != null) {
            return syncedRecipes.byType(ModRecipeTypes.FLUID_EXTRACTOR.get()).stream()
                    .map(RecipeHolder::value)
                    .collect(Collectors.toList());
        }
        return getRecipes().stream()
                .map(RecipeHolder::value)
                .filter(FluidExtractorRecipe.class::isInstance)
                .map(FluidExtractorRecipe.class::cast)
                .collect(Collectors.toList());
    }
}
