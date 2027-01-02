package com.mrcrayfish.vehicle.init;

import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.entity.EngineTier;
import com.mrcrayfish.vehicle.entity.EngineType;
import com.mrcrayfish.vehicle.entity.WheelType;
import com.mrcrayfish.vehicle.init.ModBlocks;
import com.mrcrayfish.vehicle.init.ModFluids;
import com.mrcrayfish.vehicle.item.EngineItem;
import com.mrcrayfish.vehicle.item.FluidPipeItem;
import com.mrcrayfish.vehicle.item.HammerItem;
import com.mrcrayfish.vehicle.item.ItemTrafficCone;
import com.mrcrayfish.vehicle.item.JerryCanItem;
import com.mrcrayfish.vehicle.item.KeyItem;
import com.mrcrayfish.vehicle.item.SprayCanItem;
import com.mrcrayfish.vehicle.item.WheelItem;
import com.mrcrayfish.vehicle.item.WrenchItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.fabric.DeferredHolder;
import com.mrcrayfish.vehicle.fabric.DeferredRegister;

public class ModItems {
    public static final DeferredRegister<Item> REGISTER = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, "vehicle");
    private static Item.Properties itemProps(String id) { return new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("vehicle", id))); }
    private static Item.Properties blockItemProps(String id) { return itemProps(id).useBlockDescriptionPrefix(); }
    private static BlockItem objectBlockItem(String id, java.util.function.Supplier<Block> block) {
        return new BlockItem(block.get(), blockItemProps(id)) {
            @Override
            public void appendHoverText(net.minecraft.world.item.ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
                java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
                com.mrcrayfish.vehicle.block.ObjectEntityBlock.appendHoverText(this.getBlock(), stack, context, lines, flag);
                lines.forEach(tooltip);
            }
        };
    }
    private static BlockItem fuelDrumBlockItem(String id, java.util.function.Supplier<Block> block) {
        return new BlockItem(block.get(), blockItemProps(id)) {
            @Override
            public void appendHoverText(net.minecraft.world.item.ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
                java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
                ((com.mrcrayfish.vehicle.block.FuelDrumBlock)this.getBlock()).appendHoverText(stack, context, lines, flag);
                lines.forEach(tooltip);
            }
        };
    }
    public static final DeferredHolder<Item, Item> TRAFFIC_CONE = REGISTER.register("traffic_cone", () -> new ItemTrafficCone((Block)ModBlocks.TRAFFIC_CONE.get()));
    public static final DeferredHolder<Item, Item> FLUID_EXTRACTOR = REGISTER.register("fluid_extractor", () -> objectBlockItem("fluid_extractor", ModBlocks.FLUID_EXTRACTOR::get));
    public static final DeferredHolder<Item, Item> FLUID_MIXER = REGISTER.register("fluid_mixer", () -> objectBlockItem("fluid_mixer", ModBlocks.FLUID_MIXER::get));
    public static final DeferredHolder<Item, Item> GAS_PUMP = REGISTER.register("gas_pump", () -> objectBlockItem("gas_pump", ModBlocks.GAS_PUMP::get));
    public static final DeferredHolder<Item, Item> FLUID_PIPE = REGISTER.register("fluid_pipe", () -> new FluidPipeItem((Block)ModBlocks.FLUID_PIPE.get()));
    public static final DeferredHolder<Item, Item> FLUID_PUMP = REGISTER.register("fluid_pump", () -> new FluidPipeItem((Block)ModBlocks.FLUID_PUMP.get()));
    public static final DeferredHolder<Item, Item> FUEL_DRUM = REGISTER.register("fuel_drum", () -> fuelDrumBlockItem("fuel_drum", ModBlocks.FUEL_DRUM::get));
    public static final DeferredHolder<Item, Item> INDUSTRIAL_FUEL_DRUM = REGISTER.register("industrial_fuel_drum", () -> fuelDrumBlockItem("industrial_fuel_drum", ModBlocks.INDUSTRIAL_FUEL_DRUM::get));
    public static final DeferredHolder<Item, Item> WORKSTATION = REGISTER.register("workstation", () -> objectBlockItem("workstation", ModBlocks.WORKSTATION::get));
    public static final DeferredHolder<Item, Item> VEHICLE_CRATE = REGISTER.register("vehicle_crate", () -> new BlockItem((Block)ModBlocks.VEHICLE_CRATE.get(), blockItemProps("vehicle_crate").stacksTo(1)) {
        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
            java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
            ((com.mrcrayfish.vehicle.block.VehicleCrateBlock)ModBlocks.VEHICLE_CRATE.get()).appendHoverText(stack, context, lines, flag);
            lines.forEach(tooltip);
        }
    });
    public static final DeferredHolder<Item, Item> JACK = REGISTER.register("jack", () -> objectBlockItem("jack", ModBlocks.JACK::get));
    public static final DeferredHolder<Item, Item> BOOST_PAD = REGISTER.register("boost_pad", () -> objectBlockItem("boost_pad", ModBlocks.BOOST_PAD::get));
    public static final DeferredHolder<Item, Item> BOOST_RAMP = REGISTER.register("boost_ramp", () -> new com.mrcrayfish.vehicle.item.ItemBoostRamp((Block)ModBlocks.BOOST_RAMP.get()));
    public static final DeferredHolder<Item, Item> STEEP_BOOST_RAMP = REGISTER.register("steep_boost_ramp", () -> objectBlockItem("steep_boost_ramp", ModBlocks.STEEP_BOOST_RAMP::get));
    public static final DeferredHolder<Item, Item> PANEL = REGISTER.register("panel", () -> new Item(itemProps("panel")));
    public static final DeferredHolder<Item, Item> STANDARD_WHEEL = REGISTER.register("standard_wheel", () -> new WheelItem(WheelType.STANDARD, itemProps("standard_wheel")).setColored());
    public static final DeferredHolder<Item, Item> SPORTS_WHEEL = REGISTER.register("sports_wheel", () -> new WheelItem(WheelType.SPORTS, itemProps("sports_wheel")).setColored());
    public static final DeferredHolder<Item, Item> RACING_WHEEL = REGISTER.register("racing_wheel", () -> new WheelItem(WheelType.RACING, itemProps("racing_wheel")).setColored());
    public static final DeferredHolder<Item, Item> OFF_ROAD_WHEEL = REGISTER.register("off_road_wheel", () -> new WheelItem(WheelType.OFF_ROAD, itemProps("off_road_wheel")).setColored());
    public static final DeferredHolder<Item, Item> SNOW_WHEEL = REGISTER.register("snow_wheel", () -> new WheelItem(WheelType.SNOW, itemProps("snow_wheel")).setColored());
    public static final DeferredHolder<Item, Item> ALL_TERRAIN_WHEEL = REGISTER.register("all_terrain_wheel", () -> new WheelItem(WheelType.ALL_TERRAIN, itemProps("all_terrain_wheel")).setColored());
    public static final DeferredHolder<Item, Item> PLASTIC_WHEEL = REGISTER.register("plastic_wheel", () -> new WheelItem(WheelType.PLASTIC, itemProps("plastic_wheel")));
    public static final DeferredHolder<Item, Item> IRON_SMALL_ENGINE = REGISTER.register("iron_small_engine", () -> new EngineItem(EngineType.SMALL_MOTOR, EngineTier.IRON, itemProps("iron_small_engine")));
    public static final DeferredHolder<Item, Item> GOLD_SMALL_ENGINE = REGISTER.register("gold_small_engine", () -> new EngineItem(EngineType.SMALL_MOTOR, EngineTier.GOLD, itemProps("gold_small_engine")));
    public static final DeferredHolder<Item, Item> DIAMOND_SMALL_ENGINE = REGISTER.register("diamond_small_engine", () -> new EngineItem(EngineType.SMALL_MOTOR, EngineTier.DIAMOND, itemProps("diamond_small_engine")));
    public static final DeferredHolder<Item, Item> NETHERITE_SMALL_ENGINE = REGISTER.register("netherite_small_engine", () -> new EngineItem(EngineType.SMALL_MOTOR, EngineTier.NETHERITE, itemProps("netherite_small_engine")));
    public static final DeferredHolder<Item, Item> IRON_LARGE_ENGINE = REGISTER.register("iron_large_engine", () -> new EngineItem(EngineType.LARGE_MOTOR, EngineTier.IRON, itemProps("iron_large_engine")));
    public static final DeferredHolder<Item, Item> GOLD_LARGE_ENGINE = REGISTER.register("gold_large_engine", () -> new EngineItem(EngineType.LARGE_MOTOR, EngineTier.GOLD, itemProps("gold_large_engine")));
    public static final DeferredHolder<Item, Item> DIAMOND_LARGE_ENGINE = REGISTER.register("diamond_large_engine", () -> new EngineItem(EngineType.LARGE_MOTOR, EngineTier.DIAMOND, itemProps("diamond_large_engine")));
    public static final DeferredHolder<Item, Item> NETHERITE_LARGE_ENGINE = REGISTER.register("netherite_large_engine", () -> new EngineItem(EngineType.LARGE_MOTOR, EngineTier.NETHERITE, itemProps("netherite_large_engine")));
    public static final DeferredHolder<Item, Item> IRON_ELECTRIC_ENGINE = REGISTER.register("iron_electric_engine", () -> new EngineItem(EngineType.ELECTRIC_MOTOR, EngineTier.IRON, itemProps("iron_electric_engine")));
    public static final DeferredHolder<Item, Item> GOLD_ELECTRIC_ENGINE = REGISTER.register("gold_electric_engine", () -> new EngineItem(EngineType.ELECTRIC_MOTOR, EngineTier.GOLD, itemProps("gold_electric_engine")));
    public static final DeferredHolder<Item, Item> DIAMOND_ELECTRIC_ENGINE = REGISTER.register("diamond_electric_engine", () -> new EngineItem(EngineType.ELECTRIC_MOTOR, EngineTier.DIAMOND, itemProps("diamond_electric_engine")));
    public static final DeferredHolder<Item, Item> NETHERITE_ELECTRIC_ENGINE = REGISTER.register("netherite_electric_engine", () -> new EngineItem(EngineType.ELECTRIC_MOTOR, EngineTier.NETHERITE, itemProps("netherite_electric_engine")));
    public static final DeferredHolder<Item, SprayCanItem> SPRAY_CAN = REGISTER.register("spray_can", () -> new SprayCanItem(itemProps("spray_can")));
    public static final DeferredHolder<Item, Item> JERRY_CAN = REGISTER.register("jerry_can", () -> new JerryCanItem(() -> ((Config.IntValue)Config.SERVER.jerryCanCapacity).get(), itemProps("jerry_can").stacksTo(1)));
    public static final DeferredHolder<Item, Item> INDUSTRIAL_JERRY_CAN = REGISTER.register("industrial_jerry_can", () -> new JerryCanItem(() -> ((Config.IntValue)Config.SERVER.industrialJerryCanCapacity).get(), itemProps("industrial_jerry_can").stacksTo(1)));
    public static final DeferredHolder<Item, Item> WRENCH = REGISTER.register("wrench", () -> new WrenchItem(itemProps("wrench").stacksTo(1)));
    public static final DeferredHolder<Item, Item> HAMMER = REGISTER.register("hammer", () -> new HammerItem(itemProps("hammer").durability(200)));
    public static final DeferredHolder<Item, Item> KEY = REGISTER.register("key", () -> new KeyItem(itemProps("key").stacksTo(1)));
    public static final DeferredHolder<Item, BucketItem> FUELIUM_BUCKET = REGISTER.register("fuelium_bucket", () -> new BucketItem((Fluid)ModFluids.FUELIUM.get(), itemProps("fuelium_bucket").craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, BucketItem> ENDER_SAP_BUCKET = REGISTER.register("ender_sap_bucket", () -> new BucketItem((Fluid)ModFluids.ENDER_SAP.get(), itemProps("ender_sap_bucket").craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, BucketItem> BLAZE_JUICE_BUCKET = REGISTER.register("blaze_juice_bucket", () -> new BucketItem((Fluid)ModFluids.BLAZE_JUICE.get(), itemProps("blaze_juice_bucket").craftRemainder(Items.BUCKET).stacksTo(1)));
}

