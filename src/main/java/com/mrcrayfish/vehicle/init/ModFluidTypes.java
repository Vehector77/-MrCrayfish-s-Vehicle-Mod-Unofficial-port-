package com.mrcrayfish.vehicle.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

public class ModFluidTypes {
    @Environment(EnvType.CLIENT)
    public static void registerClient() {
        FluidRenderingRegistry.register(
                ModFluids.FUELIUM.get(),
                ModFluids.FLOWING_FUELIUM.get(),
                new FluidModel.Unbaked(
                        new Material(Identifier.fromNamespaceAndPath("vehicle", "block/fuelium_still")),
                        new Material(Identifier.fromNamespaceAndPath("vehicle", "block/fuelium_flowing")),
                        new Material(Identifier.fromNamespaceAndPath("vehicle", "block/fuelium_overlay")),
                        null
                )
        );
        FluidRenderingRegistry.register(
                ModFluids.ENDER_SAP.get(),
                ModFluids.FLOWING_ENDER_SAP.get(),
                new FluidModel.Unbaked(
                        new Material(Identifier.fromNamespaceAndPath("vehicle", "block/ender_sap_still")),
                        new Material(Identifier.fromNamespaceAndPath("vehicle", "block/ender_sap_flowing")),
                        new Material(Identifier.fromNamespaceAndPath("vehicle", "block/ender_sap_overlay")),
                        null
                )
        );
        FluidRenderingRegistry.register(
                ModFluids.BLAZE_JUICE.get(),
                ModFluids.FLOWING_BLAZE_JUICE.get(),
                new FluidModel.Unbaked(
                        new Material(Identifier.fromNamespaceAndPath("vehicle", "block/blaze_juice_still")),
                        new Material(Identifier.fromNamespaceAndPath("vehicle", "block/blaze_juice_flowing")),
                        new Material(Identifier.fromNamespaceAndPath("vehicle", "block/blaze_juice_overlay")),
                        null
                )
        );
    }
}
