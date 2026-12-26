package com.mrcrayfish.vehicle.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.vehicle.client.handler.FuelingHandler;
import com.mrcrayfish.vehicle.client.handler.PlayerModelHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LivingEntityRenderer.class})
class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
    @Shadow
    protected M model;

    LivingEntityRendererMixin() {
    }

    @Inject(method={"submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"}, at={@At(value="HEAD")})
    void fireRenderPlayerPre(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo callback) {
        if (Minecraft.getInstance().level == null || !(state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState avatarState)) return;
        Entity e = Minecraft.getInstance().level.getEntity(avatarState.id);
        if (!(e instanceof Player player)) {
            return;
        }
        if (player.getVehicle() instanceof com.mrcrayfish.vehicle.entity.VehicleEntity) {
            avatarState.showCape = false;
            avatarState.capeLean = 0.0f;
            avatarState.capeLean2 = 0.0f;
            avatarState.capeFlap = 0.0f;
        }
        PlayerModelHandler.onPreRender(player, poseStack, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
    }

    @Inject(method={"submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"}, at={@At(value="RETURN")})
    void fireRenderPlayerPost(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo callback) {
        if (Minecraft.getInstance().level == null || !(state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState avatarState)) return;
        Entity e = Minecraft.getInstance().level.getEntity(avatarState.id);
        if (!(e instanceof Player player)) {
            return;
        }
        FuelingHandler.onModelRenderPost(player, this.model, poseStack);
    }
}
