package com.mrcrayfish.vehicle.tileentity;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.block.FluidMixerBlock;
import com.mrcrayfish.vehicle.crafting.FluidExtractorRecipe;
import com.mrcrayfish.vehicle.init.ModRecipeTypes;
import com.mrcrayfish.vehicle.init.ModTileEntities;
import com.mrcrayfish.vehicle.inventory.container.FluidExtractorContainer;
import com.mrcrayfish.vehicle.tileentity.TileFluidHandlerSynced;
import com.mrcrayfish.vehicle.util.InventoryUtil;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class FluidExtractorTileEntity
extends TileFluidHandlerSynced
implements Container,
MenuProvider,
Nameable {
    private NonNullList<ItemStack> inventory = NonNullList.withSize((int)7, ItemStack.EMPTY);
    private static final int SLOT_FUEL_SOURCE = 0;
    public static final int SLOT_FLUID_SOURCE = 1;
    private FluidExtractorRecipe currentRecipe = null;
    private int remainingFuel;
    private int fuelMaxProgress;
    private int extractionProgress;
    private int capacity;
    private boolean extracting;
    private String customName;
    protected final ContainerData fluidExtractorData = new ContainerData(){

        public int get(int index) {
            switch (index) {
                case 0: {
                    return FluidExtractorTileEntity.this.extractionProgress;
                }
                case 1: {
                    return FluidExtractorTileEntity.this.remainingFuel;
                }
                case 2: {
                    return FluidExtractorTileEntity.this.fuelMaxProgress;
                }
                case 3: {
                    return BuiltInRegistries.FLUID.getKey(FluidExtractorTileEntity.this.tank.getFluid().getFluid()).hashCode();
                }
                case 4: {
                    return FluidExtractorTileEntity.this.tank.getFluidAmount();
                }
            }
            return 0;
        }

        public void set(int index, int value) {
            switch (index) {
                case 0: {
                    FluidExtractorTileEntity.this.extractionProgress = value;
                    break;
                }
                case 1: {
                    FluidExtractorTileEntity.this.remainingFuel = value;
                    break;
                }
                case 2: {
                    FluidExtractorTileEntity.this.fuelMaxProgress = value;
                    break;
                }
                case 3: {
                    FluidExtractorTileEntity.this.updateFluid(FluidExtractorTileEntity.this.tank, value);
                    break;
                }
                case 4: {
                    if (FluidExtractorTileEntity.this.tank.isEmpty() && FluidExtractorTileEntity.this.tank.getFluid().getFluid() == Fluids.EMPTY) break;
                    FluidExtractorTileEntity.this.tank.getFluid().setAmount(value);
                }
            }
        }

        public int getCount() {
            return 5;
        }
    };

    public FluidExtractorTileEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModTileEntities.FLUID_EXTRACTOR.get(), pos, state, (Integer)Config.SERVER.extractorCapacity.get(), stack -> true);
        this.capacity = (Integer)Config.SERVER.extractorCapacity.get();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FluidExtractorTileEntity blockEntity) {
        if (blockEntity.level != null && !blockEntity.level.isClientSide()) {
            ItemStack source = blockEntity.getItem(1);
            ItemStack fuel = blockEntity.getItem(0);
            if (blockEntity.currentRecipe == null && !source.isEmpty()) {
                blockEntity.currentRecipe = blockEntity.getRecipe().orElse(null);
            } else if (source.isEmpty()) {
                blockEntity.currentRecipe = null;
                blockEntity.extractionProgress = 0;
            }
            blockEntity.updateFuel(source, fuel);
            if (blockEntity.remainingFuel > 0 && blockEntity.canFillWithFluid(source)) {
                blockEntity.setExtracting(true);
                if (blockEntity.extractionProgress++ == (Integer)Config.SERVER.extractorExtractTime.get()) {
                    blockEntity.tank.fill(blockEntity.currentRecipe.getResult().createStack(), IFluidHandler.FluidAction.EXECUTE);
                    blockEntity.extractionProgress = 0;
                    blockEntity.shrinkItem(1);
                    blockEntity.currentRecipe = null;
                }
            } else {
                blockEntity.extractionProgress = 0;
                blockEntity.setExtracting(false);
            }
            if (blockEntity.remainingFuel > 0) {
                --blockEntity.remainingFuel;
                blockEntity.updateFuel(source, fuel);
                if (blockEntity.remainingFuel == 0) {
                    blockEntity.setExtracting(false);
                }
            }
        }
    }

    private void updateFuel(ItemStack source, ItemStack fuel) {
        if (!fuel.isEmpty() && this.remainingFuel == 0 && this.canFillWithFluid(source)) {
            this.remainingFuel = this.fuelMaxProgress = fuel.getBurnTime(RecipeType.SMELTING, this.level.fuelValues());
            this.shrinkItem(0);
        }
    }

    private boolean canFillWithFluid(ItemStack stack) {
        return this.currentRecipe != null && this.currentRecipe.getIngredient().getItem() == stack.getItem() && this.tank.getFluidAmount() < this.tank.getCapacity() && (this.tank.isEmpty() || this.tank.getFluid().getFluid() == this.currentRecipe.getResult().getFluid()) && this.tank.getFluidAmount() + this.currentRecipe.getResult().getAmount() <= this.tank.getCapacity();
    }

    @OnlyIn(value=Dist.CLIENT)
    public boolean canExtract() {
        ItemStack ingredient = this.getItem(1);
        if (!ingredient.isEmpty()) {
            if (this.currentRecipe == null) {
                this.currentRecipe = this.getRecipe().orElse(null);
            }
        } else {
            this.currentRecipe = null;
        }
        return this.canFillWithFluid(ingredient) && this.remainingFuel >= 0;
    }

    @OnlyIn(value=Dist.CLIENT)
    public FluidExtractorRecipe getCurrentRecipe() {
        return this.currentRecipe;
    }

    public FluidStack getFluidStackTank() {
        return this.tank.getFluid();
    }

    public int getCapacity() {
        return this.capacity;
    }

    public int getContainerSize() {
        return 2;
    }

    public boolean isEmpty() {
        for (ItemStack stack : this.inventory) {
            if (stack.isEmpty()) continue;
            return false;
        }
        return true;
    }

    public ItemStack getItem(int index) {
        return (ItemStack)this.inventory.get(index);
    }

    public ItemStack removeItem(int index, int count) {
        ItemStack stack = ContainerHelper.removeItem(this.inventory, (int)index, (int)count);
        if (!stack.isEmpty()) {
            this.setChanged();
        }
        return stack;
    }

    public ItemStack removeItemNoUpdate(int index) {
        return ContainerHelper.takeItem(this.inventory, (int)index);
    }

    public void setItem(int index, ItemStack stack) {
        this.inventory.set(index, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    public boolean stillValid(Player player) {
        return this.level.getBlockEntity(this.worldPosition) == this && player.distanceToSqr((double)this.worldPosition.getX() + 0.5, (double)this.worldPosition.getY() + 0.5, (double)this.worldPosition.getZ() + 0.5) <= 64.0;
    }

    public boolean canPlaceItem(int index, ItemStack stack) {
        if (index == 0) {
            return this.level != null && stack.getBurnTime(RecipeType.SMELTING, this.level.fuelValues()) > 0;
        }
        if (index == 1) {
            return this.isValidIngredient(stack);
        }
        return false;
    }

    public void clearContent() {
        this.inventory.clear();
    }

    public int getExtractionProgress() {
        return this.fluidExtractorData.get(0);
    }

    public int getRemainingFuel() {
        return this.fluidExtractorData.get(1);
    }

    public int getFuelMaxProgress() {
        return this.fluidExtractorData.get(2);
    }

    public int getFluidLevel() {
        return this.fluidExtractorData.get(4);
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        this.extractionProgress = input.getIntOr("ExtractionProgress", 0);
        this.remainingFuel = input.getIntOr("RemainingFuel", 0);
        this.fuelMaxProgress = input.getIntOr("FuelMaxProgress", 0);
        this.inventory = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.inventory);
        this.customName = input.getStringOr("CustomName", "");
        if (this.customName.isEmpty()) this.customName = null;
    }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("ExtractionProgress", this.extractionProgress);
        output.putInt("RemainingFuel", this.remainingFuel);
        output.putInt("FuelMaxProgress", this.fuelMaxProgress);
        ContainerHelper.saveAllItems(output, this.inventory);
        if (this.hasCustomName()) {
            output.putString("CustomName", this.customName);
        }
    }

    public Component getName() {
        return this.getDisplayName();
    }

    public boolean hasCustomName() {
        return this.customName != null && !this.customName.isEmpty();
    }

    public Component getDisplayName() {
        return this.hasCustomName() ? Component.literal((String)this.customName) : Component.translatable((String)"container.fluid_extractor");
    }

    private void shrinkItem(int index) {
        ItemStack stack = this.getItem(index);
        stack.shrink(1);
        if (stack.isEmpty()) {
            this.setItem(index, ItemStack.EMPTY);
        }
    }

    @Nullable
    public AbstractContainerMenu createMenu(int windowId, Inventory playerInventory, Player playerEntity) {
        return new FluidExtractorContainer(windowId, (Container)playerInventory, this);
    }

    public ContainerData getFluidExtractorData() {
        return this.fluidExtractorData;
    }

    public void updateFluid(FluidTank tank, int fluidHash) {
        Optional<Fluid> optional = BuiltInRegistries.FLUID.stream().filter(fluid -> BuiltInRegistries.FLUID.getKey(fluid).hashCode() == fluidHash).findFirst();
        optional.ifPresent(fluid -> tank.setFluid(new FluidStack(fluid, tank.getFluidAmount())));
    }

    public Optional<FluidExtractorRecipe> getRecipe() {
        if (this.level instanceof ServerLevel serverLevel) {
            return serverLevel.recipeAccess().getRecipeFor(ModRecipeTypes.FLUID_EXTRACTOR.get(), new SingleRecipeInput(this.getItem(1)), serverLevel).map(RecipeHolder::value);
        }
        if (this.level != null && this.level.isClientSide()) {
            return com.mrcrayfish.vehicle.client.ClientRecipes.getFluidExtractorRecipes().stream()
                    .filter(r -> r.matches(new SingleRecipeInput(this.getItem(1)), this.level))
                    .findFirst();
        }
        return Optional.empty();
    }

    public boolean isValidIngredient(ItemStack ingredient) {
        if (this.level instanceof ServerLevel serverLevel) {
            return serverLevel.recipeAccess().getRecipes().stream()
                    .map(RecipeHolder::value)
                    .filter(FluidExtractorRecipe.class::isInstance)
                    .map(FluidExtractorRecipe.class::cast)
                    .anyMatch(recipe -> InventoryUtil.areItemStacksEqualIgnoreCount(ingredient, recipe.getIngredient()));
        }
        if (this.level != null && this.level.isClientSide()) {
            return com.mrcrayfish.vehicle.client.ClientRecipes.getFluidExtractorRecipes().stream()
                    .anyMatch(recipe -> InventoryUtil.areItemStacksEqualIgnoreCount(ingredient, recipe.getIngredient()));
        }
        return false;
    }

    private void setExtracting(boolean state) {
        if (this.extracting != state) {
            this.extracting = state;
            this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(FluidMixerBlock.ENABLED, Boolean.valueOf(state)), 3);
        }
    }
}

