package com.mrcrayfish.vehicle.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.vehicle.block.FluidPumpBlock;
import com.mrcrayfish.vehicle.init.ModBlocks;
import com.mrcrayfish.vehicle.init.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ClientEvents {
    public static void register() {
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outlineState) -> {
            HitResult hitResult = Minecraft.getInstance().hitResult;
            if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
                return true;
            }
            BlockHitResult target = (BlockHitResult) hitResult;
            BlockPos pos = target.getBlockPos();
            Player player = Minecraft.getInstance().player;
            if (player == null) {
                return true;
            }
            Level world = player.level();
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() == ModBlocks.FLUID_PUMP.get() && player.getMainHandItem().getItem() == ModItems.WRENCH.get()) {
                FluidPumpBlock fluidPumpBlock = (FluidPumpBlock) state.getBlock();
                if (fluidPumpBlock.isLookingAtHousing(state, target.getLocation().add(-pos.getX(), -pos.getY(), -pos.getZ()))) {
                    VoxelShape baseShape = FluidPumpBlock.PUMP_BOX[state.getValue(FluidPumpBlock.DIRECTION).getOpposite().get3DDataValue()];
                    VoxelShape pipeShape = fluidPumpBlock.getPipeShape(state, world, pos);
                    PoseStack ps = context.poseStack();
                    if (ps != null && context.submitNodeCollector() != null) {
                        Vec3 position = context.levelState().cameraRenderState.pos;
                        ps.pushPose();
                        ps.translate(pos.getX() - position.x, pos.getY() - position.y, pos.getZ() - position.z);
                        context.submitNodeCollector().submitCustomGeometry(ps, net.minecraft.client.renderer.rendertype.RenderTypes.lines(), (pose, builder) -> {
                            PoseStack inner = new PoseStack();
                            inner.last().set(pose);
                            EntityRayTracer.renderShape(inner, builder, baseShape, 0.0f, 1.0f, 0.0f, 1.0f);
                            EntityRayTracer.renderShape(inner, builder, pipeShape, 0.0f, 0.0f, 0.0f, 0.4f);
                        });
                        ps.popPose();
                    }
                    return false;
                }
            }
            return true;
        });
    }
}
