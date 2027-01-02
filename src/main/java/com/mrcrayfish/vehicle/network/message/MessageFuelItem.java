package com.mrcrayfish.vehicle.network.message;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.init.ModDataKeys;
import com.mrcrayfish.vehicle.network.message.IMessage;
import com.mrcrayfish.vehicle.tileentity.GasPumpTankTileEntity;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.mrcrayfish.vehicle.fabric.fluid.FluidStack;
import com.mrcrayfish.vehicle.fabric.fluid.IFluidHandler;
import com.mrcrayfish.vehicle.fabric.fluid.FluidTank;
import com.mrcrayfish.vehicle.fabric.IPayloadContext;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public class MessageFuelItem
implements IMessage<MessageFuelItem> {
    public static final CustomPacketPayload.Type<MessageFuelItem> TYPE = new CustomPacketPayload.Type(Identifier.fromNamespaceAndPath((String)"vehicle", (String)"fuel_item"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageFuelItem> STREAM_CODEC = StreamCodec.ofMember((msg, buf) -> msg.encode((MessageFuelItem)msg, (RegistryFriendlyByteBuf)buf), buf -> new MessageFuelItem().decode((RegistryFriendlyByteBuf)buf));
    private InteractionHand hand;

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public MessageFuelItem() {
    }

    public MessageFuelItem(InteractionHand hand) {
        this.hand = hand;
    }

    @Override
    public void encode(MessageFuelItem message, RegistryFriendlyByteBuf buffer) {
        buffer.writeEnum((Enum)message.hand);
    }

    @Override
    public MessageFuelItem decode(RegistryFriendlyByteBuf buffer) {
        return new MessageFuelItem((InteractionHand)buffer.readEnum(InteractionHand.class));
    }

    @Override
    public void handle(MessageFuelItem message, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer)context.player();
            if (player != null) {
                int simulateDrain;
                Optional pumpPosOpt = (Optional)ModDataKeys.GAS_PUMP.getValue(player);
                if (!pumpPosOpt.isPresent()) {
                    return;
                }
                BlockPos pumpPos = (BlockPos)pumpPosOpt.get();
                BlockEntity tile = player.level().getBlockEntity(pumpPos.below());
                if (!(tile instanceof GasPumpTankTileEntity)) {
                    return;
                }
                GasPumpTankTileEntity gasPumpTank = (GasPumpTankTileEntity)tile;
                FluidTank tank = gasPumpTank.getFluidTank();
                FluidStack stack = tank.getFluid();
                if (stack.isEmpty()) {
                    return;
                }
                if (!((List)Config.SERVER.validFuels.get()).contains(BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString())) {
                    return;
                }
                ItemStack held = player.getItemInHand(message.hand);
                int fillRate = (Integer)Config.SERVER.jerryCanFillRate.get();
                if (held.getItem() instanceof com.mrcrayfish.vehicle.item.JerryCanItem jerryCan) {
                    int canFill = jerryCan.getCapacity() - jerryCan.getCurrentFuel(held);
                    int transfer = Math.min(canFill, Math.min(fillRate, simulateDrain = tank.drain(fillRate, IFluidHandler.FluidAction.SIMULATE).getAmount()));
                    if (transfer <= 0) {
                        return;
                    }
                    FluidStack drained = tank.drain(transfer, IFluidHandler.FluidAction.EXECUTE);
                    if (!drained.isEmpty()) {
                        jerryCan.fillFuel(held, drained);
                    }
                    return;
                }
                Storage<FluidVariant> itemHandler = ContainerItemContext.ofPlayerHand(player, message.hand).find(FluidStorage.ITEM);
                if (itemHandler == null) {
                    return;
                }
                try (Transaction tx = Transaction.openOuter()) {
                    int sim = tank.drain(fillRate, IFluidHandler.FluidAction.SIMULATE).getAmount();
                    if (sim > 0) {
                        long insertedDroplets = itemHandler.insert(stack.toVariant(), (long) sim * FluidTank.DROPLETS_PER_MB, tx);
                        int inserted = (int) (insertedDroplets / FluidTank.DROPLETS_PER_MB);
                        if (inserted > 0) {
                            tx.commit();
                            tank.drain(inserted, IFluidHandler.FluidAction.EXECUTE);
                        }
                    }
                }
            }
        });
    }
}

