package com.mrcrayfish.vehicle.client.init;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class KeyBinds {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("vehicle", "vehicle"));
    public static final KeyMapping KEY_HORN = new KeyMapping("key.vehicle.horn", 72, CATEGORY);
    public static final KeyMapping KEY_CYCLE_SEATS = new KeyMapping("key.vehicle.cycle_seats", 67, CATEGORY);

    public static void register() {
        KeyMappingHelper.registerKeyMapping(KEY_HORN);
        KeyMappingHelper.registerKeyMapping(KEY_CYCLE_SEATS);
    }
}
