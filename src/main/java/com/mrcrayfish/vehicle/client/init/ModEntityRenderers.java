package com.mrcrayfish.vehicle.client.init;

import com.mrcrayfish.vehicle.client.render.JackRenderer;
import com.mrcrayfish.vehicle.client.render.tileentity.FluidExtractorRenderer;
import com.mrcrayfish.vehicle.client.render.tileentity.FluidPumpRenderer;
import com.mrcrayfish.vehicle.client.render.tileentity.FuelDrumRenderer;
import com.mrcrayfish.vehicle.client.render.tileentity.GasPumpRenderer;
import com.mrcrayfish.vehicle.client.render.tileentity.GasPumpTankRenderer;
import com.mrcrayfish.vehicle.client.render.tileentity.JackBlockRenderer;
import com.mrcrayfish.vehicle.client.render.tileentity.VehicleCrateRenderer;
import com.mrcrayfish.vehicle.init.ModEntities;
import com.mrcrayfish.vehicle.init.ModTileEntities;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class ModEntityRenderers {
    public static void register() {
        BlockEntityRenderers.register(ModTileEntities.FLUID_EXTRACTOR.get(), FluidExtractorRenderer::new);
        BlockEntityRenderers.register(ModTileEntities.FUEL_DRUM.get(), FuelDrumRenderer::new);
        BlockEntityRenderers.register(ModTileEntities.INDUSTRIAL_FUEL_DRUM.get(), FuelDrumRenderer::new);
        BlockEntityRenderers.register(ModTileEntities.VEHICLE_CRATE.get(), VehicleCrateRenderer::new);
        BlockEntityRenderers.register(ModTileEntities.JACK.get(), JackBlockRenderer::new);
        BlockEntityRenderers.register(ModTileEntities.GAS_PUMP.get(), GasPumpRenderer::new);
        BlockEntityRenderers.register(ModTileEntities.GAS_PUMP_TANK.get(), GasPumpTankRenderer::new);
        BlockEntityRenderers.register(ModTileEntities.FLUID_PUMP.get(), FluidPumpRenderer::new);
        EntityRenderers.register(ModEntities.JACK.get(), JackRenderer::new);
    }
}
