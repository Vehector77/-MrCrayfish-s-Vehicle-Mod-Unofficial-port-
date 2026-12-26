package com.mrcrayfish.vehicle.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public interface IEngineType {
    public Identifier getId();

    public int hashCode();

    default public Component getEngineName() {
        return Component.translatable((String)(this.getId().getNamespace() + ".engine_type." + this.getId().getPath() + ".name"));
    }
}

