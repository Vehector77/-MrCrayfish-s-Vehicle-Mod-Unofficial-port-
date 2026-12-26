package com.mrcrayfish.vehicle.client.handler;

import com.mrcrayfish.vehicle.client.render.layer.LayerHeldVehicle;
import com.mrcrayfish.vehicle.common.entity.HeldVehicleDataHandler;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

public class HeldVehicleHandler {
    private static boolean setupExtraLayers = false;
    public static final Map<UUID, AnimationCounter> idToCounter = new HashMap<UUID, AnimationCounter>();

    @SubscribeEvent
    public void onRenderPlayer(RenderPlayerEvent.Pre<?> event) {
        if (!setupExtraLayers) {
            for (EntityRenderer<?, ?> r : Minecraft.getInstance().getEntityRenderDispatcher().getPlayerRenderers().values()) {
                if (r instanceof LivingEntityRenderer<?, ?, ?> lr) {
                    this.patchPlayerRender(lr);
                }
            }
            setupExtraLayers = true;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void patchPlayerRender(LivingEntityRenderer renderer) {
        if (!renderer.layers.isEmpty()) {
            renderer.layers.add(new LayerHeldVehicle((RenderLayerParent)renderer));
        }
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

