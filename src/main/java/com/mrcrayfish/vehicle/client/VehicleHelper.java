package com.mrcrayfish.vehicle.client;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.client.ClientHandler;
import com.mrcrayfish.vehicle.client.audio.MovingSoundHorn;
import com.mrcrayfish.vehicle.client.audio.MovingSoundHornRiding;
import com.mrcrayfish.vehicle.client.audio.MovingSoundVehicle;
import com.mrcrayfish.vehicle.client.audio.MovingSoundVehicleRiding;
import com.mrcrayfish.vehicle.client.init.KeyBinds;
import com.mrcrayfish.vehicle.entity.HelicopterEntity;
import com.mrcrayfish.vehicle.entity.PlaneEntity;
import com.mrcrayfish.vehicle.entity.PoweredVehicleEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;

public class VehicleHelper {
    private static final WeakHashMap<UUID, Map<SoundType, TickableSoundInstance>> SOUND_TRACKER = new WeakHashMap();

    public static void playVehicleSound(Player player, PoweredVehicleEntity vehicle) {
        Minecraft.getInstance().execute(() -> {
            TickableSoundInstance sound;
            Map<SoundType, TickableSoundInstance> soundMap = SOUND_TRACKER.computeIfAbsent(vehicle.getUUID(), uuid -> new HashMap<>());
            if (vehicle.getEngineSound() != null && player.equals((Object)Minecraft.getInstance().player) && ((sound = (TickableSoundInstance)soundMap.get(SoundType.ENGINE_RIDING)) == null || sound.isStopped() || !Minecraft.getInstance().getSoundManager().isActive((SoundInstance)sound))) {
                sound = new MovingSoundVehicleRiding(player, vehicle);
                soundMap.put(SoundType.ENGINE_RIDING, sound);
                Minecraft.getInstance().getSoundManager().play((SoundInstance)sound);
            }
            if (!(vehicle.getEngineSound() == null || player.equals((Object)Minecraft.getInstance().player) || (sound = (TickableSoundInstance)soundMap.get(SoundType.ENGINE)) != null && !sound.isStopped() && Minecraft.getInstance().getSoundManager().isActive((SoundInstance)sound))) {
                sound = new MovingSoundVehicle(vehicle);
                soundMap.put(SoundType.ENGINE, sound);
                Minecraft.getInstance().getSoundManager().play((SoundInstance)new MovingSoundVehicle(vehicle));
            }
            if (!(vehicle.getHornSound() == null || player.equals((Object)Minecraft.getInstance().player) || (sound = (TickableSoundInstance)soundMap.get(SoundType.HORN)) != null && !sound.isStopped() && Minecraft.getInstance().getSoundManager().isActive((SoundInstance)sound))) {
                sound = new MovingSoundHorn(vehicle);
                soundMap.put(SoundType.HORN, sound);
                Minecraft.getInstance().getSoundManager().play((SoundInstance)sound);
            }
            if (vehicle.getHornSound() != null && player.equals((Object)Minecraft.getInstance().player) && ((sound = (TickableSoundInstance)soundMap.get(SoundType.HORN_RIDING)) == null || sound.isStopped() || !Minecraft.getInstance().getSoundManager().isActive((SoundInstance)sound))) {
                sound = new MovingSoundHornRiding(player, vehicle);
                soundMap.put(SoundType.HORN_RIDING, sound);
                Minecraft.getInstance().getSoundManager().play((SoundInstance)sound);
            }
        });
    }

    public static void playSound(SoundEvent soundEvent, BlockPos pos, float volume, float pitch) {
        SimpleSoundInstance sound = new SimpleSoundInstance(soundEvent, SoundSource.BLOCKS, volume, pitch, SoundInstance.createUnseededRandom(), (double)((float)pos.getX() + 0.5f), (double)pos.getY(), (double)((float)pos.getZ() + 0.5f));
        Minecraft.getInstance().submitAsync(() -> VehicleHelper.lambda$playSound$2((SoundInstance)sound));
    }

    public static void playSound(SoundEvent soundEvent, float volume, float pitch) {
        Minecraft.getInstance().submitAsync(() -> Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)soundEvent, (float)volume, (float)pitch)));
    }

    public void onFogDensity(ViewportEvent.RenderFog event) {
    }

    public static PoweredVehicleEntity.AccelerationDirection getAccelerationDirection(LivingEntity entity) {
        Options settings = Minecraft.getInstance().options;
        boolean forward = settings.keyUp.isDown();
        boolean reverse = settings.keyDown.isDown();
        if (forward && reverse) {
            return PoweredVehicleEntity.AccelerationDirection.CHARGING;
        }
        if (forward) {
            return PoweredVehicleEntity.AccelerationDirection.FORWARD;
        }
        if (reverse) {
            return PoweredVehicleEntity.AccelerationDirection.REVERSE;
        }
        return PoweredVehicleEntity.AccelerationDirection.fromEntity(entity);
    }

    public static PoweredVehicleEntity.TurnDirection getTurnDirection(LivingEntity entity) {
        Options settings = Minecraft.getInstance().options;
        boolean left = settings.keyLeft.isDown();
        boolean right = settings.keyRight.isDown();
        if (left && !right) {
            return PoweredVehicleEntity.TurnDirection.LEFT;
        }
        if (right && !left) {
            return PoweredVehicleEntity.TurnDirection.RIGHT;
        }
        return PoweredVehicleEntity.TurnDirection.FORWARD;
    }

    public static float getTargetTurnAngle(PoweredVehicleEntity vehicle, boolean drifting) {
        PoweredVehicleEntity.TurnDirection direction = vehicle.getTurnDirection();
        if (vehicle.getControllingPassenger() != null) {
            if (direction != PoweredVehicleEntity.TurnDirection.FORWARD) {
                float newTurnAngle;
                float amount = (float)(direction.getDir() * vehicle.getTurnSensitivity()) * Math.max(0.65f, 1.0f - Math.abs(vehicle.getSpeed() / 20.0f));
                if (drifting) {
                    amount *= 0.45f;
                }
                if (Math.abs(newTurnAngle = vehicle.turnAngle + amount) > (float)vehicle.getMaxTurnAngle()) {
                    return vehicle.getMaxTurnAngle() * direction.getDir();
                }
                return newTurnAngle;
            }
        }
        if (drifting) {
            return vehicle.turnAngle * 0.95f;
        }
        return vehicle.turnAngle * 0.85f;
    }

    public static boolean isDrifting() {
        return Minecraft.getInstance().options.keyJump.isDown();
    }

    public static boolean isHonking() {
        return KeyBinds.KEY_HORN.isDown();
    }

    public static PlaneEntity.FlapDirection getFlapDirection() {
        boolean flapUp = Minecraft.getInstance().options.keyJump.isDown();
        boolean flapDown = Minecraft.getInstance().options.keySprint.isDown();
        return PlaneEntity.FlapDirection.fromInput(flapUp, flapDown);
    }

    public static HelicopterEntity.AltitudeChange getAltitudeChange() {
        boolean flapUp = Minecraft.getInstance().options.keyJump.isDown();
        boolean flapDown = Minecraft.getInstance().options.keySprint.isDown();
        return HelicopterEntity.AltitudeChange.fromInput(flapUp, flapDown);
    }

    public static float getTravelDirection(HelicopterEntity vehicle) {
        PoweredVehicleEntity.AccelerationDirection accelerationDirection = vehicle.getAcceleration();
        PoweredVehicleEntity.TurnDirection turnDirection = vehicle.getTurnDirection();
        if (vehicle.getControllingPassenger() != null) {
            if (accelerationDirection == PoweredVehicleEntity.AccelerationDirection.FORWARD) {
                return vehicle.getYRot() + (float)turnDirection.getDir() * -45.0f;
            }
            if (accelerationDirection == PoweredVehicleEntity.AccelerationDirection.REVERSE) {
                return vehicle.getYRot() + 180.0f + (float)turnDirection.getDir() * 45.0f;
            }
            return vehicle.getYRot() + (float)turnDirection.getDir() * -90.0f;
        }
        return vehicle.getYRot();
    }

    public static float getTravelSpeed(HelicopterEntity helicopter) {
        return helicopter.getAcceleration() != PoweredVehicleEntity.AccelerationDirection.NONE || helicopter.getTurnDirection() != PoweredVehicleEntity.TurnDirection.FORWARD ? 1.0f : 0.0f;
    }

    public static float getPower(PoweredVehicleEntity vehicle) {
        return 1.0f;
    }

    public static boolean canApplyVehicleYaw(Entity passenger) {
        if (passenger.equals((Object)Minecraft.getInstance().player)) {
            return (Boolean)Config.CLIENT.rotateCameraWithVehicle.get();
        }
        return false;
    }

    public static void spawnWheelParticle(BlockPos pos, BlockState state, double x, double y, double z, Vec3 motion) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel world = mc.level;
        if (world != null) {
            TerrainParticle particle = new TerrainParticle(world, x, y, z, motion.x, motion.y, motion.z, state);
            particle.setPower((float)motion.length());
            mc.particleEngine.add((Particle)particle);
        }
    }

    private static /* synthetic */ void lambda$playSound$2(SoundInstance sound) {
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    private static enum SoundType {
        ENGINE,
        ENGINE_RIDING,
        HORN,
        HORN_RIDING;

    }
}

