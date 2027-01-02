package com.mrcrayfish.vehicle.mixin.client;

import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.entity.BoatEntity;
import com.mrcrayfish.vehicle.entity.HelicopterEntity;
import com.mrcrayfish.vehicle.entity.LandVehicleEntity;
import com.mrcrayfish.vehicle.entity.MotorcycleEntity;
import com.mrcrayfish.vehicle.entity.PlaneEntity;
import com.mrcrayfish.vehicle.entity.PoweredVehicleEntity;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private Entity entity;

    @Shadow
    public abstract boolean isDetached();

    @Shadow
    public abstract Vec3 position();

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Inject(method = "alignWithEntity(F)V", at = @At("RETURN"))
    private void vehicleAlignFirstPersonCamera(float partialTicks, CallbackInfo ci) {
        if (this.isDetached() || !(this.entity instanceof Player player)) {
            return;
        }
        if (!(player.getVehicle() instanceof VehicleEntity vehicle)) {
            return;
        }

        double vehX = Mth.lerp(partialTicks, vehicle.xo, vehicle.getX());
        double vehY = Mth.lerp(partialTicks, vehicle.yo, vehicle.getY());
        double vehZ = Mth.lerp(partialTicks, vehicle.zo, vehicle.getZ());
        float yaw = Mth.lerp(partialTicks, vehicle.yRotO, vehicle.getYRot());
        if (vehicle instanceof LandVehicleEntity landVehicle) {
            yaw -= Mth.lerp(partialTicks, landVehicle.prevAdditionalYaw, landVehicle.additionalYaw);
        }

        Vec3 camPos = this.position();

        if (vehicle instanceof PlaneEntity plane) {
            float bodyPitch = Mth.lerp(partialTicks, plane.prevBodyRotationX, plane.bodyRotationX);
            float bodyRoll = Mth.lerp(partialTicks, plane.prevBodyRotationZ, plane.bodyRotationZ);
            double pivotY = vehY + 0.5;
            Vector3f offset = new Vector3f((float) (camPos.x - vehX), (float) (camPos.y - pivotY), (float) (camPos.z - vehZ));
            Quaternionf q = Axis.YP.rotationDegrees(-yaw);
            q.mul(Axis.XP.rotationDegrees(-bodyPitch));
            q.mul(Axis.ZP.rotationDegrees(-bodyRoll));
            q.mul(Axis.YP.rotationDegrees(yaw));
            offset.rotate(q);
            this.setPosition(vehX + offset.x, pivotY + offset.y, vehZ + offset.z);
        } else if (vehicle instanceof HelicopterEntity heli) {
            float bodyRotX = Mth.lerp(partialTicks, heli.prevBodyRotationX, heli.bodyRotationX);
            float bodyRotZ = Mth.lerp(partialTicks, heli.prevBodyRotationZ, heli.bodyRotationZ);
            Vector3f offset = new Vector3f((float) (camPos.x - vehX), (float) (camPos.y - vehY), (float) (camPos.z - vehZ));
            Quaternionf q = Axis.YP.rotationDegrees(-yaw);
            q.mul(Axis.ZP.rotationDegrees(bodyRotX));
            q.mul(Axis.XP.rotationDegrees(bodyRotZ));
            q.mul(Axis.YP.rotationDegrees(yaw));
            offset.rotate(q);
            this.setPosition(vehX + offset.x, vehY + offset.y, vehZ + offset.z);
        } else if (vehicle instanceof PoweredVehicleEntity powered) {
            float turnAngle = Mth.lerp(partialTicks, powered.prevTurnAngle, powered.turnAngle);
            float leanAngle = 0.0f;
            if (vehicle instanceof MotorcycleEntity) {
                leanAngle = turnAngle / 45.0f * -20.0f;
            } else if (vehicle instanceof BoatEntity) {
                leanAngle = turnAngle / 45.0f * -15.0f;
            }

            float wheeliePitch = 0.0f;
            double rearZ = 0.0;
            if (vehicle instanceof LandVehicleEntity land && land.canWheelie()) {
                VehicleProperties properties = land.getProperties();
                if (properties.getRearAxelVec() != null) {
                    float progress = Mth.lerp(partialTicks, land.prevWheelieCount, land.wheelieCount) / 4.0f;
                    progress = (float) (1.0 - Math.pow(1.0 - progress, 2.0));
                    wheeliePitch = -30.0f * progress;
                    rearZ = properties.getRearAxelVec().z * 0.0625 * properties.getBodyPosition().getScale();
                }
            }

            if (leanAngle != 0.0f || wheeliePitch != 0.0f) {
                Vector3f offset = new Vector3f((float) (camPos.x - vehX), (float) (camPos.y - vehY), (float) (camPos.z - vehZ));
                offset.rotate(Axis.YP.rotationDegrees(yaw));
                if (wheeliePitch != 0.0f) {
                    offset.z -= (float) rearZ;
                    offset.rotate(Axis.XP.rotationDegrees(wheeliePitch));
                    offset.z += (float) rearZ;
                }
                if (leanAngle != 0.0f) {
                    offset.rotate(Axis.ZP.rotationDegrees(leanAngle));
                }
                offset.rotate(Axis.YP.rotationDegrees(-yaw));
                this.setPosition(vehX + offset.x, vehY + offset.y, vehZ + offset.z);
            }
        }
    }
}
