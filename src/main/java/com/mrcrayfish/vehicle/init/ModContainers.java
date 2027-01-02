package com.mrcrayfish.vehicle.init;

import com.mrcrayfish.vehicle.common.inventory.IStorage;
import com.mrcrayfish.vehicle.entity.PoweredVehicleEntity;
import com.mrcrayfish.vehicle.fabric.DeferredHolder;
import com.mrcrayfish.vehicle.fabric.DeferredRegister;
import com.mrcrayfish.vehicle.inventory.container.EditVehicleContainer;
import com.mrcrayfish.vehicle.inventory.container.FluidExtractorContainer;
import com.mrcrayfish.vehicle.inventory.container.FluidMixerContainer;
import com.mrcrayfish.vehicle.inventory.container.StorageContainer;
import com.mrcrayfish.vehicle.inventory.container.WorkstationContainer;
import com.mrcrayfish.vehicle.tileentity.FluidExtractorTileEntity;
import com.mrcrayfish.vehicle.tileentity.FluidMixerTileEntity;
import com.mrcrayfish.vehicle.tileentity.WorkstationTileEntity;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class ModContainers {
    public static final DeferredRegister<MenuType<?>> REGISTER = DeferredRegister.create(BuiltInRegistries.MENU, "vehicle");

    public static final DeferredHolder<MenuType<?>, MenuType<FluidExtractorContainer>> FLUID_EXTRACTOR = register("fluid_extractor", (windowId, playerInventory, pos) -> {
        FluidExtractorTileEntity fluidExtractor = (FluidExtractorTileEntity) playerInventory.player.level().getBlockEntity(pos);
        return new FluidExtractorContainer(windowId, playerInventory, fluidExtractor);
    }, BlockPos.STREAM_CODEC);

    public static final DeferredHolder<MenuType<?>, MenuType<FluidMixerContainer>> FLUID_MIXER = register("fluid_mixer", (windowId, playerInventory, pos) -> {
        FluidMixerTileEntity fluidMixer = (FluidMixerTileEntity) playerInventory.player.level().getBlockEntity(pos);
        return new FluidMixerContainer(windowId, playerInventory, fluidMixer);
    }, BlockPos.STREAM_CODEC);

    public static final DeferredHolder<MenuType<?>, MenuType<EditVehicleContainer>> EDIT_VEHICLE = register("edit_vehicle", (windowId, playerInventory, entityId) -> {
        PoweredVehicleEntity entity = (PoweredVehicleEntity) playerInventory.player.level().getEntity(entityId);
        return new EditVehicleContainer(windowId, entity.getVehicleInventory(), entity, playerInventory.player, playerInventory);
    }, ByteBufCodecs.VAR_INT);

    public static final DeferredHolder<MenuType<?>, MenuType<WorkstationContainer>> WORKSTATION = register("workstation", (windowId, playerInventory, pos) -> {
        WorkstationTileEntity workstation = (WorkstationTileEntity) playerInventory.player.level().getBlockEntity(pos);
        return new WorkstationContainer(windowId, playerInventory, workstation);
    }, BlockPos.STREAM_CODEC);

    public static final DeferredHolder<MenuType<?>, MenuType<StorageContainer>> STORAGE = register("storage", (windowId, playerInventory, entityId) -> {
        IStorage storage = (IStorage) playerInventory.player.level().getEntity(entityId);
        return new StorageContainer(windowId, playerInventory, storage, playerInventory.player);
    }, ByteBufCodecs.VAR_INT);

    private static <T extends AbstractContainerMenu, D> DeferredHolder<MenuType<?>, MenuType<T>> register(String id, ExtendedMenuType.ExtendedFactory<T, D> factory, StreamCodec<? super RegistryFriendlyByteBuf, D> codec) {
        return REGISTER.register(id, () -> new ExtendedMenuType<>(factory, codec));
    }
}
