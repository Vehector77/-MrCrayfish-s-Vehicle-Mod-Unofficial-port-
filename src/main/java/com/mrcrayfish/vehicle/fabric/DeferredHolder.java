package com.mrcrayfish.vehicle.fabric;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;
import java.util.function.Supplier;

public class DeferredHolder<R, T extends R> implements Supplier<T> {
    private final ResourceKey<R> key;
    private T value;
    private Holder<R> holder;

    public DeferredHolder(ResourceKey<R> key) {
        this.key = key;
    }

    void bind(T value, Holder<R> holder) {
        this.value = value;
        this.holder = holder;
    }

    @Override
    public T get() {
        return this.value;
    }

    public Holder<R> getDelegate() {
        return this.holder;
    }

    public Identifier getId() {
        return this.key.identifier();
    }

    public ResourceKey<R> getKey() {
        return this.key;
    }

    public boolean isBound() {
        return this.value != null;
    }

    public Optional<T> asOptional() {
        return Optional.ofNullable(this.value);
    }
}
