package com.mrcrayfish.vehicle.fabric.fluid;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;

import java.util.Objects;

public class SimpleFluidContent {
    public static final SimpleFluidContent EMPTY = new SimpleFluidContent(FluidStack.EMPTY);

    public static final Codec<SimpleFluidContent> CODEC = FluidStack.CODEC.xmap(
            stack -> stack.isEmpty() ? EMPTY : new SimpleFluidContent(stack),
            SimpleFluidContent::copy
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SimpleFluidContent> STREAM_CODEC = FluidStack.STREAM_CODEC.map(
            stack -> stack.isEmpty() ? EMPTY : new SimpleFluidContent(stack),
            SimpleFluidContent::copy
    );

    private final FluidStack fluidStack;

    private SimpleFluidContent(FluidStack stack) {
        this.fluidStack = stack.copy();
    }

    public static SimpleFluidContent copyOf(FluidStack stack) {
        return stack.isEmpty() ? EMPTY : new SimpleFluidContent(stack);
    }

    public FluidStack copy() {
        return this.fluidStack.copy();
    }

    public Fluid getFluid() {
        return this.fluidStack.getFluid();
    }

    public int getAmount() {
        return this.fluidStack.getAmount();
    }

    public boolean isEmpty() {
        return this.fluidStack.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SimpleFluidContent other)) return false;
        return Objects.equals(this.fluidStack, other.fluidStack);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.fluidStack);
    }
}
