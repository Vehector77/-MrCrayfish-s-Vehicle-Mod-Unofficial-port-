package com.mrcrayfish.vehicle.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.client.RayTraceFunction;
import com.mrcrayfish.vehicle.client.model.SpecialModels;
import com.mrcrayfish.vehicle.init.ModDataKeys;
import com.mrcrayfish.vehicle.init.ModSounds;
import com.mrcrayfish.vehicle.util.RenderUtil;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public class FuelingHandler {
    private static FuelingHandler instance;
    private int fuelTickCounter;
    private boolean fueling;
    private boolean renderNozzle;

    public static FuelingHandler instance() {
        if (instance == null) {
            instance = new FuelingHandler();
        }
        return instance;
    }

    public static void register() {
        FuelingHandler handler = instance();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> handler.onClientTick());
    }

    public void onClientTick() {
        EntityRayTracer.RayTraceResultRotated result;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (this.fueling) {
            ++this.fuelTickCounter;
        }
        if ((result = EntityRayTracer.instance().getContinuousInteraction()) != null && result.equalsContinuousInteraction(RayTraceFunction.FUNCTION_FUELING)) {
            if (this.fuelTickCounter % 20 == 0) {
                Vec3 vec = result.getLocation();
                player.level().playSound((Player)player, vec.x(), vec.y(), vec.z(), (SoundEvent)ModSounds.ITEM_JERRY_CAN_LIQUID_GLUG.get(), SoundSource.PLAYERS, 0.6f, 1.0f + 0.1f * player.level().getRandom().nextFloat());
            }
            if (!this.fueling) {
                this.fuelTickCounter = 0;
                this.fueling = true;
            }
        } else {
            this.fueling = false;
        }
    }

    static void applyFuelingPose(Player player, PlayerModel model) {
        boolean rightInteractionHanded;
        boolean bl = rightInteractionHanded = player.getMainArm() == HumanoidArm.RIGHT;
        if (rightInteractionHanded) {
            model.rightArm.xRot = (float)Math.toRadians(-20.0);
            model.rightArm.yRot = (float)Math.toRadians(0.0);
            model.rightArm.zRot = (float)Math.toRadians(0.0);
        } else {
            model.leftArm.xRot = (float)Math.toRadians(-20.0);
            model.leftArm.yRot = (float)Math.toRadians(0.0);
            model.leftArm.zRot = (float)Math.toRadians(0.0);
        }
    }

    public boolean onRenderHand(InteractionHand hand, PoseStack matrixStack, float swingProgress, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return false;
        }
        EntityRayTracer.RayTraceResultRotated result = EntityRayTracer.instance().getContinuousInteraction();
        if (result != null && result.equalsContinuousInteraction(RayTraceFunction.FUNCTION_FUELING) && hand == EntityRayTracer.instance().getContinuousInteractionInteractionHand()) {
            double offset = Math.sin((double)((float)this.fuelTickCounter + partialTick) / 3.0) * 0.1;
            matrixStack.translate(0.0, 0.35 + offset, -0.2);
            matrixStack.mulPose(Axis.XP.rotationDegrees(-25.0f));
        }
        if (((Optional)ModDataKeys.GAS_PUMP.getValue(player)).isPresent()) {
            if (swingProgress > 0.0f) {
                this.renderNozzle = true;
            }
            if (hand == InteractionHand.MAIN_HAND && this.renderNozzle) {
                if (swingProgress > 0.0f && (double)swingProgress <= 0.25) {
                    return false;
                }
                boolean mainInteractionHand = hand == InteractionHand.MAIN_HAND;
                HumanoidArm handSide = mainInteractionHand ? player.getMainArm() : player.getMainArm().getOpposite();
                int handOffset = handSide == HumanoidArm.RIGHT ? 1 : -1;
                var renderTypeBuffer = new net.minecraft.client.renderer.SubmitNodeStorage();
                int light = minecraft.getEntityRenderDispatcher().getPackedLightCoords(player, partialTick);
                matrixStack.pushPose();
                matrixStack.translate((double)handOffset * 0.65, -0.27, -0.72);
                matrixStack.mulPose(Axis.XP.rotationDegrees(45.0f));
                RenderUtil.renderColoredModel(SpecialModels.NOZZLE.getModel(), ItemDisplayContext.NONE, false, matrixStack, renderTypeBuffer, -1, light, OverlayTexture.NO_OVERLAY);
                matrixStack.popPose();
                Minecraft.getInstance().gameRenderer.featureRenderDispatcher().renderAllFeatures(renderTypeBuffer);
                return true;
            }
        } else {
            this.renderNozzle = false;
        }
        return false;
    }

    public static <T extends Entity> void onModelRenderPost(T entity, EntityModel<?> model, PoseStack matrixStack) {
        if (!(entity instanceof Player)) {
            return;
        }
        Player player = (Player)entity;
        if (!((Optional)ModDataKeys.GAS_PUMP.getValue(player)).isPresent()) {
            return;
        }
        matrixStack.pushPose();
        if (player.isBaby()) {
            matrixStack.translate(0.0, 0.75, 0.0);
            matrixStack.scale(0.5f, 0.5f, 0.5f);
        }
        if (player.isCrouching()) {
            matrixStack.translate(0.0, 0.2, 0.0);
        }
        if (model instanceof PlayerModel pm) {
            pm.rightArm.translateAndRotate(matrixStack);
        }
        matrixStack.mulPose(Axis.XP.rotationDegrees(180.0f));
        matrixStack.mulPose(Axis.YP.rotationDegrees(180.0f));
        boolean leftInteractionHanded = player.getMainArm() == HumanoidArm.LEFT;
        matrixStack.translate((double)(leftInteractionHanded ? -1 : 1) / 16.0, 0.125, -0.625);
        matrixStack.translate(0.0, -0.5625, 0.359375);
        var renderTypeBuffer = new net.minecraft.client.renderer.SubmitNodeStorage();
        RenderUtil.renderColoredModel(SpecialModels.NOZZLE.getModel(), ItemDisplayContext.NONE, false, matrixStack, renderTypeBuffer, -1, 0xF000F0, OverlayTexture.NO_OVERLAY);
        matrixStack.popPose();
        Minecraft.getInstance().gameRenderer.featureRenderDispatcher().renderAllFeatures(renderTypeBuffer);
    }
}

