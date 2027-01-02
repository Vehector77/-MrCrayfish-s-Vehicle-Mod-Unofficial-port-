package com.mrcrayfish.vehicle.common.entity;

import com.mojang.serialization.Codec;
import com.mrcrayfish.vehicle.VehicleMod;
import com.mrcrayfish.vehicle.network.PacketHandler;
import com.mrcrayfish.vehicle.network.message.MessageSyncHeldVehicle;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class HeldVehicleDataHandler {
    public static final AttachmentType<HeldVehicle> HELD_VEHICLE = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("vehicle", "held_vehicle"),
            builder -> builder.initializer(HeldVehicle::new).persistent(HeldVehicle.CODEC)
    );

    public static void register() {
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            if (!alive) {
                return;
            }
            CompoundTag vehicleTag = getHeldVehicle(oldPlayer);
            if (!vehicleTag.isEmpty()) {
                setHeldVehicle(newPlayer, vehicleTag);
            }
        });
        EntityTrackingEvents.START_TRACKING.register((trackedEntity, player) -> {
            if (trackedEntity instanceof Player trackedPlayer) {
                CompoundTag vehicleTag = getHeldVehicle(trackedPlayer);
                PacketHandler.sendToPlayer(player, new MessageSyncHeldVehicle(trackedPlayer.getId(), vehicleTag));
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            CompoundTag vehicleTag = getHeldVehicle(player);
            PacketHandler.sendToPlayer(player, new MessageSyncHeldVehicle(player.getId(), vehicleTag));
        });
    }

    public static boolean isHoldingVehicle(Player player) {
        return !player.getAttachedOrCreate(HELD_VEHICLE).getVehicleTag().isEmpty();
    }

    public static CompoundTag getHeldVehicle(Player player) {
        return player.getAttachedOrCreate(HELD_VEHICLE).getVehicleTag();
    }

    public static void setHeldVehicle(Player player, CompoundTag vehicleTag) {
        player.getAttachedOrCreate(HELD_VEHICLE).setVehicleTag(vehicleTag);
        if (!player.level().isClientSide()) {
            VehicleMod.LOGGER.debug("[HeldVehicle] setHeldVehicle server-side for player {} -> tagEmpty={}", player.getUUID(), vehicleTag == null || vehicleTag.isEmpty());
            if (player instanceof ServerPlayer serverPlayer) {
                PacketHandler.sendToPlayer(serverPlayer, new MessageSyncHeldVehicle(player.getId(), vehicleTag));
                PacketHandler.sendToTrackingEntity(player, new MessageSyncHeldVehicle(player.getId(), vehicleTag));
            }
        }
    }

    public static class HeldVehicle {
        public static final Codec<HeldVehicle> CODEC = CompoundTag.CODEC.fieldOf("Vehicle").xmap(tag -> {
            HeldVehicle hv = new HeldVehicle();
            hv.setVehicleTag(tag);
            return hv;
        }, HeldVehicle::getVehicleTag).codec();

        private CompoundTag compound = new CompoundTag();

        public void setVehicleTag(CompoundTag tagCompound) {
            this.compound = tagCompound;
        }

        public CompoundTag getVehicleTag() {
            return this.compound;
        }
    }
}
