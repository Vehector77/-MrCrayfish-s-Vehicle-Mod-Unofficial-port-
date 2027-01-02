package com.mrcrayfish.vehicle.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.client.handler.HeldVehicleHandler;
import com.mrcrayfish.vehicle.client.render.AbstractVehicleRenderer;
import com.mrcrayfish.vehicle.client.render.CachedVehicle;
import com.mrcrayfish.vehicle.common.entity.HeldVehicleDataHandler;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.util.CommonUtils;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

public class LayerHeldVehicle
extends RenderLayer<AvatarRenderState, PlayerModel> {
    private VehicleEntity vehicle;
    private CachedVehicle cachedVehicle;
    private float width = -1.0f;

    public LayerHeldVehicle(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack matrixStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        if (Minecraft.getInstance().level == null) return;
        Entity e = Minecraft.getInstance().level.getEntity(state.id);
        if (!(e instanceof Player player)) return;
        CompoundTag tagCompound = HeldVehicleDataHandler.getHeldVehicle(player);
        if (!tagCompound.isEmpty()) {
            EntityType<?> entityType;
            Entity entity;
            Optional<EntityType<?>> optional;
            if (this.cachedVehicle == null && (optional = CommonUtils.entityTypeByString(tagCompound.getStringOr("id", ""))).isPresent() && (entity = (entityType = optional.get()).create(player.level(), EntitySpawnReason.LOAD)) instanceof VehicleEntity) {
                entity.load(TagValueInput.create(ProblemReporter.DISCARDING, player.level().registryAccess(), tagCompound));
                this.vehicle = (VehicleEntity)entity;
                this.width = entity.getBbWidth();
                this.cachedVehicle = new CachedVehicle(entityType);
            }
            if (this.cachedVehicle != null) {
                float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
                matrixStack.pushPose();
                HeldVehicleHandler.AnimationCounter counter = HeldVehicleHandler.idToCounter.get(player.getUUID());
                if (counter != null) {
                    float width = this.width / 2.0f;
                    matrixStack.translate(0.0, (double)(1.0f - counter.getProgress(partialTicks)), -0.5 * Math.sin(Math.PI * (double)counter.getProgress(partialTicks)) - (double)(width * (1.0f - counter.getProgress(partialTicks))));
                }
                Vec3 heldOffset = this.cachedVehicle.getProperties().getHeldOffset();
                matrixStack.translate(heldOffset.x * 0.0625, heldOffset.y * 0.0625, heldOffset.z * 0.0625);
                matrixStack.mulPose(Axis.XP.rotationDegrees(180.0f));
                matrixStack.mulPose(Axis.YP.rotationDegrees(-90.0f));
                matrixStack.translate(0.0f, player.isCrouching() ? 0.3125f : 0.5625f, 0.0f);
                ((AbstractVehicleRenderer<VehicleEntity>)this.cachedVehicle.getRenderer()).setupTransformsAndRender(this.vehicle, matrixStack, collector, partialTicks, light);
                matrixStack.popPose();
            }
        } else {
            this.cachedVehicle = null;
            this.width = -1.0f;
        }
    }
}
