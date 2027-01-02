package com.mrcrayfish.vehicle.tileentity;

import com.mrcrayfish.vehicle.init.ModTileEntities;
import com.mrcrayfish.vehicle.tileentity.TileEntitySynced;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class BoostTileEntity
extends TileEntitySynced {
    private float speedMultiplier;

    public BoostTileEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModTileEntities.BOOST.get(), pos, state);
    }

    public BoostTileEntity(BlockPos pos, BlockState state, float defaultSpeedMultiplier) {
        super((BlockEntityType)ModTileEntities.BOOST.get(), pos, state);
        this.speedMultiplier = defaultSpeedMultiplier;
    }

    public float getSpeedMultiplier() {
        return this.speedMultiplier;
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        this.speedMultiplier = input.getFloatOr("SpeedMultiplier", this.speedMultiplier);
    }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        output.putFloat("SpeedMultiplier", this.speedMultiplier);
    }
}

