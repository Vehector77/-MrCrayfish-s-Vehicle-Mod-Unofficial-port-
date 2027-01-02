package com.mrcrayfish.vehicle.tileentity;

import com.mrcrayfish.vehicle.init.ModTileEntities;
import com.mrcrayfish.vehicle.tileentity.TileEntitySynced;
import com.mrcrayfish.vehicle.util.TileEntityUtil;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class PipeTileEntity
extends TileEntitySynced {
    protected Set<BlockPos> pumps = new HashSet<BlockPos>();
    protected boolean[] disabledConnections = new boolean[Direction.values().length];

    public PipeTileEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModTileEntities.FLUID_PIPE.get(), pos, state);
    }

    public PipeTileEntity(BlockEntityType<?> tileEntityType, BlockPos pos, BlockState state) {
        super(tileEntityType, pos, state);
    }

    public void addPump(BlockPos pos) {
        this.pumps.add(pos);
    }

    public void removePump(BlockPos pos) {
        this.pumps.remove(pos);
    }

    public Set<BlockPos> getPumps() {
        return this.pumps;
    }

    public boolean[] getDisabledConnections() {
        return this.disabledConnections;
    }

    public void setConnectionState(Direction direction, boolean state) {
        this.disabledConnections[direction.get3DDataValue()] = state;
        this.syncDisabledConnections();
    }

    public boolean isConnectionDisabled(Direction direction) {
        return this.disabledConnections[direction.get3DDataValue()];
    }

    public void syncDisabledConnections() {
        if (this.level != null && !this.level.isClientSide()) {
            net.minecraft.world.level.storage.TagValueOutput out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, this.level.registryAccess());
            this.saveAdditional(out);
            TileEntityUtil.sendUpdatePacket(this, out.buildResult());
        }
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        input.read("DisabledConnections", com.mojang.serialization.Codec.BYTE_BUFFER).ifPresent(buf -> {
            byte[] connections = new byte[buf.remaining()];
            buf.get(connections);
            for (int i = 0; i < connections.length && i < this.disabledConnections.length; ++i) {
                this.disabledConnections[i] = connections[i] == 1;
            }
        });
    }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        byte[] connections = new byte[this.disabledConnections.length];
        for (int i = 0; i < connections.length; ++i) {
            connections[i] = (byte)(this.disabledConnections[i] ? 1 : 0);
        }
        output.store("DisabledConnections", com.mojang.serialization.Codec.BYTE_BUFFER, java.nio.ByteBuffer.wrap(connections));
    }
}

