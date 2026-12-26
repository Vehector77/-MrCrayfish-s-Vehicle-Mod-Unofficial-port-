package com.mrcrayfish.vehicle.util;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Adapts a legacy {@link FluidTank} to NeoForge 26.2's {@link ResourceHandler} for {@link FluidResource}.
 */
public class LegacyFluidTankResourceHandler extends SnapshotJournal<FluidStack> implements ResourceHandler<FluidResource> {
    private final FluidTank tank;

    public LegacyFluidTankResourceHandler(FluidTank tank) {
        this.tank = tank;
    }

    @Override
    protected FluidStack createSnapshot() {
        return this.tank.getFluid().copy();
    }

    @Override
    protected void revertToSnapshot(FluidStack snapshot) {
        this.tank.setFluid(snapshot);
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        return FluidResource.of(this.tank.getFluid());
    }

    @Override
    public long getAmountAsLong(int index) {
        return this.tank.getFluidAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return this.tank.getCapacity();
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return resource.isEmpty() || this.tank.isFluidValid(resource.toStack(1));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        FluidStack stack = resource.toStack(amount);
        int simulated = this.tank.fill(stack, IFluidHandler.FluidAction.SIMULATE);
        if (simulated > 0) {
            this.updateSnapshots(transaction);
            return this.tank.fill(resource.toStack(simulated), IFluidHandler.FluidAction.EXECUTE);
        }
        return 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        FluidStack current = this.tank.getFluid();
        if (current.isEmpty() || !resource.matches(current)) {
            return 0;
        }
        int drained = Math.min(amount, current.getAmount());
        if (drained > 0) {
            this.updateSnapshots(transaction);
            return this.tank.drain(drained, IFluidHandler.FluidAction.EXECUTE).getAmount();
        }
        return 0;
    }
}
