package com.mrcrayfish.vehicle.entity;

import com.mrcrayfish.vehicle.entity.IEngineType;
import net.minecraft.resources.Identifier;

public enum EngineType implements IEngineType
{
    NONE(Identifier.fromNamespaceAndPath((String)"vehicle", (String)"none")),
    SMALL_MOTOR(Identifier.fromNamespaceAndPath((String)"vehicle", (String)"small_motor")),
    LARGE_MOTOR(Identifier.fromNamespaceAndPath((String)"vehicle", (String)"large_motor")),
    ELECTRIC_MOTOR(Identifier.fromNamespaceAndPath((String)"vehicle", (String)"electric_motor"));

    private final Identifier id;

    private EngineType(Identifier id) {
        this.id = id;
    }

    @Override
    public Identifier getId() {
        return this.id;
    }
}

