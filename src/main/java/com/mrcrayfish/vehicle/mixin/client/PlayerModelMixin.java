package com.mrcrayfish.vehicle.mixin.client;

import com.mrcrayfish.vehicle.client.handler.HeldVehicleHandler;
import com.mrcrayfish.vehicle.client.handler.PlayerModelHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerModel.class})
class PlayerModelMixin {
    @Shadow
    @Final
    private boolean slim;

    PlayerModelMixin() {
    }

    @Inject(method={"setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V"}, at={@At(value="HEAD")})
    void setRotationAnglesHead(AvatarRenderState state, CallbackInfo callback) {
        if (Minecraft.getInstance().level == null) return;
        Entity e = Minecraft.getInstance().level.getEntity(state.id);
        if (!(e instanceof Player player)) return;
        boolean needsVehiclePose = player.getVehicle() instanceof com.mrcrayfish.vehicle.entity.VehicleEntity
            || com.mrcrayfish.vehicle.common.entity.HeldVehicleDataHandler.isHoldingVehicle(player)
            || HeldVehicleHandler.idToCounter.containsKey(player.getUUID())
            || ((java.util.Optional<?>)com.mrcrayfish.vehicle.init.ModDataKeys.GAS_PUMP.getValue(player)).isPresent();
        if (needsVehiclePose) {
            this.resetRotationAngles();
        }
    }

    @Unique
    private void resetRotationAngles() {
        PlayerModel self = (PlayerModel)(Object)this;
        self.head.resetPose();
        self.hat.resetPose();
        self.body.resetPose();
        self.jacket.resetPose();
        self.rightArm.resetPose();
        self.rightSleeve.resetPose();
        self.leftArm.resetPose();
        self.leftSleeve.resetPose();
        self.leftLeg.resetPose();
        self.leftPants.resetPose();
        self.rightLeg.resetPose();
        self.rightPants.resetPose();
    }

    @Unique
    private void vehicleResetAll(ModelPart part) {
        part.xRot = 0.0f;
        part.yRot = 0.0f;
        part.zRot = 0.0f;
        part.x = 0.0f;
        part.y = 0.0f;
        part.z = 0.0f;
    }

    @Unique
    private static void vehicleCopyFrom(ModelPart target, ModelPart source) {
        target.xRot = source.xRot;
        target.yRot = source.yRot;
        target.zRot = source.zRot;
        target.x = source.x;
        target.y = source.y;
        target.z = source.z;
    }

    @Unique
    private void vehicleResetVisibilities() {
        PlayerModel self = (PlayerModel)(Object)this;
        self.head.visible = true;
        self.body.visible = true;
        self.rightArm.visible = true;
        self.leftArm.visible = true;
        self.rightLeg.visible = true;
        self.leftLeg.visible = true;
    }

    @Inject(method={"setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V"}, at={@At(value="TAIL")})
    void setRotationAnglesTail(AvatarRenderState state, CallbackInfo callback) {
        if (Minecraft.getInstance().level == null) return;
        Entity e = Minecraft.getInstance().level.getEntity(state.id);
        if (!(e instanceof Player player)) {
            return;
        }
        PlayerModel self = (PlayerModel)(Object)this;
        float dt = Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks();
        PlayerModelHandler.onSetupAngles(player, self, dt);
        HeldVehicleHandler.onSetupAngles(player, self, dt);
        this.vehicleSetupRotationAngles();
    }

    @Unique
    private void vehicleSetupRotationAngles() {
        // Outer layers (jacket, sleeves, pants, hat) are children of their base parts in MC 26.2
    }
}
