package com.mrcrayfish.vehicle;

import com.mrcrayfish.vehicle.block.RotatedObjectBlock;
import com.mrcrayfish.vehicle.common.CommonEvents;
import com.mrcrayfish.vehicle.common.FluidNetworkHandler;
import com.mrcrayfish.vehicle.common.ItemLookup;
import com.mrcrayfish.vehicle.common.entity.HeldVehicleDataHandler;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.init.ModBlocks;
import com.mrcrayfish.vehicle.init.ModContainers;
import com.mrcrayfish.vehicle.init.ModDataComponents;
import com.mrcrayfish.vehicle.init.ModDataKeys;
import com.mrcrayfish.vehicle.init.ModEntities;
import com.mrcrayfish.vehicle.init.ModFluids;
import com.mrcrayfish.vehicle.init.ModItemTabs;
import com.mrcrayfish.vehicle.init.ModItems;
import com.mrcrayfish.vehicle.init.ModLootFunctions;
import com.mrcrayfish.vehicle.init.ModRecipeSerializers;
import com.mrcrayfish.vehicle.init.ModRecipeTypes;
import com.mrcrayfish.vehicle.init.ModSounds;
import com.mrcrayfish.vehicle.init.ModTileEntities;
import com.mrcrayfish.vehicle.network.PacketHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class VehicleMod implements ModInitializer {
    public static final Logger LOGGER = LogManager.getLogger("vehicle");

    @Override
    public void onInitialize() {
        Config.init();
        ModDataComponents.REGISTER.register();
        ModFluids.REGISTER.register();
        ModBlocks.REGISTER.register();
        ModItems.REGISTER.register();
        ModItemTabs.REGISTER.register();
        ModEntities.REGISTER.register();
        ModTileEntities.REGISTER.register();
        ModContainers.REGISTER.register();
        ModSounds.REGISTER.register();
        ModRecipeTypes.REGISTER.register();
        ModRecipeSerializers.REGISTER.register();
        ModLootFunctions.init();

        registerCapabilities();
        PacketHandler.register();

        VehicleProperties.loadProperties();
        HeldVehicleDataHandler.register();
        ItemLookup.init();
        ModDataKeys.register();
        CommonEvents.register();
        FluidNetworkHandler.register();
    }

    private static void registerCapabilities() {
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> {
            BlockState state;
            if (side != null && (state = be.getBlockState()).getProperties().contains(RotatedObjectBlock.DIRECTION)) {
                Direction direction = state.getValue(RotatedObjectBlock.DIRECTION);
                if (side == direction.getCounterClockWise()) {
                    return be.getBlazeTank().toStorage();
                }
                if (side == direction) {
                    return be.getEnderSapTank().toStorage();
                }
                if (side == direction.getClockWise()) {
                    return be.getFueliumTank().toStorage();
                }
            }
            return null;
        }, ModTileEntities.FLUID_MIXER.get());

        FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.getFluidTank().toStorage(), ModTileEntities.FLUID_EXTRACTOR.get());
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.getFluidTank().toStorage(), ModTileEntities.FUEL_DRUM.get());
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.getFluidTank().toStorage(), ModTileEntities.INDUSTRIAL_FUEL_DRUM.get());
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.getFluidTank().toStorage(), ModTileEntities.GAS_PUMP_TANK.get());

        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ContainerStorage.of(be, side), ModTileEntities.FLUID_MIXER.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ContainerStorage.of(be, side), ModTileEntities.FLUID_EXTRACTOR.get());
    }
}
