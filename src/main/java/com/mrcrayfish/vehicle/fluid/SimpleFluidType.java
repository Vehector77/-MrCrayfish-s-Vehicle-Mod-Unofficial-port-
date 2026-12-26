package com.mrcrayfish.vehicle.fluid;

import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;

public class SimpleFluidType
extends FluidType {
    private final Identifier still;
    private final Identifier flowing;

    public SimpleFluidType(FluidType.Properties properties, Identifier still, Identifier flowing) {
        super(properties);
        this.still = still;
        this.flowing = flowing;
    }

    @Override
    public boolean move(LivingEntity entity, Vec3 movementVector, double gravity) {
        boolean isFalling = entity.getDeltaMovement().y <= 0.0;
        double y = entity.getY();
        float slowDown = entity.isSprinting() ? 0.9F : 0.8F;
        float speed = 0.02F;
        float waterEfficiency = (float) entity.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY);
        if (!entity.onGround()) {
            waterEfficiency *= 0.5F;
        }
        if (waterEfficiency > 0.0F) {
            slowDown += (0.54600006F - slowDown) * waterEfficiency;
            speed += (entity.getSpeed() - speed) * waterEfficiency;
        }
        speed *= (float) entity.getAttributeValue(NeoForgeMod.SWIM_SPEED);
        entity.moveRelative(speed, movementVector);
        entity.move(MoverType.SELF, entity.getDeltaMovement());
        Vec3 delta = entity.getDeltaMovement();
        if (entity.horizontalCollision && entity.onClimbable()) {
            delta = new Vec3(delta.x, 0.2, delta.z);
        }
        delta = delta.multiply(slowDown, 0.8, slowDown);
        entity.setDeltaMovement(entity.getFluidFallingAdjustedMovement(gravity, isFalling, delta));
        Vec3 postDelta = entity.getDeltaMovement();
        if (entity.horizontalCollision && entity.isFree(postDelta.x, postDelta.y + 0.6F - entity.getY() + y, postDelta.z)) {
            entity.setDeltaMovement(postDelta.x, 0.3F, postDelta.z);
        }
        return true;
    }

    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(new IClientFluidTypeExtensions(){

            public Identifier getStillTexture() {
                return SimpleFluidType.this.still;
            }

            public Identifier getFlowingTexture() {
                return SimpleFluidType.this.flowing;
            }
        });
    }
}

