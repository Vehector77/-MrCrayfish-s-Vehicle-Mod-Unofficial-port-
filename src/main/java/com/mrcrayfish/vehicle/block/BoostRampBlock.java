package com.mrcrayfish.vehicle.block;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.vehicle.block.RotatedObjectBlock;
import com.mrcrayfish.vehicle.entity.PoweredVehicleEntity;
import com.mrcrayfish.vehicle.init.ModSounds;
import com.mrcrayfish.vehicle.tileentity.BoostTileEntity;
import com.mrcrayfish.vehicle.util.StateHelper;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;

public class BoostRampBlock
extends RotatedObjectBlock {
    public static final BooleanProperty STACKED = BooleanProperty.create((String)"stacked");
    public static final BooleanProperty LEFT = BooleanProperty.create((String)"left");
    public static final BooleanProperty RIGHT = BooleanProperty.create((String)"right");

    public MapCodec<? extends BoostRampBlock> codec() {
        return MapCodec.unit(this);
    }

    public BoostRampBlock() {
        super(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", "boost_ramp"))).mapColor(MapColor.STONE).strength(1.0f));
        this.registerDefaultState(this.getStateDefinition().any().setValue(DIRECTION, Direction.NORTH).setValue(STACKED, Boolean.valueOf(false)).setValue(LEFT, Boolean.valueOf(false)).setValue(RIGHT, Boolean.valueOf(false)));
    }

    private static final net.minecraft.world.phys.shapes.VoxelShape[] RAMP_SHAPES = new net.minecraft.world.phys.shapes.VoxelShape[4];
    private static final net.minecraft.world.phys.shapes.VoxelShape[] RAMP_STACKED_SHAPES = new net.minecraft.world.phys.shapes.VoxelShape[4];

    private static net.minecraft.world.phys.shapes.VoxelShape buildRampShape(Direction dir, boolean stacked) {
        net.minecraft.world.phys.shapes.VoxelShape shape = net.minecraft.world.phys.shapes.Shapes.empty();
        int baseY = stacked ? 8 : 0;
        for (int i = 0; i < 8; i++) {
            net.minecraft.world.phys.AABB box = new com.mrcrayfish.vehicle.util.Bounds(i * 2, baseY, 0, 16, baseY + i + 1, 16).getRotation(dir);
            shape = net.minecraft.world.phys.shapes.Shapes.or(shape, net.minecraft.world.phys.shapes.Shapes.create(box));
        }
        return shape;
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter world, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        Direction dir = state.getValue(DIRECTION);
        int idx = dir.get2DDataValue();
        if (state.getValue(STACKED)) {
            if (RAMP_STACKED_SHAPES[idx] == null) RAMP_STACKED_SHAPES[idx] = buildRampShape(dir, true);
            return RAMP_STACKED_SHAPES[idx];
        } else {
            if (RAMP_SHAPES[idx] == null) RAMP_SHAPES[idx] = buildRampShape(dir, false);
            return RAMP_SHAPES[idx];
        }
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter world, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return this.getShape(state, world, pos, context);
    }

    private static final net.minecraft.world.phys.shapes.VoxelShape INSIDE_SHAPE = net.minecraft.world.phys.shapes.Shapes.box(0.0, 0.0, 0.0, 1.0, 1.1, 1.0);

    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getEntityInsideCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, Entity entity) {
        return INSIDE_SHAPE;
    }

    @Override
    protected void entityInside(BlockState state, Level world, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        this.entityInside(state, world, pos, entity);
    }

    public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
        Direction facing;
        if (entity instanceof PoweredVehicleEntity && entity.getControllingPassenger() != null && (facing = (Direction)state.getValue((Property)DIRECTION)) == entity.getDirection()) {
            PoweredVehicleEntity poweredVehicle;
            float speedMultiplier = 0.0f;
            BlockEntity tileEntity = world.getBlockEntity(pos);
            if (tileEntity instanceof BoostTileEntity) {
                speedMultiplier = ((BoostTileEntity)tileEntity).getSpeedMultiplier();
            }
            if (!(poweredVehicle = (PoweredVehicleEntity)entity).isBoosting()) {
                world.playSound(null, pos, (SoundEvent)ModSounds.BLOCK_BOOST_PAD_BOOST.get(), SoundSource.BLOCKS, 2.0f, 0.5f);
            }
            poweredVehicle.setBoosting(true);
            poweredVehicle.setLaunching(2);
            poweredVehicle.currentSpeed = poweredVehicle.getActualMaxSpeed();
            poweredVehicle.speedMultiplier = speedMultiplier;
            Vec3 motion = poweredVehicle.getDeltaMovement();
            poweredVehicle.setDeltaMovement(new Vec3(motion.x, (double)poweredVehicle.currentSpeed * 0.5 / 20.0 + 0.1, motion.z));
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader world, net.minecraft.world.level.ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighbourPos, BlockState neighbourState, net.minecraft.util.RandomSource random) {
        return world instanceof LevelAccessor la ? this.getRampState(state, la, pos, (Direction)state.getValue((Property)DIRECTION)) : state;
    }

    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor world, BlockPos pos, BlockPos neighbourPos) {
        return this.getRampState(state, world, pos, (Direction)state.getValue((Property)DIRECTION));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.getRampState(super.getStateForPlacement(context), (LevelAccessor)context.getLevel(), context.getClickedPos(), context.getHorizontalDirection());
    }

    private BlockState getRampState(BlockState state, LevelAccessor world, BlockPos pos, Direction facing) {
        state = (BlockState)state.setValue(LEFT, Boolean.valueOf(false));
        state = (BlockState)state.setValue(RIGHT, Boolean.valueOf(false));
        if (StateHelper.getBlock((LevelReader)world, pos, facing, StateHelper.RelativeDirection.LEFT) == this && StateHelper.getRotation((LevelReader)world, pos, facing, StateHelper.RelativeDirection.LEFT) == StateHelper.RelativeDirection.DOWN) {
            state = (BlockState)state.setValue(RIGHT, Boolean.valueOf(true));
        }
        if (StateHelper.getBlock((LevelReader)world, pos, facing, StateHelper.RelativeDirection.RIGHT) == this && StateHelper.getRotation((LevelReader)world, pos, facing, StateHelper.RelativeDirection.RIGHT) == StateHelper.RelativeDirection.DOWN) {
            state = (BlockState)state.setValue(LEFT, Boolean.valueOf(true));
        }
        return state;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(new Property[]{STACKED});
        builder.add(new Property[]{LEFT});
        builder.add(new Property[]{RIGHT});
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BoostTileEntity(pos, state, 1.0f);
    }
}

