package com.mrcrayfish.vehicle.client.render.tileentity;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SimpleBlockEntityRenderState<T extends BlockEntity> extends BlockEntityRenderState {
    public T blockEntity;
    public float partialTicks;
}
