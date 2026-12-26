package com.mrcrayfish.vehicle.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.vehicle.init.ModDataKeys;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ItemInHandLayer.class})
class ItemInHandLayerMixin<S extends ArmedEntityRenderState> {
    ItemInHandLayerMixin() {
    }

    @Inject(method={"submitArmWithItem"}, at={@At(value="HEAD")}, cancellable=true)
    void fireRenderHeldItem(S state, ItemStackRenderState itemState, ItemStack stack, HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (state instanceof AvatarRenderState avatarState && Minecraft.getInstance().level != null) {
            Entity entity = Minecraft.getInstance().level.getEntity(avatarState.id);
            if (entity instanceof Player player && ((Optional)ModDataKeys.GAS_PUMP.getValue(player)).isPresent()) {
                ci.cancel();
            }
        }
    }
}

