package com.mrcrayfish.vehicle.world.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.vehicle.tileentity.IFluidTankWriter;
import com.mrcrayfish.vehicle.tileentity.TileFluidHandlerSynced;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class CopyFluidTanks
extends LootItemConditionalFunction {
    public static final MapCodec<CopyFluidTanks> CODEC = RecordCodecBuilder.mapCodec(instance -> CopyFluidTanks.commonFields(instance).apply(instance, CopyFluidTanks::new));

    private CopyFluidTanks(List<LootItemCondition> conditionsIn) {
        super(conditionsIn);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        BlockEntity tileEntity;
        BlockState state = context.getOptionalParameter(LootContextParams.BLOCK_STATE);
        if (state != null && stack.getItem() == state.getBlock().asItem() && (tileEntity = context.getOptionalParameter(LootContextParams.BLOCK_ENTITY)) != null) {
            CompoundTag tileEntityTag = new CompoundTag();
            if (tileEntity instanceof TileFluidHandlerSynced synced) {
                FluidTank tank = synced.getFluidTank();
                if (!tank.isEmpty()) {
                    TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, context.getLevel().registryAccess());
                    tank.serialize(output);
                    tileEntityTag.merge(output.buildResult());
                }
            } else if (tileEntity instanceof IFluidTankWriter writer && !writer.areTanksEmpty()) {
                writer.writeTanks(context.getLevel().registryAccess(), tileEntityTag);
            }
            if (!tileEntityTag.isEmpty()) {
                TypedEntityData<BlockEntityType<?>> existing = stack.get(DataComponents.BLOCK_ENTITY_DATA);
                CompoundTag compound = existing != null ? existing.copyTagWithoutId() : new CompoundTag();
                compound.merge(tileEntityTag);
                stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(tileEntity.getType(), compound));
            }
        }
        return stack;
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }

    public static Builder copyFluidTanks() {
        return new Builder();
    }

    public static class Builder
    extends LootItemConditionalFunction.Builder<Builder> {
        private Builder() {
        }

        protected Builder getThis() {
            return this;
        }

        public LootItemFunction build() {
            return new CopyFluidTanks(this.getConditions());
        }
    }
}

