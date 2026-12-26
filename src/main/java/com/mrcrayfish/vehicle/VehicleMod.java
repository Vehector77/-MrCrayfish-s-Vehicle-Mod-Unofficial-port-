package com.mrcrayfish.vehicle;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.block.RotatedObjectBlock;
import com.mrcrayfish.vehicle.client.ClientHandler;
import com.mrcrayfish.vehicle.client.init.KeyBinds;
import com.mrcrayfish.vehicle.client.init.ModBlockEntityRenderers;
import com.mrcrayfish.vehicle.common.CommonEvents;
import com.mrcrayfish.vehicle.common.FluidNetworkHandler;
import com.mrcrayfish.vehicle.common.ItemLookup;
import com.mrcrayfish.vehicle.common.entity.HeldVehicleDataHandler;
import com.mrcrayfish.vehicle.util.LegacyFluidTankResourceHandler;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.init.ModBlocks;
import com.mrcrayfish.vehicle.init.ModContainers;
import com.mrcrayfish.vehicle.init.ModDataComponents;
import com.mrcrayfish.vehicle.init.ModDataKeys;
import com.mrcrayfish.vehicle.init.ModEntities;
import com.mrcrayfish.vehicle.init.ModFluidTypes;
import com.mrcrayfish.vehicle.init.ModFluids;
import com.mrcrayfish.vehicle.init.ModItemTabs;
import com.mrcrayfish.vehicle.init.ModItems;
import com.mrcrayfish.vehicle.init.ModLootFunctions;
import com.mrcrayfish.vehicle.init.ModRecipeSerializers;
import com.mrcrayfish.vehicle.init.ModRecipeTypes;
import com.mrcrayfish.vehicle.init.ModSounds;
import com.mrcrayfish.vehicle.init.ModTileEntities;
import com.mrcrayfish.vehicle.item.JerryCanItem;
import com.mrcrayfish.vehicle.network.PacketHandler;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.Container;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(value="vehicle")
public class VehicleMod {
    public static final Logger LOGGER = LogManager.getLogger((String)"vehicle");
    private final IEventBus modEventBus;

    public VehicleMod(IEventBus eventBus, ModContainer container) {
        this.modEventBus = eventBus;
        ModBlocks.REGISTER.register(eventBus);
        ModItems.REGISTER.register(eventBus);
        ModItemTabs.REGISTER.register(eventBus);
        ModEntities.REGISTER.register(eventBus);
        ModTileEntities.REGISTER.register(eventBus);
        ModContainers.REGISTER.register(eventBus);
        ModSounds.REGISTER.register(eventBus);
        ModRecipeTypes.REGISTER.register(eventBus);
        ModRecipeSerializers.REGISTER.register(eventBus);
        ModFluids.REGISTER.register(eventBus);
        ModFluidTypes.REGISTER.register(eventBus);
        ModDataComponents.REGISTER.register(eventBus);
        ModDataKeys.registerBus(eventBus);
        HeldVehicleDataHandler.registerBus(eventBus);
        ModLootFunctions.init(eventBus);
        container.registerConfig(ModConfig.Type.SERVER, (IConfigSpec)Config.serverSpec);
        container.registerConfig(ModConfig.Type.CLIENT, (IConfigSpec)Config.clientSpec);
        eventBus.addListener(this::onCommonSetup);
        eventBus.addListener(this::onClientSetup);
        if (FMLEnvironment.getDist().isClient()) {
            eventBus.addListener(ClientHandler::setupScreenFactories);
            eventBus.register(ModBlockEntityRenderers.class);
            eventBus.register(KeyBinds.class);
        }
        eventBus.addListener(this::onRegisterCapabilities);
        eventBus.addListener(PacketHandler::register);
        NeoForge.EVENT_BUS.register((Object)new CommonEvents());
        NeoForge.EVENT_BUS.register((Object)FluidNetworkHandler.instance());
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        VehicleProperties.loadProperties();
        HeldVehicleDataHandler.register();
        ItemLookup.init();
        ModDataKeys.register();
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        ClientHandler.setup();
    }

    private void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModTileEntities.FLUID_MIXER.get(), (be, side) -> {
            BlockState state;
            if (side != null && (state = be.getBlockState()).getProperties().contains(RotatedObjectBlock.DIRECTION)) {
                Direction direction = state.getValue(RotatedObjectBlock.DIRECTION);
                if (side == direction.getCounterClockWise()) {
                    return new LegacyFluidTankResourceHandler(be.getBlazeTank());
                }
                if (side == direction) {
                    return new LegacyFluidTankResourceHandler(be.getEnderSapTank());
                }
                if (side == direction.getClockWise()) {
                    return new LegacyFluidTankResourceHandler(be.getFueliumTank());
                }
            }
            return null;
        });
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModTileEntities.FLUID_EXTRACTOR.get(), (be, side) -> new LegacyFluidTankResourceHandler(be.getFluidTank()));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModTileEntities.FUEL_DRUM.get(), (be, side) -> new LegacyFluidTankResourceHandler(be.getFluidTank()));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModTileEntities.INDUSTRIAL_FUEL_DRUM.get(), (be, side) -> new LegacyFluidTankResourceHandler(be.getFluidTank()));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModTileEntities.GAS_PUMP_TANK.get(), (be, side) -> new LegacyFluidTankResourceHandler(be.getFluidTank()));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModTileEntities.FLUID_MIXER.get(), (be, side) -> VanillaContainerWrapper.of(be));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModTileEntities.FLUID_EXTRACTOR.get(), (be, side) -> VanillaContainerWrapper.of(be));
    }
}

