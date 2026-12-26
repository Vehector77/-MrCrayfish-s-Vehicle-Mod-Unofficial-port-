package com.mrcrayfish.vehicle.init;

import com.mrcrayfish.vehicle.fluid.SimpleFluidType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModFluidTypes {
    public static final DeferredRegister<FluidType> REGISTER = DeferredRegister.create((ResourceKey)NeoForgeRegistries.Keys.FLUID_TYPES, (String)"vehicle");
    public static final DeferredHolder<FluidType, FluidType> FUELIUM = REGISTER.register("fuelium", () -> new SimpleFluidType(FluidType.Properties.create().canSwim(true).canDrown(false).motionScale(0.014).density(900).viscosity(900).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY), Identifier.fromNamespaceAndPath((String)"vehicle", (String)"block/fuelium_still"), Identifier.fromNamespaceAndPath((String)"vehicle", (String)"block/fuelium_flowing")));
    public static final DeferredHolder<FluidType, FluidType> ENDER_SAP = REGISTER.register("ender_sap", () -> new SimpleFluidType(FluidType.Properties.create().canSwim(true).canDrown(false).motionScale(0.014).viscosity(3000).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY), Identifier.fromNamespaceAndPath((String)"vehicle", (String)"block/ender_sap_still"), Identifier.fromNamespaceAndPath((String)"vehicle", (String)"block/ender_sap_flowing")));
    public static final DeferredHolder<FluidType, FluidType> BLAZE_JUICE = REGISTER.register("blaze_juice", () -> new SimpleFluidType(FluidType.Properties.create().canSwim(true).canDrown(false).motionScale(0.014).viscosity(800).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY), Identifier.fromNamespaceAndPath((String)"vehicle", (String)"block/blaze_juice_still"), Identifier.fromNamespaceAndPath((String)"vehicle", (String)"block/blaze_juice_flowing")));
    @net.neoforged.fml.common.EventBusSubscriber(modid = "vehicle", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static class ClientFluidModels {
        @net.neoforged.bus.api.SubscribeEvent
        public static void registerFluidModels(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent event) {
            event.register(new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "block/fuelium_still")),
                new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "block/fuelium_flowing")),
                new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "block/fuelium_overlay")),
                (net.neoforged.neoforge.client.fluid.FluidTintSource) null), com.mrcrayfish.vehicle.init.ModFluids.FUELIUM, com.mrcrayfish.vehicle.init.ModFluids.FLOWING_FUELIUM);
            event.register(new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "block/ender_sap_still")),
                new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "block/ender_sap_flowing")),
                new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "block/ender_sap_overlay")),
                (net.neoforged.neoforge.client.fluid.FluidTintSource) null), com.mrcrayfish.vehicle.init.ModFluids.ENDER_SAP, com.mrcrayfish.vehicle.init.ModFluids.FLOWING_ENDER_SAP);
            event.register(new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "block/blaze_juice_still")),
                new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "block/blaze_juice_flowing")),
                new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "block/blaze_juice_overlay")),
                (net.neoforged.neoforge.client.fluid.FluidTintSource) null), com.mrcrayfish.vehicle.init.ModFluids.BLAZE_JUICE, com.mrcrayfish.vehicle.init.ModFluids.FLOWING_BLAZE_JUICE);
        }
    }
}

