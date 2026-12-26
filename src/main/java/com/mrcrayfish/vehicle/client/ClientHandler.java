package com.mrcrayfish.vehicle.client;

import com.mrcrayfish.vehicle.client.ClientEvents;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.client.handler.CameraHandler;
import com.mrcrayfish.vehicle.client.handler.ControllerHandler;
import com.mrcrayfish.vehicle.client.handler.FuelingHandler;
import com.mrcrayfish.vehicle.client.handler.HeldVehicleHandler;
import com.mrcrayfish.vehicle.client.handler.InputHandler;
import com.mrcrayfish.vehicle.client.handler.OverlayHandler;
import com.mrcrayfish.vehicle.client.handler.SprayCanHandler;
import com.mrcrayfish.vehicle.client.model.SpecialModels;
import com.mrcrayfish.vehicle.client.screen.EditVehicleScreen;
import com.mrcrayfish.vehicle.client.screen.FluidExtractorScreen;
import com.mrcrayfish.vehicle.client.screen.FluidMixerScreen;
import com.mrcrayfish.vehicle.client.screen.StorageScreen;
import com.mrcrayfish.vehicle.client.screen.WorkstationScreen;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.init.ModContainers;
import com.mrcrayfish.vehicle.init.ModDataComponents;
import com.mrcrayfish.vehicle.init.ModFluids;
import com.mrcrayfish.vehicle.item.PartItem;
import com.mrcrayfish.vehicle.item.SprayCanItem;
import com.mrcrayfish.vehicle.util.FluidUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

public class ClientHandler {
    private static boolean controllableLoaded = false;

    public static boolean isControllableLoaded() {
        return controllableLoaded;
    }

    public static void setup() {
        if (ModList.get().isLoaded("controllable")) {
            controllableLoaded = true;
        }
        NeoForge.EVENT_BUS.register((Object)EntityRayTracer.instance());
        NeoForge.EVENT_BUS.register((Object)new CameraHandler());
        NeoForge.EVENT_BUS.register((Object)new FuelingHandler());
        NeoForge.EVENT_BUS.register((Object)new HeldVehicleHandler());
        NeoForge.EVENT_BUS.register((Object)new InputHandler());
        NeoForge.EVENT_BUS.register((Object)new OverlayHandler());
        NeoForge.EVENT_BUS.register((Object)new SprayCanHandler());
        NeoForge.EVENT_BUS.register((Object)new ClientEvents());
        NeoForge.EVENT_BUS.register((Object)new ClientRecipes());
        ClientHandler.setupCustomBlockModels();
    }

    private static void setupCustomBlockModels() {
    }

    public static void setupScreenFactories(RegisterMenuScreensEvent event) {
        event.register((MenuType)ModContainers.FLUID_EXTRACTOR.get(), FluidExtractorScreen::new);
        event.register((MenuType)ModContainers.FLUID_MIXER.get(), FluidMixerScreen::new);
        event.register((MenuType)ModContainers.EDIT_VEHICLE.get(), EditVehicleScreen::new);
        event.register((MenuType)ModContainers.WORKSTATION.get(), WorkstationScreen::new);
        event.register((MenuType)ModContainers.STORAGE.get(), StorageScreen::new);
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

