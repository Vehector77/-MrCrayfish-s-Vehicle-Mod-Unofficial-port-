package com.mrcrayfish.vehicle.fabric.fluid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Objects;

public class FluidStack {
    public static final FluidStack EMPTY = new FluidStack(Fluids.EMPTY, 0);

    public static final Codec<FluidStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("id").forGetter(FluidStack::getFluid),
            Codec.INT.optionalFieldOf("amount", 0).forGetter(FluidStack::getAmount)
    ).apply(instance, FluidStack::new));

    public static final Codec<FluidStack> OPTIONAL_CODEC = CODEC;

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.FLUID), FluidStack::getFluid,
            ByteBufCodecs.VAR_INT, FluidStack::getAmount,
            FluidStack::new
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> OPTIONAL_STREAM_CODEC = STREAM_CODEC;

    private Fluid fluid;
    private int amount;

    public FluidStack(Fluid fluid, int amount) {
        this.fluid = fluid == null ? Fluids.EMPTY : fluid;
        this.amount = Math.max(0, amount);
        if (this.fluid == Fluids.EMPTY) {
            this.amount = 0;
        }
    }

    public Fluid getFluid() {
        return this.isEmpty() ? Fluids.EMPTY : this.fluid;
    }

    public int getAmount() {
        return this.isEmpty() ? 0 : this.amount;
    }

    public void setAmount(int amount) {
        this.amount = Math.max(0, amount);
        if (this.amount == 0) {
            this.fluid = Fluids.EMPTY;
        }
    }

    public void grow(int amount) {
        this.setAmount(this.amount + amount);
    }

    public void shrink(int amount) {
        this.setAmount(this.amount - amount);
    }

    public boolean isEmpty() {
        return this.fluid == Fluids.EMPTY || this.amount <= 0;
    }

    public FluidStack copy() {
        return this.isEmpty() ? EMPTY : new FluidStack(this.fluid, this.amount);
    }

    public FluidStack copyWithAmount(int amount) {
        if (this.isEmpty() || amount <= 0) {
            return EMPTY;
        }
        return new FluidStack(this.fluid, amount);
    }

    public FluidVariant toVariant() {
        return this.isEmpty() ? FluidVariant.blank() : FluidVariant.of(this.fluid);
    }

    public Component getHoverName() {
        return FluidVariantAttributes.getName(this.toVariant());
    }

    public static boolean isSameFluid(FluidStack a, FluidStack b) {
        return a.getFluid() == b.getFluid();
    }

    public static boolean isSameFluidSameComponents(FluidStack a, FluidStack b) {
        return a.getFluid() == b.getFluid();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FluidStack other)) return false;
        return this.getAmount() == other.getAmount() && this.getFluid() == other.getFluid();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getFluid(), this.getAmount());
    }
}
