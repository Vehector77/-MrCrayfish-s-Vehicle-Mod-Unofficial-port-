package com.mrcrayfish.vehicle.tileentity;

import com.mrcrayfish.vehicle.block.VehicleCrateBlock;
import com.mrcrayfish.vehicle.client.VehicleHelper;
import com.mrcrayfish.vehicle.common.VehicleRegistry;
import com.mrcrayfish.vehicle.entity.EngineTier;
import com.mrcrayfish.vehicle.entity.PoweredVehicleEntity;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.init.ModItems;
import com.mrcrayfish.vehicle.init.ModSounds;
import com.mrcrayfish.vehicle.init.ModTileEntities;
import com.mrcrayfish.vehicle.item.EngineItem;
import com.mrcrayfish.vehicle.tileentity.TileEntitySynced;
import com.mrcrayfish.vehicle.util.CommonUtils;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class VehicleCrateTileEntity
extends TileEntitySynced {
    private static final Random RAND = new Random();
    private Identifier entityId;
    private int color = VehicleEntity.DYE_TO_COLOR[0];
    private ItemStack engineStack = ItemStack.EMPTY;
    private ItemStack wheelStack = ItemStack.EMPTY;
    private boolean opened = false;
    private int timer;
    private UUID opener;
    @OnlyIn(value=Dist.CLIENT)
    private Entity entity;

    public VehicleCrateTileEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModTileEntities.VEHICLE_CRATE.get(), pos, state);
    }

    public void setEntityId(Identifier entityId) {
        this.entityId = entityId;
        this.setChanged();
    }

    public Identifier getEntityId() {
        return this.entityId;
    }

    public void setEngineStack(ItemStack stack) {
        this.engineStack = stack;
    }

    public void setWheelStack(ItemStack stack) {
        this.wheelStack = stack;
    }

    public void open(UUID opener) {
        if (this.entityId != null) {
            this.opened = true;
            this.opener = opener;
            this.syncToClient();
        }
    }

    public boolean isOpened() {
        return this.opened;
    }

    public int getTimer() {
        return this.timer;
    }

    @OnlyIn(value=Dist.CLIENT)
    public <E extends Entity> E getEntity() {
        return (E)this.entity;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, VehicleCrateTileEntity blockEntity) {
        if (blockEntity.opened) {
            blockEntity.timer += 5;
            if (blockEntity.level != null && blockEntity.level.isClientSide()) {
                if (blockEntity.entityId != null && blockEntity.entity == null) {
                    EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(blockEntity.entityId);
                    if (entityType != null) {
                        blockEntity.entity = entityType.create(blockEntity.level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                        if (blockEntity.entity != null) {
                            VehicleHelper.playSound(SoundEvents.ITEM_BREAK.value(), blockEntity.worldPosition, 1.0f, 0.5f);
                            List<SynchedEntityData.DataItem> entryList = Arrays.asList(blockEntity.entity.getEntityData().itemsById);
                            entryList.forEach(dataEntry -> blockEntity.entity.onSyncedDataUpdated(dataEntry.getAccessor()));
                            if (blockEntity.entity instanceof VehicleEntity) {
                                ((VehicleEntity)blockEntity.entity).setColor(blockEntity.color);
                            }
                            if (blockEntity.entity instanceof PoweredVehicleEntity) {
                                PoweredVehicleEntity entityPoweredVehicle = (PoweredVehicleEntity)blockEntity.entity;
                                if (blockEntity.engineStack != null) {
                                    entityPoweredVehicle.setEngineStack(blockEntity.engineStack);
                                }
                                if (!blockEntity.wheelStack.isEmpty()) {
                                    entityPoweredVehicle.setWheelStack(blockEntity.wheelStack);
                                }
                            }
                        } else {
                            blockEntity.entityId = null;
                        }
                    } else {
                        blockEntity.entityId = null;
                    }
                }
                if (blockEntity.timer == 90 || blockEntity.timer == 110 || blockEntity.timer == 130 || blockEntity.timer == 150) {
                    float pitch = (float)((double)0.9f + (double)0.2f * RAND.nextDouble());
                    VehicleHelper.playSound((SoundEvent)ModSounds.BLOCK_VEHICLE_CRATE_PANEL_LAND.get(), blockEntity.worldPosition, 1.0f, pitch);
                }
                if (blockEntity.timer == 150) {
                    VehicleHelper.playSound((SoundEvent)SoundEvents.GENERIC_EXPLODE.value(), blockEntity.worldPosition, 1.0f, 1.0f);
                    blockEntity.level.addParticle((ParticleOptions)ParticleTypes.EXPLOSION_EMITTER, false, false, (double)blockEntity.worldPosition.getX() + 0.5, (double)blockEntity.worldPosition.getY() + 0.5, (double)blockEntity.worldPosition.getZ() + 0.5, 0.0, 0.0, 0.0);
                }
            }
            if (!blockEntity.level.isClientSide() && blockEntity.timer > 250) {
                BlockState state1 = blockEntity.level.getBlockState(blockEntity.worldPosition);
                Direction facing = (Direction)state1.getValue((Property)VehicleCrateBlock.DIRECTION);
                EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(blockEntity.entityId);
                if (entityType != null) {
                    Entity entity = entityType.create(blockEntity.level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                    if (entity != null) {
                        if (entity instanceof VehicleEntity) {
                            ((VehicleEntity)entity).setColor(blockEntity.color);
                        }
                        if (blockEntity.opener != null && entity instanceof PoweredVehicleEntity) {
                            PoweredVehicleEntity poweredVehicle = (PoweredVehicleEntity)entity;
                            poweredVehicle.setOwner(blockEntity.opener);
                            if (!blockEntity.engineStack.isEmpty()) {
                                poweredVehicle.setEngineStack(blockEntity.engineStack);
                            }
                            if (!blockEntity.wheelStack.isEmpty()) {
                                poweredVehicle.setWheelStack(blockEntity.wheelStack);
                            }
                        }
                        entity.snapTo((double)blockEntity.worldPosition.getX() + 0.5, (double)blockEntity.worldPosition.getY(), (double)blockEntity.worldPosition.getZ() + 0.5, (float)facing.get2DDataValue() * 90.0f + 180.0f, 0.0f);
                        entity.setYHeadRot((float)facing.get2DDataValue() * 90.0f + 180.0f);
                        blockEntity.level.addFreshEntity(entity);
                    }
                    blockEntity.level.setBlockAndUpdate(blockEntity.worldPosition, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        String vehicleStr = input.getStringOr("Vehicle", "");
        if (!vehicleStr.isEmpty()) {
            this.entityId = Identifier.parse(vehicleStr);
        }
        this.color = input.getIntOr("Color", 0);
        this.engineStack = input.read("EngineStack", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (this.engineStack.isEmpty() && input.getBooleanOr("Creative", false) && this.entityId != null) {
            VehicleProperties properties = VehicleProperties.get(this.entityId);
            EngineItem engineItem = VehicleRegistry.getEngineItem(properties.getEngineType(), EngineTier.IRON);
            this.engineStack = engineItem != null ? new ItemStack(engineItem) : ItemStack.EMPTY;
        }
        this.wheelStack = input.read("WheelStack", ItemStack.CODEC).orElseGet(() -> new ItemStack(ModItems.STANDARD_WHEEL.get()));
        this.opener = input.read("Opener", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        this.opened = input.getBooleanOr("Opened", false);
    }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        if (this.entityId != null) {
            output.putString("Vehicle", this.entityId.toString());
        }
        if (this.opener != null) {
            output.store("Opener", net.minecraft.core.UUIDUtil.CODEC, this.opener);
        }
        if (!this.engineStack.isEmpty()) {
            output.store("EngineStack", ItemStack.CODEC, this.engineStack);
        }
        if (!this.wheelStack.isEmpty()) {
            output.store("WheelStack", ItemStack.CODEC, this.wheelStack);
        }
        output.putInt("Color", this.color);
        output.putBoolean("Opened", this.opened);
    }
}

