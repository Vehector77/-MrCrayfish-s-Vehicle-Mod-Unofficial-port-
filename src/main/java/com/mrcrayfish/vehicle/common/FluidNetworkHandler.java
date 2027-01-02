package com.mrcrayfish.vehicle.common;

import com.mrcrayfish.vehicle.block.FluidPipeBlock;
import com.mrcrayfish.vehicle.tileentity.PipeTileEntity;
import com.mrcrayfish.vehicle.tileentity.PumpTileEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class FluidNetworkHandler {
    private static FluidNetworkHandler instance;
    private boolean dirty = false;
    private final Map<ResourceKey<Level>, Set<BlockPos>> pipeUpdateMap = new HashMap<>();

    public static FluidNetworkHandler instance() {
        if (instance == null) {
            instance = new FluidNetworkHandler();
        }
        return instance;
    }

    private FluidNetworkHandler() {
    }

    public static void register() {
        FluidNetworkHandler handler = instance();
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (!handler.dirty) {
                return;
            }
            Set<BlockPos> positions = handler.pipeUpdateMap.remove(level.dimension());
            if (positions != null) {
                positions.forEach(pos -> {
                    BlockEntity tileEntity = level.getBlockEntity(pos);
                    if (tileEntity instanceof PipeTileEntity pipeTileEntity) {
                        BlockState state = pipeTileEntity.getBlockState();
                        boolean disabled = pipeTileEntity.getPumps().isEmpty() || level.hasNeighborSignal(pos);
                        level.setBlock(pos, state.setValue(FluidPipeBlock.DISABLED, disabled), 10);
                    }
                });
            }
            if (handler.pipeUpdateMap.isEmpty()) {
                handler.dirty = false;
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> handler.dirty = false);
    }

    public void addPipeForUpdate(PipeTileEntity tileEntity) {
        if (!(tileEntity instanceof PumpTileEntity) && tileEntity.getLevel() != null) {
            this.dirty = true;
            this.pipeUpdateMap.computeIfAbsent(tileEntity.getLevel().dimension(), key -> new HashSet<>()).add(tileEntity.getBlockPos());
        }
    }
}
