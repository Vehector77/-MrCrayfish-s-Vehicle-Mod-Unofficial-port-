package com.mrcrayfish.vehicle.client;

import com.mrcrayfish.vehicle.client.handler.CameraHandler;
import com.mrcrayfish.vehicle.client.handler.FuelingHandler;
import com.mrcrayfish.vehicle.client.handler.HeldVehicleHandler;
import com.mrcrayfish.vehicle.client.handler.InputHandler;
import com.mrcrayfish.vehicle.client.handler.OverlayHandler;
import com.mrcrayfish.vehicle.client.handler.SprayCanHandler;
import com.mrcrayfish.vehicle.client.init.KeyBinds;
import com.mrcrayfish.vehicle.client.init.ModBlockEntityRenderers;
import com.mrcrayfish.vehicle.client.init.ModEntityRenderers;
import com.mrcrayfish.vehicle.client.model.OpenModelLoader;
import com.mrcrayfish.vehicle.client.screen.EditVehicleScreen;
import com.mrcrayfish.vehicle.client.screen.FluidExtractorScreen;
import com.mrcrayfish.vehicle.client.screen.FluidMixerScreen;
import com.mrcrayfish.vehicle.client.screen.StorageScreen;
import com.mrcrayfish.vehicle.client.screen.WorkstationScreen;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.init.ModContainers;
import com.mrcrayfish.vehicle.init.ModFluidTypes;
import com.mrcrayfish.vehicle.network.PacketHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.MenuScreens;

public class ClientHandler implements ClientModInitializer {
    private static boolean controllableLoaded = false;

    public static boolean isControllableLoaded() {
        return controllableLoaded;
    }

    @Override
    public void onInitializeClient() {
        if (FabricLoader.getInstance().isModLoaded("controllable")) {
            controllableLoaded = true;
        }
        PacketHandler.registerClient();
        ModFluidTypes.registerClient();
        OpenModelLoader.register();
        ModEntityRenderers.register();
        ModBlockEntityRenderers.register();
        KeyBinds.register();
        setupScreenFactories();

        EntityRayTracer.instance().registerClientEvents();
        CameraHandler.register();
        FuelingHandler.register();
        HeldVehicleHandler.register();
        InputHandler.register();
        OverlayHandler.register();
        SprayCanHandler.register();
        ClientEvents.register();
        ClientRecipes.register();
    }

    public static void setupScreenFactories() {
        MenuScreens.register(ModContainers.FLUID_EXTRACTOR.get(), FluidExtractorScreen::new);
        MenuScreens.register(ModContainers.FLUID_MIXER.get(), FluidMixerScreen::new);
        MenuScreens.register(ModContainers.EDIT_VEHICLE.get(), EditVehicleScreen::new);
        MenuScreens.register(ModContainers.WORKSTATION.get(), WorkstationScreen::new);
        MenuScreens.register(ModContainers.STORAGE.get(), StorageScreen::new);
    }

    public static class PropertiesSupplier {
        private VehicleProperties properties;

        private PropertiesSupplier(VehicleProperties properties) {
            this.properties = properties;
        }

        public VehicleProperties get() {
            return this.properties;
        }

        private static PropertiesSupplier of(VehicleProperties properties) {
            return new PropertiesSupplier(properties);
        }
    }
}
