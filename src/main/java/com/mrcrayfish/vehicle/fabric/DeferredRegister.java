package com.mrcrayfish.vehicle.fabric;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class DeferredRegister<T> {
    private final Registry<T> registry;
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String modId;
    private final List<Entry<T, ? extends T>> entries = new ArrayList<>();
    private final List<DeferredHolder<T, ? extends T>> holders = new ArrayList<>();

    private DeferredRegister(Registry<T> registry, ResourceKey<? extends Registry<T>> registryKey, String modId) {
        this.registry = registry;
        this.registryKey = registryKey;
        this.modId = modId;
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String modId) {
        return new DeferredRegister<>(registry, registry.key(), modId);
    }

    @SuppressWarnings("unchecked")
    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        Registry<T> reg = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
        return new DeferredRegister<>(reg, registryKey, modId);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
        return this.register(name, id -> supplier.get());
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Function<Identifier, ? extends I> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(this.modId, name);
        ResourceKey<T> key = ResourceKey.create(this.registryKey, id);
        DeferredHolder<T, I> holder = new DeferredHolder<>(key);
        this.entries.add(new Entry<>(id, factory, holder));
        this.holders.add(holder);
        return holder;
    }

    public void register() {
        for (Entry<T, ? extends T> entry : this.entries) {
            entry.register(this.registry);
        }
    }

    public String getNamespace() {
        return this.modId;
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableList(this.holders);
    }

    private record Entry<R, I extends R>(Identifier id, Function<Identifier, ? extends I> factory, DeferredHolder<R, I> holder) {
        @SuppressWarnings({"unchecked", "rawtypes"})
        void register(Registry<R> registry) {
            I value = this.factory.apply(this.id);
            Holder.Reference<R> ref = Registry.registerForHolder(registry, this.id, value);
            this.holder.bind(value, ref);
        }
    }
}
