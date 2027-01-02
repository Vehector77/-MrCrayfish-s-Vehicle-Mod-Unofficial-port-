package com.mrcrayfish.vehicle.item;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.util.FluidUtils;
import com.mrcrayfish.vehicle.util.RenderUtil;
import java.text.DecimalFormat;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import com.mrcrayfish.vehicle.fabric.fluid.FluidStack;
import com.mrcrayfish.vehicle.fabric.fluid.FluidTank;
import com.mrcrayfish.vehicle.fabric.fluid.SimpleFluidContent;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public class JerryCanItem
extends Item {
    private final DecimalFormat FUEL_FORMAT = new DecimalFormat("0.#%");
    private final Supplier<Integer> capacitySupplier;

    public JerryCanItem(Supplier<Integer> capacity, Item.Properties properties) {
        super(properties);
        this.capacitySupplier = capacity;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flagIn) {
        if ((com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread() && Minecraft.getInstance().hasShiftDown())) {
            RenderUtil.lines((FormattedText)Component.translatable((String)(this.getDescriptionId() + ".info")), 150).forEach(tooltip);
        } else {
            SimpleFluidContent content = stack.get(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get());
            if (content != null && !content.isEmpty()) {
                FluidStack fluidStack = content.copy();
                tooltip.accept(fluidStack.getHoverName().copy().withStyle(ChatFormatting.BLUE));
                tooltip.accept(Component.literal((String)(this.getCurrentFuel(stack) + " / " + String.valueOf(this.capacitySupplier.get()) + "mb")).withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.accept(Component.translatable((String)"item.vehicle.jerry_can.empty").withStyle(ChatFormatting.RED));
            }
            tooltip.accept(Component.literal((String)(String.valueOf(ChatFormatting.YELLOW) + I18n.get((String)"vehicle.info_help", (Object[])new Object[0]))));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Storage<FluidVariant> blockHandler;
        BlockEntity tileEntity = context.getLevel().getBlockEntity(context.getClickedPos());
        if (tileEntity != null && context.getPlayer() != null && (blockHandler = FluidStorage.SIDED.find(context.getLevel(), context.getClickedPos(), context.getClickedFace())) != null) {
            SimpleFluidContent content = context.getItemInHand().getOrDefault(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY);
            ItemStack stack = context.getItemInHand();
            FluidStack current = content.copy();
            int cap = this.getCapacity();
            if (context.getPlayer().isCrouching()) {
                int space = Math.max(0, cap - current.getAmount());
                int toDrain = Math.min(space, this.getFillRate());
                if (toDrain > 0) {
                    FluidVariant res = current.isEmpty() ? FluidVariant.blank() : current.toVariant();
                    if (res.isBlank()) {
                        for (StorageView<FluidVariant> view : blockHandler) {
                            if (!view.isResourceBlank()) {
                                res = view.getResource();
                                break;
                            }
                        }
                    }
                    if (!res.isBlank()) {
                        try (Transaction tx = Transaction.openOuter()) {
                            long extractedDroplets = blockHandler.extract(res, (long) toDrain * FluidTank.DROPLETS_PER_MB, tx);
                            int extracted = (int) (extractedDroplets / FluidTank.DROPLETS_PER_MB);
                            if (extracted > 0) {
                                tx.commit();
                                FluidStack updated = current.isEmpty() ? new FluidStack(res.getFluid(), extracted) : current.copyWithAmount(current.getAmount() + extracted);
                                stack.set(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(updated));
                            }
                        }
                    }
                }
            } else if (!current.isEmpty()) {
                int toInsert = Math.min(current.getAmount(), this.getFillRate());
                if (toInsert > 0) {
                    try (Transaction tx = Transaction.openOuter()) {
                        long insertedDroplets = blockHandler.insert(current.toVariant(), (long) toInsert * FluidTank.DROPLETS_PER_MB, tx);
                        int inserted = (int) (insertedDroplets / FluidTank.DROPLETS_PER_MB);
                        if (inserted > 0) {
                            tx.commit();
                            int rem = current.getAmount() - inserted;
                            stack.set(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get(), rem > 0 ? SimpleFluidContent.copyOf(current.copyWithAmount(rem)) : SimpleFluidContent.EMPTY);
                        }
                    }
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }

    public FluidStack getFluidStack(ItemStack stack) {
        SimpleFluidContent content = stack.get(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get());
        return content != null ? content.copy() : FluidStack.EMPTY;
    }

    public int drainFuel(ItemStack stack, int amount) {
        FluidStack current = this.getFluidStack(stack);
        if (current.isEmpty() || amount <= 0) return 0;
        int drained = Math.min(current.getAmount(), amount);
        int rem = current.getAmount() - drained;
        stack.set(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get(), rem > 0 ? SimpleFluidContent.copyOf(current.copyWithAmount(rem)) : SimpleFluidContent.EMPTY);
        return drained;
    }

    public int fillFuel(ItemStack stack, FluidStack resource) {
        if (resource.isEmpty()) return 0;
        FluidStack current = this.getFluidStack(stack);
        if (!current.isEmpty() && !FluidStack.isSameFluidSameComponents(current, resource)) return 0;
        int space = Math.max(0, this.getCapacity() - current.getAmount());
        int filled = Math.min(space, resource.getAmount());
        if (filled > 0) {
            FluidStack updated = current.isEmpty() ? resource.copyWithAmount(filled) : current.copyWithAmount(current.getAmount() + filled);
            stack.set(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(updated));
        }
        return filled;
    }

    public int getCurrentFuel(ItemStack stack) {
        SimpleFluidContent content = stack.get(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get());
        return content != null ? content.getAmount() : 0;
    }

    public int getCapacity() {
        return this.capacitySupplier.get();
    }

    public int getFillRate() {
        return (Integer)Config.SERVER.jerryCanFillRate.get();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return this.getCurrentFuel(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int current = this.getCurrentFuel(stack);
        if (current <= 0) {
            return 0;
        }
        return Math.max(1, Math.round((float)current * 13.0f / (float)this.capacitySupplier.get().intValue()));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        if (this.getCurrentFuel(stack) <= 0) {
            return 0;
        }
        SimpleFluidContent content = stack.get(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get());
        if (content != null && !content.isEmpty()) {
            int color = FluidUtils.getAverageFluidColor(content.getFluid());
            return color != -1 ? (0xFF000000 | color) : 0xFF55FF55;
        }
        return 0;
    }

    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged;
    }
}

