package com.mrcrayfish.vehicle.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.client.EntityRayTracer;
import com.mrcrayfish.vehicle.entity.EntityJack;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

public class EntityVehicleRenderer<T extends VehicleEntity>
extends EntityRenderer<T, EntityVehicleRenderer.VehicleRenderState<T>> {
    private final AbstractVehicleRenderer<T> wrapper;

    public EntityVehicleRenderer(EntityRendererProvider.Context renderManager, AbstractVehicleRenderer<T> wrapper) {
        super(renderManager);
        this.wrapper = wrapper;
    }

    @Override
    public VehicleRenderState<T> createRenderState() {
        return new VehicleRenderState<>();
    }

    @Override
    public void extractRenderState(T entity, VehicleRenderState<T> state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTicks = partialTicks;
        state.entityYaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
    }

    @Override
    public void submit(VehicleRenderState<T> state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        T entity = state.entity;
        if (entity == null || !entity.isAlive() || (!state.renderInGui && entity.getVehicle() instanceof EntityJack)) {
            return;
        }
        matrixStack.pushPose();
        this.wrapper.applyPreRotations(entity, matrixStack, state.partialTicks);
        matrixStack.mulPose(Axis.YP.rotationDegrees(-state.entityYaw));
        this.setupBreakAnimation(entity, matrixStack, state.partialTicks);
        this.wrapper.setupTransformsAndRender(entity, matrixStack, collector, state.partialTicks, state.lightCoords);
        matrixStack.popPose();
        EntityRayTracer.instance().renderRayTraceElements(entity, matrixStack, collector, state.entityYaw);
    }

    private void setupBreakAnimation(VehicleEntity vehicle, PoseStack matrixStack, float partialTicks) {
        float timeSinceHit = (float)vehicle.getTimeSinceHit() - partialTicks;
        if (timeSinceHit > 0.0f) {
            matrixStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(timeSinceHit) * timeSinceHit));
        }
    }

    public static class VehicleRenderState<T extends VehicleEntity> extends EntityRenderState {
        public T entity;
        public float partialTicks;
        public float entityYaw;
        public boolean renderInGui;
    }
}
