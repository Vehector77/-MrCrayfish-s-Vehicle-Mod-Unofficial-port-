package com.mrcrayfish.vehicle.common;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.common.entity.HeldVehicleDataHandler;
import com.mrcrayfish.vehicle.entity.EntityJack;
import com.mrcrayfish.vehicle.entity.TrailerEntity;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.init.ModBlocks;
import com.mrcrayfish.vehicle.init.ModDataKeys;
import com.mrcrayfish.vehicle.init.ModSounds;
import com.mrcrayfish.vehicle.item.FluidPipeItem;
import com.mrcrayfish.vehicle.tileentity.GasPumpTileEntity;
import com.mrcrayfish.vehicle.tileentity.JackTileEntity;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;

public class CommonEvents {
    private static final Map<UUID, Integer> crouchTicks = new WeakHashMap<>();

    public static void register() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (pickUpVehicle(world, player, hand, entity)) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (hand == InteractionHand.OFF_HAND) {
                if (HeldVehicleDataHandler.isHoldingVehicle(player)) {
                    return InteractionResult.FAIL;
                }
                return InteractionResult.PASS;
            }
            BlockPos pos = hitResult.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() != ModBlocks.GAS_PUMP.get() && ModDataKeys.GAS_PUMP.getValue(player).isPresent()) {
                return InteractionResult.FAIL;
            }
            ItemStack held = player.getItemInHand(hand);
            if (held.getItem() instanceof FluidPipeItem && world.getBlockEntity(pos) != null && FluidStorage.SIDED.find(world, pos, hitResult.getDirection()) != null) {
                return held.useOn(new UseOnContext(player, hand, hitResult));
            }

            if (!world.isClientSide()) {
                int pulledTrailerId = ModDataKeys.TRAILER.getValue(player);
                if (pulledTrailerId != -1 && !HeldVehicleDataHandler.isHoldingVehicle(player) && hitResult.getDirection() == Direction.UP) {
                    Entity entity = world.getEntity(pulledTrailerId);
                    if (entity instanceof TrailerEntity trailer && trailer.getPullingEntity() == player) {
                        HitResult result = player.pick(10.0, 0.0f, false);
                        Vec3 clickedVec = result.getLocation();
                        if (clickedVec != null) {
                            float rotation = (player.getYHeadRot() + 90.0f) % 360.0f;
                            trailer.snapTo(clickedVec.x, clickedVec.y, clickedVec.z, rotation, trailer.getXRot());
                        }
                        trailer.resetPullingOrMaybeTrailer();
                        ModDataKeys.TRAILER.setValue(player, -1);
                        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0f, 1.0f);
                        return InteractionResult.SUCCESS;
                    }
                }
                if (HeldVehicleDataHandler.isHoldingVehicle(player)) {
                    if (hitResult.getDirection() == Direction.UP) {
                        BlockEntity tileEntity = world.getBlockEntity(pos);
                        if (tileEntity instanceof JackTileEntity jack) {
                            if (jack.getJack() == null) {
                                CompoundTag tagCompound = HeldVehicleDataHandler.getHeldVehicle(player);
                                com.mrcrayfish.vehicle.util.CommonUtils.entityTypeByString(tagCompound.getStringOr("id", "")).ifPresent(entityType -> {
                                    Entity spawnedEntity = entityType.create(world, EntitySpawnReason.TRIGGERED);
                                    if (spawnedEntity instanceof VehicleEntity) {
                                        spawnedEntity.load(TagValueInput.create(ProblemReporter.DISCARDING, world.registryAccess(), tagCompound));
                                        HeldVehicleDataHandler.setHeldVehicle(player, new CompoundTag());
                                        spawnedEntity.fallDistance = 0.0f;
                                        spawnedEntity.setYRot((player.getYHeadRot() + 90.0f) % 360.0f);
                                        jack.setVehicle((VehicleEntity) spawnedEntity);
                                        if (jack.getJack() != null) {
                                            EntityJack entityJack = jack.getJack();
                                            entityJack.rideTick();
                                            spawnedEntity.snapTo(spawnedEntity.getX(), spawnedEntity.getY(), spawnedEntity.getZ(), spawnedEntity.getYRot(), spawnedEntity.getXRot());
                                        }
                                        world.addFreshEntity(spawnedEntity);
                                        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0f, 1.0f);
                                    }
                                });
                            }
                            return InteractionResult.SUCCESS;
                        }
                    }
                    if (player.isCrouching()) {
                        Vec3 clickedVec = hitResult.getLocation();
                        if (clickedVec == null || hitResult.getDirection() != Direction.UP) {
                            return InteractionResult.FAIL;
                        }
                        CompoundTag tagCompound = HeldVehicleDataHandler.getHeldVehicle(player);
                        final boolean[] placed = {false};
                        com.mrcrayfish.vehicle.util.CommonUtils.entityTypeByString(tagCompound.getStringOr("id", "")).ifPresent(entityType -> {
                            Entity spawnedEntity = entityType.create(player.level(), EntitySpawnReason.TRIGGERED);
                            if (spawnedEntity instanceof VehicleEntity) {
                                spawnedEntity.load(TagValueInput.create(ProblemReporter.DISCARDING, player.level().registryAccess(), tagCompound));
                                float rotation = (player.getYHeadRot() + 90.0f) % 360.0f;
                                Vec3 heldOffset = ((VehicleEntity) spawnedEntity).getProperties().getHeldOffset().yRot((float) Math.toRadians(-player.getYHeadRot()));
                                spawnedEntity.snapTo(clickedVec.x + heldOffset.x * 0.0625, clickedVec.y, clickedVec.z + heldOffset.z * 0.0625, rotation, 0.0f);
                                spawnedEntity.fallDistance = 0.0f;
                                if (!world.noBlockCollision(spawnedEntity, spawnedEntity.getBoundingBox().inflate(0.0, -0.1, 0.0))) {
                                    return;
                                }
                                HeldVehicleDataHandler.setHeldVehicle(player, new CompoundTag());
                                world.addFreshEntity(spawnedEntity);
                                world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0f, 1.0f);
                                placed[0] = true;
                            }
                        });
                        if (placed[0]) {
                            return InteractionResult.SUCCESS;
                        }
                    }
                    return InteractionResult.FAIL;
                }
            } else if (HeldVehicleDataHandler.isHoldingVehicle(player)) {
                if (hitResult.getDirection() == Direction.UP && (player.isCrouching() || world.getBlockEntity(pos) instanceof JackTileEntity)) {
                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (ModDataKeys.GAS_PUMP.getValue(player).isPresent()) {
                return InteractionResult.FAIL;
            }
            if (hand == InteractionHand.OFF_HAND) {
                if (HeldVehicleDataHandler.isHoldingVehicle(player)) {
                    return InteractionResult.FAIL;
                }
                return InteractionResult.PASS;
            }
            if (world.isClientSide() && HeldVehicleDataHandler.isHoldingVehicle(player)) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof Player player) {
                dropVehicle(player);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                onPlayerTick(player);
            }
        });
    }

    public static boolean pickUpVehicle(Level world, Player player, InteractionHand hand, Entity targetEntity) {
        if (hand == InteractionHand.MAIN_HAND && !world.isClientSide() && player.isCrouching() && !player.isSpectator() && Config.SERVER.pickUpVehicles.get()) {
            if (!HeldVehicleDataHandler.isHoldingVehicle(player)) {
                if (targetEntity instanceof VehicleEntity && !targetEntity.isVehicle() && targetEntity.isAlive()) {
                    String id = getEntityString(targetEntity);
                    if (id != null) {
                        ((VehicleEntity) targetEntity).setTrailerAndPulling(null);
                        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, world.registryAccess());
                        targetEntity.saveWithoutId(out);
                        CompoundTag tagCompound2 = out.buildResult();
                        tagCompound2.putString("id", id);
                        HeldVehicleDataHandler.setHeldVehicle(player, tagCompound2);
                        targetEntity.remove(Entity.RemovalReason.DISCARDED);
                        world.playSound(null, player.getX(), player.getY(), player.getZ(), (SoundEvent) ModSounds.ENTITY_VEHICLE_PICK_UP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                        return true;
                    }
                }
            } else if (targetEntity instanceof TrailerEntity && !targetEntity.isVehicle() && targetEntity.isAlive()) {
                CompoundTag tagCompound = HeldVehicleDataHandler.getHeldVehicle(player);
                Optional<EntityType<?>> optional = com.mrcrayfish.vehicle.util.CommonUtils.entityTypeByString(tagCompound.getStringOr("id", ""));
                if (optional.isPresent()) {
                    Entity vehicle = optional.get().create(world, EntitySpawnReason.TRIGGERED);
                    if (vehicle instanceof VehicleEntity && ((VehicleEntity) vehicle).canMountTrailer()) {
                        vehicle.load(TagValueInput.create(ProblemReporter.DISCARDING, world.registryAccess(), tagCompound));
                        vehicle.snapTo(targetEntity.getX(), targetEntity.getY(), targetEntity.getZ(), targetEntity.getYRot(), targetEntity.getXRot());
                        HeldVehicleDataHandler.setHeldVehicle(player, new CompoundTag());
                        world.addFreshEntity(vehicle);
                        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0f, 1.0f);
                        vehicle.startRiding(targetEntity);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static String getEntityString(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    private static void dropVehicle(Player player) {
        CompoundTag tagCompound = HeldVehicleDataHandler.getHeldVehicle(player);
        if (!tagCompound.isEmpty()) {
            HeldVehicleDataHandler.setHeldVehicle(player, new CompoundTag());
            com.mrcrayfish.vehicle.util.CommonUtils.entityTypeByString(tagCompound.getStringOr("id", "")).ifPresent(entityType -> {
                Entity vehicle = entityType.create(player.level(), EntitySpawnReason.TRIGGERED);
                if (vehicle instanceof VehicleEntity) {
                    vehicle.load(TagValueInput.create(ProblemReporter.DISCARDING, player.level().registryAccess(), tagCompound));
                    float rotation = (player.getYHeadRot() + 90.0f) % 360.0f;
                    Vec3 heldOffset = ((VehicleEntity) vehicle).getProperties().getHeldOffset().yRot((float) Math.toRadians(-player.getYHeadRot()));
                    vehicle.snapTo(player.getX() + heldOffset.x * 0.0625, player.getY() + player.getEyeHeight() + heldOffset.y * 0.0625, player.getZ() + heldOffset.z * 0.0625, rotation, 0.0f);
                    player.level().addFreshEntity(vehicle);
                }
            });
        }
    }

    private static void onPlayerTick(Player player) {
        Level world = player.level();
        if (!world.isClientSide()) {
            UUID uuid = player.getUUID();
            if (player.isCrouching()) {
                int trailerId;
                int ticks = crouchTicks.getOrDefault(uuid, 0) + 1;
                crouchTicks.put(uuid, ticks);
                if (ticks >= 10 && (trailerId = ModDataKeys.TRAILER.getValue(player)) != -1) {
                    Entity entity = world.getEntity(trailerId);
                    if (entity instanceof TrailerEntity) {
                        ((TrailerEntity) entity).resetPullingOrMaybeTrailer();
                    }
                    ModDataKeys.TRAILER.setValue(player, -1);
                }
            } else {
                crouchTicks.remove(uuid);
            }
            if (player.isSpectator()) {
                dropVehicle(player);
            }
        }
        Optional<BlockPos> pos = ModDataKeys.GAS_PUMP.getValue(player);
        if (pos.isPresent() && !(world.getBlockEntity(pos.get()) instanceof GasPumpTileEntity)) {
            ModDataKeys.GAS_PUMP.setValue(player, Optional.empty());
        }
    }
}
