package com.mrcrayfish.vehicle.fabric.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.function.Predicate;

public class FluidTank {
    public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L; // 81

    protected FluidStack fluid = FluidStack.EMPTY;
    protected int capacity;
    protected Predicate<FluidStack> validator;
    private final FabricStorage storageView = new FabricStorage();

    public FluidTank(int capacity) {
        this(capacity, e -> true);
    }

    public FluidTank(int capacity, Predicate<FluidStack> validator) {
        this.capacity = capacity;
        this.validator = validator;
    }

    public FluidTank setCapacity(int capacity) {
        this.capacity = capacity;
        return this;
    }

    public FluidTank setValidator(Predicate<FluidStack> validator) {
        if (validator != null) {
            this.validator = validator;
        }
        return this;
    }

    public boolean isFluidValid(FluidStack stack) {
        return this.validator.test(stack);
    }

    public int getCapacity() {
        return this.capacity;
    }

    public FluidStack getFluid() {
        return this.fluid;
    }

    public void setFluid(FluidStack stack) {
        this.fluid = stack == null ? FluidStack.EMPTY : stack;
        this.onContentsChanged();
    }

    public int getFluidAmount() {
        return this.fluid.getAmount();
    }

    public boolean isEmpty() {
        return this.fluid.isEmpty();
    }

    public int getSpace() {
        return Math.max(0, this.capacity - this.fluid.getAmount());
    }

    public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
        if (resource.isEmpty() || !this.isFluidValid(resource)) {
            return 0;
        }
        if (action.simulate()) {
            if (this.fluid.isEmpty()) {
                return Math.min(this.capacity, resource.getAmount());
            }
            if (!FluidStack.isSameFluidSameComponents(this.fluid, resource)) {
                return 0;
            }
            return Math.min(this.capacity - this.fluid.getAmount(), resource.getAmount());
        }
        if (this.fluid.isEmpty()) {
            this.fluid = resource.copyWithAmount(Math.min(this.capacity, resource.getAmount()));
            this.onContentsChanged();
            return this.fluid.getAmount();
        }
        if (!FluidStack.isSameFluidSameComponents(this.fluid, resource)) {
            return 0;
        }
        int filled = this.capacity - this.fluid.getAmount();
        if (resource.getAmount() < filled) {
            this.fluid.grow(resource.getAmount());
            filled = resource.getAmount();
        } else {
            this.fluid.setAmount(this.capacity);
        }
        if (filled > 0) {
            this.onContentsChanged();
        }
        return filled;
    }

    public FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) {
        if (resource.isEmpty() || !FluidStack.isSameFluidSameComponents(resource, this.fluid)) {
            return FluidStack.EMPTY;
        }
        return this.drain(resource.getAmount(), action);
    }

    public FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) {
        if (this.fluid.isEmpty() || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        int drained = Math.min(this.fluid.getAmount(), maxDrain);
        FluidStack stack = this.fluid.copyWithAmount(drained);
        if (action.execute() && drained > 0) {
            this.fluid.shrink(drained);
            if (this.fluid.getAmount() <= 0) {
                this.fluid = FluidStack.EMPTY;
            }
            this.onContentsChanged();
        }
        return stack;
    }

    public void serialize(ValueOutput output) {
        if (!this.fluid.isEmpty()) {
            output.store("Fluid", FluidStack.CODEC, this.fluid);
        }
    }

    public void deserialize(ValueInput input) {
        this.fluid = input.read("Fluid", FluidStack.CODEC).orElse(FluidStack.EMPTY);
    }

    protected void onContentsChanged() {
    }

    public Storage<FluidVariant> toStorage() {
        return this.storageView;
    }

    private class FabricStorage extends SnapshotParticipant<FluidStack> implements SingleSlotStorage<FluidVariant> {
        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank() || maxAmount <= 0) return 0;
            int mb = (int) Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
            if (mb <= 0) return 0;
            FluidStack stack = new FluidStack(resource.getFluid(), mb);
            if (!FluidTank.this.isFluidValid(stack)) return 0;
            if (!FluidTank.this.fluid.isEmpty() && !FluidStack.isSameFluid(FluidTank.this.fluid, stack)) return 0;
            int insertedMb = Math.min(FluidTank.this.getSpace(), mb);
            if (insertedMb <= 0) return 0;
            this.updateSnapshots(transaction);
            FluidTank.this.fill(stack.copyWithAmount(insertedMb), IFluidHandler.FluidAction.EXECUTE);
            return (long) insertedMb * DROPLETS_PER_MB;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank() || maxAmount <= 0 || FluidTank.this.isEmpty()) return 0;
            if (!FluidTank.this.fluid.toVariant().equals(resource)) return 0;
            int mb = (int) Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
            if (mb <= 0) return 0;
            int extractedMb = Math.min(FluidTank.this.getFluidAmount(), mb);
            if (extractedMb <= 0) return 0;
            this.updateSnapshots(transaction);
            FluidTank.this.drain(extractedMb, IFluidHandler.FluidAction.EXECUTE);
            return (long) extractedMb * DROPLETS_PER_MB;
        }

        @Override
        public boolean isResourceBlank() {
            return FluidTank.this.isEmpty();
        }

        @Override
        public FluidVariant getResource() {
            return FluidTank.this.fluid.toVariant();
        }

        @Override
        public long getAmount() {
            return (long) FluidTank.this.getFluidAmount() * DROPLETS_PER_MB;
        }

        @Override
        public long getCapacity() {
            return (long) FluidTank.this.getCapacity() * DROPLETS_PER_MB;
        }

        @Override
        protected FluidStack createSnapshot() {
            return FluidTank.this.fluid.copy();
        }

        @Override
        protected void readSnapshot(FluidStack snapshot) {
            FluidTank.this.fluid = snapshot.copy();
        }

        @Override
        protected void onFinalCommit() {
            FluidTank.this.onContentsChanged();
        }
    }
}
