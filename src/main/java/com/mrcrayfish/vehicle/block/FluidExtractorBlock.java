package com.mrcrayfish.vehicle.block;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.vehicle.block.RotatedObjectBlock;
import com.mrcrayfish.vehicle.init.ModTileEntities;
import com.mrcrayfish.vehicle.tileentity.FluidExtractorTileEntity;
import com.mrcrayfish.vehicle.util.TileEntityUtil;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

public class FluidExtractorBlock
extends RotatedObjectBlock {
    public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;

    public MapCodec<? extends FluidExtractorBlock> codec() {
        return MapCodec.unit(this);
    }

    public FluidExtractorBlock() {
        super(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "fluid_extractor"))).mapColor(MapColor.METAL).pushReaction(PushReaction.BLOCK).strength(1.0f).noOcclusion());
        this.registerDefaultState((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH).setValue(ENABLED, Boolean.valueOf(false)));
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player playerEntity, BlockHitResult result) {
        if (!world.isClientSide()) {
            ItemStack stack = playerEntity.getItemInHand(InteractionHand.MAIN_HAND);
            if (stack.getItem() == Items.BUCKET) {
                net.neoforged.neoforge.transfer.fluid.FluidUtil.interactWithFluidHandler(playerEntity, InteractionHand.MAIN_HAND, world, pos, result.getDirection(), null);
                return InteractionResult.SUCCESS;
            }
            BlockEntity tileEntity = world.getBlockEntity(pos);
            if (tileEntity instanceof FluidExtractorTileEntity) {
                TileEntityUtil.sendUpdatePacket(tileEntity, (ServerPlayer)playerEntity);
                ((ServerPlayer)playerEntity).openMenu((MenuProvider)tileEntity, pos);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel worldIn, BlockPos pos, boolean isMoving) {
        Containers.updateNeighboursAfterDestroy(state, worldIn, pos);
        super.affectNeighborsAfterRemoval(state, worldIn, pos, isMoving);
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidExtractorTileEntity(pos, state);
    }

    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : FluidExtractorBlock.createTickerHelper(type, (BlockEntityType)((BlockEntityType)ModTileEntities.FLUID_EXTRACTOR.get()), FluidExtractorTileEntity::serverTick);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(new Property[]{ENABLED});
    }
}

