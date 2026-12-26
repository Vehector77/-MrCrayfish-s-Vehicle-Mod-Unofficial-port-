package com.mrcrayfish.vehicle.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mrcrayfish.vehicle.block.FluidPumpBlock;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.init.ModBlocks;
import com.mrcrayfish.vehicle.init.ModItems;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

public class ClientEvents {
    @SubscribeEvent
    public void renderCustomBlockHighlights(ExtractBlockOutlineRenderStateEvent event) {
        FluidPumpBlock fluidPumpBlock;
        BlockPos pos = event.getBlockPos();
        BlockHitResult target = event.getHitResult();
        Entity entity = event.getCamera().entity();
        if (!(entity instanceof Player player)) {
            return;
        }
        Level world = player.level();
        BlockState state = event.getBlockState();
        if (state.getBlock() == ModBlocks.FLUID_PUMP.get() && player.getMainHandItem().getItem() == ModItems.WRENCH.get() && (fluidPumpBlock = (FluidPumpBlock)state.getBlock()).isLookingAtHousing(state, target.getLocation().add((double)(-pos.getX()), (double)(-pos.getY()), (double)(-pos.getZ())))) {
            event.setCanceled(true);
            VoxelShape baseShape = FluidPumpBlock.PUMP_BOX[((Direction)state.getValue((Property)FluidPumpBlock.DIRECTION)).getOpposite().get3DDataValue()];
            VoxelShape pipeShape = fluidPumpBlock.getPipeShape(state, (BlockGetter)world, pos);
            event.addCustomRenderer((renderState, bufferSource, poseStack, levelState) -> {
                bufferSource.submitCustomGeometry(poseStack, net.minecraft.client.renderer.rendertype.RenderTypes.lines(), (pose, builder) -> {
                    PoseStack ps = new PoseStack();
                    ps.last().set(pose);
                    Vec3 position = event.getCamera().position();
                    ps.translate(-position.x, -position.y, -position.z);
                    ps.translate((float)pos.getX(), (float)pos.getY(), (float)pos.getZ());
                    EntityRayTracer.renderShape(ps, builder, baseShape, 0.0f, 1.0f, 0.0f, 1.0f);
                    EntityRayTracer.renderShape(ps, builder, pipeShape, 0.0f, 0.0f, 0.0f, 0.4f);
                });
                return true;
            });
        }
    }

    private void boxRenderGlStart() {
    }

    private void boxRenderGlEnd() {
    }
}

