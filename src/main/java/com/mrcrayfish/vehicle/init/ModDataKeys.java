package com.mrcrayfish.vehicle.init;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import java.util.Optional;

public class ModDataKeys {
    public static final AttachmentType<Integer> TRAILER_ATTACHMENT = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("vehicle", "trailer"),
            builder -> builder.initializer(() -> -1).syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all())
    );
    public static final AttachmentType<Optional<BlockPos>> GAS_PUMP_ATTACHMENT = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("vehicle", "gas_pump"),
            builder -> builder.initializer(Optional::empty).syncWith(ByteBufCodecs.optional(BlockPos.STREAM_CODEC), AttachmentSyncPredicate.all())
    );

    public static final SyncedKey<Integer> TRAILER = new SyncedKey<>(TRAILER_ATTACHMENT);
    public static final SyncedKey<Optional<BlockPos>> GAS_PUMP = new SyncedKey<>(GAS_PUMP_ATTACHMENT);

    public static void register() {
    }

    public static class SyncedKey<T> {
        private final AttachmentType<T> attachmentType;

        public SyncedKey(AttachmentType<T> attachmentType) {
            this.attachmentType = attachmentType;
        }

        public T getValue(Entity holder) {
            return holder.getAttachedOrCreate(this.attachmentType);
        }

        public void setValue(Entity holder, T value) {
            holder.setAttached(this.attachmentType, value);
        }
    }
}
