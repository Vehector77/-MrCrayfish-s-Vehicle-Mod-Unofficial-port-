package com.mrcrayfish.vehicle.network;

import com.mrcrayfish.vehicle.fabric.IPayloadContext;
import com.mrcrayfish.vehicle.network.message.IMessage;
import com.mrcrayfish.vehicle.network.message.MessageAccelerating;
import com.mrcrayfish.vehicle.network.message.MessageAltitude;
import com.mrcrayfish.vehicle.network.message.MessageAttachChest;
import com.mrcrayfish.vehicle.network.message.MessageAttachTrailer;
import com.mrcrayfish.vehicle.network.message.MessageCraftVehicle;
import com.mrcrayfish.vehicle.network.message.MessageCycleSeats;
import com.mrcrayfish.vehicle.network.message.MessageDrift;
import com.mrcrayfish.vehicle.network.message.MessageEntityFluid;
import com.mrcrayfish.vehicle.network.message.MessageFlaps;
import com.mrcrayfish.vehicle.network.message.MessageFuelItem;
import com.mrcrayfish.vehicle.network.message.MessageFuelVehicle;
import com.mrcrayfish.vehicle.network.message.MessageHitchTrailer;
import com.mrcrayfish.vehicle.network.message.MessageHorn;
import com.mrcrayfish.vehicle.network.message.MessageInteractKey;
import com.mrcrayfish.vehicle.network.message.MessageOpenStorage;
import com.mrcrayfish.vehicle.network.message.MessagePickupVehicle;
import com.mrcrayfish.vehicle.network.message.MessagePower;
import com.mrcrayfish.vehicle.network.message.MessageSyncHeldVehicle;
import com.mrcrayfish.vehicle.network.message.MessageSyncInventory;
import com.mrcrayfish.vehicle.network.message.MessageSyncPlayerSeat;
import com.mrcrayfish.vehicle.network.message.MessageThrowVehicle;
import com.mrcrayfish.vehicle.network.message.MessageTravelProperties;
import com.mrcrayfish.vehicle.network.message.MessageTurnAngle;
import com.mrcrayfish.vehicle.network.message.MessageTurnDirection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class PacketHandler {
    private static final List<CustomPacketPayload.Type<? extends IMessage<?>>> CLIENT_TYPES = new ArrayList<>();

    public static void register() {
        register(MessageTurnDirection.TYPE, MessageTurnDirection.STREAM_CODEC);
        register(MessageTurnAngle.TYPE, MessageTurnAngle.STREAM_CODEC);
        register(MessageAccelerating.TYPE, MessageAccelerating.STREAM_CODEC);
        register(MessageDrift.TYPE, MessageDrift.STREAM_CODEC);
        register(MessageHorn.TYPE, MessageHorn.STREAM_CODEC);
        register(MessageThrowVehicle.TYPE, MessageThrowVehicle.STREAM_CODEC);
        register(MessagePickupVehicle.TYPE, MessagePickupVehicle.STREAM_CODEC);
        register(MessageFlaps.TYPE, MessageFlaps.STREAM_CODEC);
        register(MessageAttachChest.TYPE, MessageAttachChest.STREAM_CODEC);
        register(MessageAttachTrailer.TYPE, MessageAttachTrailer.STREAM_CODEC);
        register(MessageFuelVehicle.TYPE, MessageFuelVehicle.STREAM_CODEC);
        register(MessageFuelItem.TYPE, MessageFuelItem.STREAM_CODEC);
        register(MessageInteractKey.TYPE, MessageInteractKey.STREAM_CODEC);
        register(MessageAltitude.TYPE, MessageAltitude.STREAM_CODEC);
        register(MessageCraftVehicle.TYPE, MessageCraftVehicle.STREAM_CODEC);
        register(MessageHitchTrailer.TYPE, MessageHitchTrailer.STREAM_CODEC);
        register(MessageSyncInventory.TYPE, MessageSyncInventory.STREAM_CODEC);
        register(MessageOpenStorage.TYPE, MessageOpenStorage.STREAM_CODEC);
        register(MessageTravelProperties.TYPE, MessageTravelProperties.STREAM_CODEC);
        register(MessagePower.TYPE, MessagePower.STREAM_CODEC);
        register(MessageEntityFluid.TYPE, MessageEntityFluid.STREAM_CODEC);
        register(MessageSyncPlayerSeat.TYPE, MessageSyncPlayerSeat.STREAM_CODEC);
        register(MessageCycleSeats.TYPE, MessageCycleSeats.STREAM_CODEC);
        register(MessageSyncHeldVehicle.TYPE, MessageSyncHeldVehicle.STREAM_CODEC);
    }

    private static <T extends IMessage<T>> void register(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
        CLIENT_TYPES.add(type);
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        PayloadTypeRegistry.clientboundPlay().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> {
            IPayloadContext wrapped = new IPayloadContext() {
                @Override
                public Player player() {
                    return context.player();
                }

                @Override
                public void enqueueWork(Runnable runnable) {
                    context.server().execute(runnable);
                }
            };
            payload.handle(payload, wrapped);
        });
    }

    @Environment(EnvType.CLIENT)
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerClient() {
        for (CustomPacketPayload.Type type : CLIENT_TYPES) {
            ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> {
                IPayloadContext wrapped = new IPayloadContext() {
                    @Override
                    public Player player() {
                        return context.player();
                    }

                    @Override
                    public void enqueueWork(Runnable runnable) {
                        context.client().execute(runnable);
                    }
                };
                ((IMessage) payload).handle(payload, wrapped);
            });
        }
    }

    @Environment(EnvType.CLIENT)
    public static void sendToServer(CustomPacketPayload message) {
        ClientPlayNetworking.send(message);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload message) {
        ServerPlayNetworking.send(player, message);
    }

    public static void sendToTrackingEntity(Entity entity, CustomPacketPayload message) {
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            ServerPlayNetworking.send(player, message);
        }
    }
}
