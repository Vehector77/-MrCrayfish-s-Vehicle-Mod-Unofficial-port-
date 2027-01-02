package com.mrcrayfish.vehicle;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Client CLIENT;
    public static final Server SERVER;

    static {
        CLIENT = load("vehicle-client.json", Client::new);
        SERVER = load("vehicle-server.json", Server::new);
    }

    private static <T> T load(String fileName, Function<Builder, T> factory) {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(fileName);
        JsonObject root = new JsonObject();
        if (Files.exists(path)) {
            try {
                JsonElement parsed = GSON.fromJson(Files.readString(path), JsonElement.class);
                if (parsed != null && parsed.isJsonObject()) {
                    root = parsed.getAsJsonObject();
                }
            } catch (Exception ignored) {
            }
        }
        Builder builder = new Builder(root);
        T config = factory.apply(builder);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(root));
        } catch (Exception ignored) {
        }
        return config;
    }

    public static void init() {
        // Triggers static initialization
    }

    public static class ConfigValue<T> {
        private T value;

        public ConfigValue(T value) {
            this.value = value;
        }

        public T get() {
            return this.value;
        }

        public void set(T value) {
            this.value = value;
        }
    }

    public static class BooleanValue extends ConfigValue<Boolean> {
        public BooleanValue(boolean value) {
            super(value);
        }
    }

    public static class IntValue extends ConfigValue<Integer> {
        public IntValue(int value) {
            super(value);
        }
    }

    public static class DoubleValue extends ConfigValue<Double> {
        public DoubleValue(double value) {
            super(value);
        }
    }

    public static class Builder {
        private final JsonObject root;
        private final List<JsonObject> stack = new ArrayList<>();

        Builder(JsonObject root) {
            this.root = root;
            this.stack.add(root);
        }

        private JsonObject current() {
            return this.stack.get(this.stack.size() - 1);
        }

        public Builder comment(String comment) {
            return this;
        }

        public Builder translation(String key) {
            return this;
        }

        public Builder push(String name) {
            JsonObject cur = this.current();
            JsonObject child;
            if (cur.has(name) && cur.get(name).isJsonObject()) {
                child = cur.getAsJsonObject(name);
            } else {
                child = new JsonObject();
                cur.add(name, child);
            }
            this.stack.add(child);
            return this;
        }

        public Builder pop() {
            if (this.stack.size() > 1) {
                this.stack.remove(this.stack.size() - 1);
            }
            return this;
        }

        public BooleanValue define(String key, boolean defaultValue) {
            JsonObject cur = this.current();
            if (cur.has(key) && cur.get(key).isJsonPrimitive()) {
                return new BooleanValue(cur.get(key).getAsBoolean());
            }
            cur.addProperty(key, defaultValue);
            return new BooleanValue(defaultValue);
        }

        public IntValue defineInRange(String key, int defaultValue, int min, int max) {
            JsonObject cur = this.current();
            if (cur.has(key) && cur.get(key).isJsonPrimitive()) {
                int v = Math.max(min, Math.min(max, cur.get(key).getAsInt()));
                return new IntValue(v);
            }
            cur.addProperty(key, defaultValue);
            return new IntValue(defaultValue);
        }

        public DoubleValue defineInRange(String key, double defaultValue, double min, double max) {
            JsonObject cur = this.current();
            if (cur.has(key) && cur.get(key).isJsonPrimitive()) {
                double v = Math.max(min, Math.min(max, cur.get(key).getAsDouble()));
                return new DoubleValue(v);
            }
            cur.addProperty(key, defaultValue);
            return new DoubleValue(defaultValue);
        }

        public ConfigValue<List<? extends String>> defineList(String key, List<? extends String> defaultValue, Predicate<Object> validator) {
            JsonObject cur = this.current();
            if (cur.has(key) && cur.get(key).isJsonArray()) {
                List<String> list = new ArrayList<>();
                for (JsonElement el : cur.getAsJsonArray(key)) {
                    if (el.isJsonPrimitive()) {
                        list.add(el.getAsString());
                    }
                }
                return new ConfigValue<>(list);
            }
            JsonArray arr = new JsonArray();
            for (String s : defaultValue) {
                arr.add(s);
            }
            cur.add(key, arr);
            return new ConfigValue<>(new ArrayList<>(defaultValue));
        }
    }

    public static class Client {
        public final BooleanValue renderOutlines;
        public final BooleanValue renderSteeringDebug;
        public final BooleanValue reloadRayTracerEachTick;
        public final BooleanValue enabledLeftClick;
        public final BooleanValue enabledSpeedometer;
        public final BooleanValue autoPerspective;
        public final BooleanValue workstationAnimation;
        public final BooleanValue useTriggers;
        public final BooleanValue rotateCameraWithVehicle;
        public final BooleanValue reloadVehiclePropertiesEachTick;
        public final IntValue hoseSegments;

        Client(Builder builder) {
            builder.push("client");
            builder.push("debug");
            this.renderOutlines = builder.define("renderOutlines", false);
            this.renderSteeringDebug = builder.define("renderSteeringDebug", false);
            this.reloadRayTracerEachTick = builder.define("reloadRaytracerEachTick", false);
            this.reloadVehiclePropertiesEachTick = builder.define("reloadVehiclePropertiesEachTick", false);
            builder.pop();
            builder.push("interaction");
            this.enabledLeftClick = builder.define("enabledLeftClick", true);
            builder.pop();
            builder.push("display");
            this.enabledSpeedometer = builder.define("enabledSpeedometer", true);
            this.autoPerspective = builder.define("autoPerspective", true);
            this.workstationAnimation = builder.define("workstationAnimation", true);
            this.rotateCameraWithVehicle = builder.define("rotateCameraWithVehicle", true);
            this.hoseSegments = builder.defineInRange("hoseSegments", 10, 1, 100);
            builder.pop();
            builder.push("controller");
            this.useTriggers = builder.define("useTriggers", false);
            builder.pop();
            builder.pop();
        }
    }

    public static class Server {
        public final BooleanValue fuelEnabled;
        public final BooleanValue vehicleDamage;
        public final DoubleValue trailerDetachThreshold;
        public final IntValue trailerSyncCooldown;
        public final IntValue trailerInventorySyncCooldown;
        public final BooleanValue pickUpVehicles;
        public final DoubleValue maxHoseDistance;
        public final IntValue pumpTransferAmount;
        public final IntValue gasPumpCapacity;
        public final IntValue pumpCapacity;
        public final IntValue extractorCapacity;
        public final IntValue extractorExtractTime;
        public final IntValue mixerInputCapacity;
        public final IntValue mixerOutputCapacity;
        public final IntValue mixerMixTime;
        public final IntValue fuelDrumCapacity;
        public final IntValue industrialFuelDrumCapacity;
        public final DoubleValue fuelConsumptionFactor;
        public final ConfigValue<List<? extends String>> disabledVehicles;
        public final ConfigValue<List<? extends String>> validFuels;
        public final IntValue jerryCanCapacity;
        public final IntValue industrialJerryCanCapacity;
        public final IntValue jerryCanFillRate;
        public final IntValue sprayCanCapacity;

        Server(Builder builder) {
            builder.push("common");
            builder.push("general");
            this.fuelEnabled = builder.define("fuelEnabled", true);
            this.vehicleDamage = builder.define("vehicleDamage", true);
            this.pickUpVehicles = builder.define("pickUpVehicles", true);
            this.fuelConsumptionFactor = builder.defineInRange("fuelConsumptionModifier", 1.0, 0.0, Double.MAX_VALUE);
            this.disabledVehicles = builder.defineList("disabledVehicles", Collections.emptyList(), o -> true);
            this.validFuels = builder.defineList("validFuels", Arrays.asList("vehicle:fuelium", "immersiveengineering:biodiesel", "immersivepetroleum:diesel"), o -> true);
            builder.pop();
            builder.push("trailer");
            this.trailerDetachThreshold = builder.defineInRange("trailerDetachThreshold", 6.0, 1.0, 10.0);
            this.trailerSyncCooldown = builder.defineInRange("trailerSyncCooldown", 100, 1, Integer.MAX_VALUE);
            this.trailerInventorySyncCooldown = builder.defineInRange("trailerInventorySyncCooldown", 20, 1, Integer.MAX_VALUE);
            builder.pop();
            builder.push("blocks");
            builder.push("gas_pump");
            this.maxHoseDistance = builder.defineInRange("maxHoseDistance", 10.0, 1.0, 100.0);
            this.gasPumpCapacity = builder.defineInRange("gasPumpCapacity", 50000, 1, Integer.MAX_VALUE);
            builder.pop();
            builder.push("fluid_pump");
            this.pumpTransferAmount = builder.defineInRange("pumpTransferAmount", 50, 1, Integer.MAX_VALUE);
            this.pumpCapacity = builder.defineInRange("pumpCapacity", 500, 1, Integer.MAX_VALUE);
            builder.pop();
            builder.push("fluid_extractor");
            this.extractorExtractTime = builder.defineInRange("extractorExtractTime", 600, 1, Integer.MAX_VALUE);
            this.extractorCapacity = builder.defineInRange("extractorCapacity", 5000, 1, Integer.MAX_VALUE);
            builder.pop();
            builder.push("fluid_mixer");
            this.mixerMixTime = builder.defineInRange("mixerMixTime", 100, 1, Integer.MAX_VALUE);
            this.mixerInputCapacity = builder.defineInRange("mixerInputCapacity", 5000, 1, Integer.MAX_VALUE);
            this.mixerOutputCapacity = builder.defineInRange("mixerOutputCapacity", 10000, 1, Integer.MAX_VALUE);
            builder.pop();
            builder.push("fuel_drum");
            this.fuelDrumCapacity = builder.defineInRange("fuelDrumCapacity", 40000, 1, Integer.MAX_VALUE);
            this.industrialFuelDrumCapacity = builder.defineInRange("industrialFuelDrumCapacity", 75000, 1, Integer.MAX_VALUE);
            builder.pop();
            builder.pop();
            builder.push("items");
            builder.push("jerry_can");
            this.jerryCanCapacity = builder.defineInRange("jerryCanCapacity", 5000, 1, Integer.MAX_VALUE);
            this.industrialJerryCanCapacity = builder.defineInRange("industrialJerryCanCapacity", 15000, 1, Integer.MAX_VALUE);
            this.jerryCanFillRate = builder.defineInRange("fillRate", 500, 1, Integer.MAX_VALUE);
            builder.pop();
            builder.push("spray_can");
            this.sprayCanCapacity = builder.defineInRange("sprayCanCapacity", 20, 1, Integer.MAX_VALUE);
            builder.pop();
            builder.pop();
            builder.pop();
        }
    }
}
