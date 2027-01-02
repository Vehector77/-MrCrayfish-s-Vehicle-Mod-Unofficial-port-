package com.mrcrayfish.vehicle.client.handler;

import com.mrcrayfish.vehicle.client.render.layer.LayerHeldVehicle;
import com.mrcrayfish.vehicle.common.entity.HeldVehicleDataHandler;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.player.Player;

public class HeldVehicleHandler {
    public static final Map<UUID, AnimationCounter> idToCounter = new HashMap<UUID, AnimationCounter>();

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void register() {
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof LivingEntityRenderer<?, ?, ?> lr && lr.getModel() instanceof PlayerModel) {
                registrationHelper.register(new LayerHeldVehicle((RenderLayerParent) lr));
            }
        });
    }

    public static void onSetupAngles(Player player, PlayerModel model, float partialTick) {
        AnimationCounter counter;
        boolean holdingVehicle = HeldVehicleDataHandler.isHoldingVehicle(player);
        if (holdingVehicle && !idToCounter.containsKey(player.getUUID())) {
            idToCounter.put(player.getUUID(), new AnimationCounter(40));
        } else if (idToCounter.containsKey(player.getUUID())) {
            if (idToCounter.get(player.getUUID()).getProgress(partialTick) == 0.0f) {
                idToCounter.remove(player.getUUID());
                return;
            }
            if (!holdingVehicle) {
                counter = idToCounter.get(player.getUUID());
                player.yBodyRot = player.getYHeadRot() - (player.getYHeadRot() - player.yBodyRotO) * counter.getProgress(partialTick);
            }
        } else {
            return;
        }
        counter = idToCounter.get(player.getUUID());
        counter.update(holdingVehicle);
        float progress = counter.getProgress(partialTick);
        model.rightArm.xRot = (float)Math.toRadians(-180.0f * progress);
        model.rightArm.zRot = (float)Math.toRadians(-5.0f * progress);
        model.rightArm.y = (player.isCrouching() ? 3.0f : -0.5f) * progress;
        model.leftArm.xRot = (float)Math.toRadians(-180.0f * progress);
        model.leftArm.zRot = (float)Math.toRadians(5.0f * progress);
        model.leftArm.y = (player.isCrouching() ? 3.0f : -0.5f) * progress;
    }

    public static class AnimationCounter {
        private final int MAX_COUNT;
        private int prevCount;
        private int currentCount;

        public AnimationCounter(int maxCount) {
            this.MAX_COUNT = maxCount;
        }

        public int update(boolean increment) {
            this.prevCount = this.currentCount;
            if (increment) {
                if (this.currentCount < this.MAX_COUNT) {
                    ++this.currentCount;
                }
            } else if (this.currentCount > 0) {
                this.currentCount = Math.max(0, this.currentCount - 2);
            }
            return this.currentCount;
        }

        public int getMaxCount() {
            return this.MAX_COUNT;
        }

        public int getCurrentCount() {
            return this.currentCount;
        }

        public float getProgress(float partialTicks) {
            return ((float)this.prevCount + (float)(this.currentCount - this.prevCount) * partialTicks) / (float)this.MAX_COUNT;
        }
    }
}

