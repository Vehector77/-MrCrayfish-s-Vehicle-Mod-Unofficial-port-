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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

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

    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        ResourceHandler<FluidResource> blockHandler;
        BlockEntity tileEntity = context.getLevel().getBlockEntity(context.getClickedPos());
        if (tileEntity != null && context.getPlayer() != null && (blockHandler = context.getLevel().getCapability(Capabilities.Fluid.BLOCK, context.getClickedPos(), context.getClickedFace())) != null) {
            SimpleFluidContent content = stack.getOrDefault(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY);
            FluidStack current = content.copy();
            int cap = this.getCapacity();
            if (context.getPlayer().isCrouching()) {
                int space = Math.max(0, cap - current.getAmount());
                int toDrain = Math.min(space, this.getFillRate());
                if (toDrain > 0 && blockHandler.size() > 0) {
                    FluidResource res = current.isEmpty() ? blockHandler.getResource(0) : FluidResource.of(current);
                    if (!res.isEmpty()) {
                        try (Transaction tx = Transaction.openRoot()) {
                            int extracted = blockHandler.extract(res, toDrain, tx);
                            if (extracted > 0) {
                                tx.commit();
                                FluidStack updated = current.isEmpty() ? res.toStack(extracted) : current.copyWithAmount(current.getAmount() + extracted);
                                stack.set(com.mrcrayfish.vehicle.init.ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(updated));
                            }
                        }
                    }
                }
            } else if (!current.isEmpty()) {
                int toInsert = Math.min(current.getAmount(), this.getFillRate());
                if (toInsert > 0) {
                    try (Transaction tx = Transaction.openRoot()) {
                        int inserted = blockHandler.insert(FluidResource.of(current), toInsert, tx);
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
        return super.onItemUseFirst(stack, context);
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
            var fm = net.minecraft.client.Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(content.getFluid().defaultFluidState());
            int color = fm.fluidTintSource() != null ? fm.fluidTintSource().color(content.getFluid().defaultFluidState()) : -1;
            if (color == -1) {
                color = FluidUtils.getAverageFluidColor(content.getFluid());
            }
            return color != -1 ? (0xFF000000 | color) : 0xFF55FF55;
        }
        return 0;
    }

    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged;
    }
}

