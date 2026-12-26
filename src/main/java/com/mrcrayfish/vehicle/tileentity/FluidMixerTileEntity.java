package com.mrcrayfish.vehicle.tileentity;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.block.FluidMixerBlock;
import com.mrcrayfish.vehicle.crafting.FluidEntry;
import com.mrcrayfish.vehicle.crafting.FluidMixerRecipe;
import com.mrcrayfish.vehicle.init.ModFluids;
import com.mrcrayfish.vehicle.init.ModRecipeTypes;
import com.mrcrayfish.vehicle.init.ModTileEntities;
import com.mrcrayfish.vehicle.inventory.container.FluidMixerContainer;
import com.mrcrayfish.vehicle.tileentity.IFluidTankWriter;
import com.mrcrayfish.vehicle.tileentity.TileEntitySynced;
import com.mrcrayfish.vehicle.util.InventoryUtil;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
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

public class FluidMixerTileEntity
extends TileEntitySynced
implements Container,
MenuProvider,
IFluidTankWriter {
    private NonNullList<ItemStack> inventory = NonNullList.withSize((int)7, ItemStack.EMPTY);
    private FluidTank tankBlaze;
    private FluidTank tankEnderSap;
    private FluidTank tankFuelium;
    private static final int SLOT_FUEL = 0;
    public static final int SLOT_INGREDIENT = 1;
    private FluidMixerRecipe currentRecipe;
    private int remainingFuel;
    private int fuelMaxProgress;
    private int extractionProgress;
    private boolean mixing;
    private String customName;
    protected final ContainerData fluidMixerData;

    public FluidMixerTileEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)ModTileEntities.FLUID_MIXER.get(), pos, state);
        this.tankBlaze = new FluidTank(((Integer)Config.SERVER.mixerInputCapacity.get()).intValue(), this::isValidFluid);
        this.tankEnderSap = new FluidTank(((Integer)Config.SERVER.mixerInputCapacity.get()).intValue(), this::isValidFluid);
        this.tankFuelium = new FluidTank(((Integer)Config.SERVER.mixerOutputCapacity.get()).intValue(), stack -> stack.getFluid() == ModFluids.FUELIUM.get());
        this.currentRecipe = null;
        this.mixing = false;
        this.fluidMixerData = new ContainerData(){

            public int get(int index) {
                switch (index) {
                    case 0: {
                        return FluidMixerTileEntity.this.extractionProgress;
                    }
                    case 1: {
                        return FluidMixerTileEntity.this.remainingFuel;
                    }
                    case 2: {
                        return FluidMixerTileEntity.this.fuelMaxProgress;
                    }
                    case 3: {
                        return FluidMixerTileEntity.this.tankBlaze.getFluidAmount();
                    }
                    case 4: {
                        return FluidMixerTileEntity.this.tankEnderSap.getFluidAmount();
                    }
                    case 5: {
                        return FluidMixerTileEntity.this.tankFuelium.getFluidAmount();
                    }
                    case 6: {
                        return BuiltInRegistries.FLUID.getKey(FluidMixerTileEntity.this.tankBlaze.getFluid().getFluid()).hashCode();
                    }
                    case 7: {
                        return BuiltInRegistries.FLUID.getKey(FluidMixerTileEntity.this.tankEnderSap.getFluid().getFluid()).hashCode();
                    }
                    case 8: {
                        return BuiltInRegistries.FLUID.getKey(FluidMixerTileEntity.this.tankFuelium.getFluid().getFluid()).hashCode();
                    }
                }
                return 0;
            }

            public void set(int index, int value) {
                switch (index) {
                    case 0: {
                        FluidMixerTileEntity.this.extractionProgress = value;
                        break;
                    }
                    case 1: {
                        FluidMixerTileEntity.this.remainingFuel = value;
                        break;
                    }
                    case 2: {
                        FluidMixerTileEntity.this.fuelMaxProgress = value;
                        break;
                    }
                    case 3: {
                        if (FluidMixerTileEntity.this.tankBlaze.isEmpty() && FluidMixerTileEntity.this.tankBlaze.getFluid().getFluid() == Fluids.EMPTY) break;
                        FluidMixerTileEntity.this.tankBlaze.getFluid().setAmount(value);
                        break;
                    }
                    case 4: {
                        if (FluidMixerTileEntity.this.tankEnderSap.isEmpty() && FluidMixerTileEntity.this.tankEnderSap.getFluid().getFluid() == Fluids.EMPTY) break;
                        FluidMixerTileEntity.this.tankEnderSap.getFluid().setAmount(value);
                        break;
                    }
                    case 5: {
                        if (FluidMixerTileEntity.this.tankFuelium.isEmpty() && FluidMixerTileEntity.this.tankFuelium.getFluid().getFluid() == Fluids.EMPTY) break;
                        FluidMixerTileEntity.this.tankFuelium.getFluid().setAmount(value);
                        break;
                    }
                    case 6: {
                        FluidMixerTileEntity.this.updateFluid(FluidMixerTileEntity.this.tankBlaze, value);
                        break;
                    }
                    case 7: {
                        FluidMixerTileEntity.this.updateFluid(FluidMixerTileEntity.this.tankEnderSap, value);
                        break;
                    }
                    case 8: {
                        FluidMixerTileEntity.this.updateFluid(FluidMixerTileEntity.this.tankFuelium, value);
                    }
                }
            }

            public int getCount() {
                return 9;
            }
        };
    }

    public int getContainerSize() {
        return 7;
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

    public static void serverTick(Level level, BlockPos pos, BlockState state, FluidMixerTileEntity blockEntity) {
        if (blockEntity.level != null && !blockEntity.level.isClientSide()) {
            ItemStack ingredient = blockEntity.getItem(1);
            ItemStack fuel = blockEntity.getItem(0);
            if (blockEntity.currentRecipe == null && !ingredient.isEmpty()) {
                blockEntity.currentRecipe = blockEntity.getRecipe().orElse(null);
            } else if (!blockEntity.canMix(blockEntity.currentRecipe)) {
                blockEntity.currentRecipe = null;
                blockEntity.extractionProgress = 0;
            }
            if (blockEntity.canMix(blockEntity.currentRecipe)) {
                blockEntity.updateFuel(fuel);
                if (blockEntity.remainingFuel > 0) {
                    blockEntity.setMixing(true);
                    if (blockEntity.extractionProgress++ == (Integer)Config.SERVER.mixerMixTime.get()) {
                        FluidMixerRecipe recipe = blockEntity.currentRecipe;
                        blockEntity.tankFuelium.fill(recipe.getResult().createStack(), IFluidHandler.FluidAction.EXECUTE);
                        blockEntity.tankBlaze.drain(recipe.getFluidAmount(blockEntity.tankBlaze.getFluid().getFluid()), IFluidHandler.FluidAction.EXECUTE);
                        blockEntity.tankEnderSap.drain(recipe.getFluidAmount(blockEntity.tankEnderSap.getFluid().getFluid()), IFluidHandler.FluidAction.EXECUTE);
                        blockEntity.shrinkItem(1);
                        blockEntity.extractionProgress = 0;
                        blockEntity.currentRecipe = null;
                    }
                } else {
                    blockEntity.extractionProgress = 0;
                    blockEntity.setMixing(false);
                }
            } else {
                blockEntity.extractionProgress = 0;
                blockEntity.setMixing(false);
            }
            if (blockEntity.remainingFuel > 0) {
                --blockEntity.remainingFuel;
                blockEntity.updateFuel(fuel);
                if (blockEntity.remainingFuel == 0) {
                    blockEntity.setMixing(false);
                }
            }
        }
    }

    private void updateFuel(ItemStack fuel) {
        if (!fuel.isEmpty() && this.level != null && fuel.getBurnTime(RecipeType.SMELTING, this.level.fuelValues()) > 0 && this.remainingFuel == 0 && this.canMix(this.currentRecipe)) {
            this.remainingFuel = this.fuelMaxProgress = fuel.getBurnTime(RecipeType.SMELTING, this.level.fuelValues());
            this.shrinkItem(0);
        }
    }

    @OnlyIn(value=Dist.CLIENT)
    public boolean canMix() {
        ItemStack ingredient = this.getItem(1);
        if (!(ingredient.isEmpty() || this.tankBlaze.getFluid().isEmpty() || this.tankEnderSap.getFluid().isEmpty())) {
            if (this.currentRecipe == null) {
                this.currentRecipe = this.getRecipe().orElse(null);
            }
        } else {
            this.currentRecipe = null;
        }
        return this.currentRecipe != null && this.canMix(this.currentRecipe) && this.remainingFuel >= 0;
    }

    private void shrinkItem(int index) {
        ItemStack stack = this.getItem(index);
        stack.shrink(1);
        if (stack.isEmpty()) {
            this.setItem(index, ItemStack.EMPTY);
        }
    }

    private boolean canMix(@Nullable FluidMixerRecipe recipe) {
        if (recipe == null) {
            return false;
        }
        ItemStack ingredient = this.getItem(1);
        if (ingredient.getItem() != recipe.getIngredient().getItem()) {
            return false;
        }
        if (this.tankBlaze.getFluid().isEmpty()) {
            return false;
        }
        if (this.tankEnderSap.getFluid().isEmpty()) {
            return false;
        }
        if (this.tankBlaze.getFluidAmount() < recipe.getFluidAmount(this.tankBlaze.getFluid().getFluid())) {
            return false;
        }
        if (this.tankEnderSap.getFluidAmount() < recipe.getFluidAmount(this.tankEnderSap.getFluid().getFluid())) {
            return false;
        }
        if (this.tankFuelium.getFluidAmount() >= this.tankFuelium.getCapacity()) {
            return false;
        }
        return this.tankFuelium.getFluidAmount() + recipe.getResult().getAmount() <= this.tankFuelium.getCapacity();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.inventory = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.inventory);
        this.customName = input.getStringOr("CustomName", "");
        if (this.customName.isEmpty()) this.customName = null;
        input.child("TankBlaze").ifPresent(this.tankBlaze::deserialize);
        input.child("TankEnderSap").ifPresent(this.tankEnderSap::deserialize);
        input.child("TankFuelium").ifPresent(this.tankFuelium::deserialize);
        this.remainingFuel = input.getIntOr("RemainingFuel", 0);
        this.fuelMaxProgress = input.getIntOr("FuelMaxProgress", 0);
        this.extractionProgress = input.getIntOr("ExtractionProgress", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.inventory);
        if (this.hasCustomName()) {
            output.putString("CustomName", this.customName);
        }
        this.tankBlaze.serialize(output.child("TankBlaze"));
        this.tankEnderSap.serialize(output.child("TankEnderSap"));
        this.tankFuelium.serialize(output.child("TankFuelium"));
        output.putInt("RemainingFuel", this.remainingFuel);
        output.putInt("FuelMaxProgress", this.fuelMaxProgress);
        output.putInt("ExtractionProgress", this.extractionProgress);
    }

    @Override
    public void writeTanks(net.minecraft.core.HolderLookup.Provider registries, CompoundTag compound) {
        TagValueOutput outBlaze = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        this.tankBlaze.serialize(outBlaze);
        compound.put("TankBlaze", outBlaze.buildResult());
        TagValueOutput outSap = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        this.tankEnderSap.serialize(outSap);
        compound.put("TankEnderSap", outSap.buildResult());
        TagValueOutput outFuel = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        this.tankFuelium.serialize(outFuel);
        compound.put("TankFuelium", outFuel.buildResult());
    }

    @Override
    public boolean areTanksEmpty() {
        return this.tankBlaze.isEmpty() && this.tankEnderSap.isEmpty() && this.tankFuelium.isEmpty();
    }

    private String getName() {
        return this.hasCustomName() ? this.customName : "container.fluid_mixer";
    }

    public boolean hasCustomName() {
        return this.customName != null && !this.customName.isEmpty();
    }

    public Component getDisplayName() {
        return this.hasCustomName() ? Component.literal((String)this.getName()) : Component.translatable((String)this.getName());
    }

    @Nullable
    public FluidStack getBlazeFluidStack() {
        return this.tankBlaze.getFluid();
    }

    @Nullable
    public FluidStack getEnderSapFluidStack() {
        return this.tankEnderSap.getFluid();
    }

    @Nullable
    public FluidStack getFueliumFluidStack() {
        return this.tankFuelium.getFluid();
    }

    public int getExtractionProgress() {
        return this.fluidMixerData.get(0);
    }

    public int getRemainingFuel() {
        return this.fluidMixerData.get(1);
    }

    public int getFuelMaxProgress() {
        return this.fluidMixerData.get(2);
    }

    public int getBlazeLevel() {
        return this.fluidMixerData.get(3);
    }

    public int getEnderSapLevel() {
        return this.fluidMixerData.get(4);
    }

    public int getFueliumLevel() {
        return this.fluidMixerData.get(5);
    }

    @Nullable
    public AbstractContainerMenu createMenu(int windowId, Inventory playerInventory, Player playerEntity) {
        return new FluidMixerContainer(windowId, playerInventory, this);
    }

    public ContainerData getFluidMixerData() {
        return this.fluidMixerData;
    }

    public void updateFluid(FluidTank tank, int fluidHash) {
        Optional<Fluid> optional = BuiltInRegistries.FLUID.stream().filter(fluid -> BuiltInRegistries.FLUID.getKey(fluid).hashCode() == fluidHash).findFirst();
        optional.ifPresent(fluid -> tank.setFluid(new FluidStack(fluid, tank.getFluidAmount())));
    }

    public Optional<FluidMixerRecipe> getRecipe() {
        FluidMixerRecipe.FluidMixerInput input = new FluidMixerRecipe.FluidMixerInput(this.getItem(1), this.tankEnderSap.getFluid().getFluid(), this.tankBlaze.getFluid().getFluid());
        if (this.level instanceof ServerLevel serverLevel) {
            return serverLevel.recipeAccess().getRecipeFor(ModRecipeTypes.FLUID_MIXER.get(), input, serverLevel).map(RecipeHolder::value);
        }
        if (this.level != null && this.level.isClientSide()) {
            return com.mrcrayfish.vehicle.client.ClientRecipes.getFluidMixerRecipes().stream()
                    .filter(r -> r.matches(input, this.level))
                    .findFirst();
        }
        return Optional.empty();
    }

    private boolean isValidIngredient(ItemStack ingredient) {
        if (this.level instanceof ServerLevel serverLevel) {
            return serverLevel.recipeAccess().getRecipes().stream()
                    .map(RecipeHolder::value)
                    .filter(FluidMixerRecipe.class::isInstance)
                    .map(FluidMixerRecipe.class::cast)
                    .anyMatch(recipe -> InventoryUtil.areItemStacksEqualIgnoreCount(ingredient, recipe.getIngredient()));
        }
        if (this.level != null && this.level.isClientSide()) {
            return com.mrcrayfish.vehicle.client.ClientRecipes.getFluidMixerRecipes().stream()
                    .anyMatch(recipe -> InventoryUtil.areItemStacksEqualIgnoreCount(ingredient, recipe.getIngredient()));
        }
        return false;
    }

    private boolean isValidFluid(FluidStack stack) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return false;
        }
        return serverLevel.recipeAccess().getRecipes().stream()
                .map(RecipeHolder::value)
                .filter(FluidMixerRecipe.class::isInstance)
                .map(FluidMixerRecipe.class::cast)
                .anyMatch(recipe -> {
                    for (FluidEntry entry : recipe.getInputs()) {
                        if (entry.getFluid() != stack.getFluid()) continue;
                        return true;
                    }
                    return false;
                });
    }

    public FluidTank getEnderSapTank() {
        return this.tankEnderSap;
    }

    public FluidTank getBlazeTank() {
        return this.tankBlaze;
    }

    public FluidTank getFueliumTank() {
        return this.tankFuelium;
    }

    private void setMixing(boolean state) {
        if (this.mixing != state) {
            this.mixing = state;
            this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(FluidMixerBlock.ENABLED, Boolean.valueOf(state)), 3);
        }
    }
}

