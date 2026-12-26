package com.mrcrayfish.vehicle.init;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModDataKeys {
    private static final DeferredRegister<AttachmentType<?>> REGISTER = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "vehicle");
    public static final Supplier<AttachmentType<Integer>> TRAILER_ATTACHMENT = REGISTER.register("trailer", () -> AttachmentType.builder(() -> -1).sync(ByteBufCodecs.VAR_INT).build());
    public static final Supplier<AttachmentType<Optional<BlockPos>>> GAS_PUMP_ATTACHMENT = REGISTER.register("gas_pump", () -> AttachmentType.builder(Optional::<BlockPos>empty).sync(ByteBufCodecs.optional(BlockPos.STREAM_CODEC)).build());

    public static final SyncedKey<Integer> TRAILER = new SyncedKey<>(TRAILER_ATTACHMENT);
    public static final SyncedKey<Optional<BlockPos>> GAS_PUMP = new SyncedKey<>(GAS_PUMP_ATTACHMENT);

    public static void registerBus(IEventBus modBus) {
        REGISTER.register(modBus);
    }

    public static void register() {
    }

    public static class SyncedKey<T> {
        private final Supplier<AttachmentType<T>> attachmentType;

        public SyncedKey(Supplier<AttachmentType<T>> attachmentType) {
            this.attachmentType = attachmentType;
        }

        public T getValue(Entity holder) {
            return holder.getData(this.attachmentType);
        }

        public void setValue(Entity holder, T value) {
            holder.setData(this.attachmentType, value);
        }
    }
}
