package com.mrcrayfish.vehicle.init;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.vehicle.fabric.DeferredHolder;
import com.mrcrayfish.vehicle.fabric.DeferredRegister;
import com.mrcrayfish.vehicle.world.storage.loot.functions.CopyFluidTanks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

public class ModLootFunctions {
    private static final DeferredRegister<MapCodec<? extends LootItemFunction>> REGISTER = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, "vehicle");
    public static final DeferredHolder<MapCodec<? extends LootItemFunction>, MapCodec<CopyFluidTanks>> COPY_FLUID_TANKS = REGISTER.register("copy_fluid_tanks", () -> CopyFluidTanks.CODEC);

    public static void init() {
        REGISTER.register();
    }
}
