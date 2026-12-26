package com.mrcrayfish.vehicle.util;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class RenderUtil {
    private static final RandomSource RANDOM = RandomSource.create(42L);

    private static List<BlockStateModelPart> collectParts(BlockStateModel model) {
        List<BlockStateModelPart> parts = new java.util.ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        return parts;
    }

    public static void renderColoredModel(BlockStateModel model, ItemDisplayContext transformType, boolean leftInteractionHanded, PoseStack matrixStack, SubmitNodeCollector collector, int color, int lightTexture, int overlayTexture) {
        if (model == null) return;
        matrixStack.pushPose();
        matrixStack.translate(-0.5, -0.5, -0.5);
        List<BlockStateModelPart> parts = collectParts(model);
        int[] tints = color != -1 ? new int[]{0xFF000000 | color} : new int[0];
        collector.submitBlockModel(matrixStack, Sheets.cutoutBlockItemSheet(), parts, tints, lightTexture, overlayTexture, 0);
        matrixStack.popPose();
    }

    public static void renderDamagedVehicleModel(BlockStateModel model, ItemDisplayContext transformType, boolean leftInteractionHanded, PoseStack matrixStack, int stage, int color, int lightTexture, int overlayTexture) {
        // Breaking overlay handled via SubmitNodeCollector when available
    }

    public static void renderDamagedVehicleModel(BlockStateModel model, ItemDisplayContext transformType, boolean leftInteractionHanded, PoseStack matrixStack, SubmitNodeCollector collector, int stage, int color, int lightTexture, int overlayTexture) {
        if (model == null) return;
        matrixStack.pushPose();
        matrixStack.translate(-0.5, -0.5, -0.5);
        List<BlockStateModelPart> parts = collectParts(model);
        collector.submitBreakingBlockModel(matrixStack, parts, Math.max(0, Math.min(9, stage)));
        matrixStack.popPose();
    }

    public static void renderModel(ItemStack stack, ItemDisplayContext transformType, boolean leftInteractionHanded, PoseStack matrixStack, SubmitNodeCollector collector, int lightTexture, int overlayTexture, BlockStateModel model) {
        if (!stack.isEmpty() && model != null) {
            matrixStack.pushPose();
            matrixStack.translate(-0.5, -0.5, -0.5);
            List<BlockStateModelPart> parts = collectParts(model);
            collector.submitBlockModel(matrixStack, Sheets.cutoutBlockItemSheet(), parts, new int[0], lightTexture, overlayTexture, 0);
            matrixStack.popPose();
        }
    }

    public static void renderItem(ItemStack stack, ItemDisplayContext transformType, PoseStack matrixStack, SubmitNodeCollector collector, int lightTexture, int overlayTexture) {
        if (stack.isEmpty()) return;
        net.minecraft.client.renderer.item.ItemStackRenderState state = new net.minecraft.client.renderer.item.ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, transformType, Minecraft.getInstance().level, null, 0);
        state.submit(matrixStack, collector, lightTexture, overlayTexture, 0);
    }

    public static List<Component> lines(FormattedText text, int maxWidth) {
        List<FormattedText> lines = Minecraft.getInstance().font.getSplitter().splitLines(text, maxWidth, Style.EMPTY);
        return lines.stream().map(t -> Component.literal(t.getString()).withStyle(ChatFormatting.GRAY)).collect(Collectors.toList());
    }
}
