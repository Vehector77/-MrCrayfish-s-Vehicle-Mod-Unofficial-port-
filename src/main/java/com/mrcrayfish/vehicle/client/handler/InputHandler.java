package com.mrcrayfish.vehicle.client.handler;

import com.mrcrayfish.vehicle.client.init.KeyBinds;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.network.PacketHandler;
import com.mrcrayfish.vehicle.network.message.MessageCycleSeats;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class InputHandler {
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            if (minecraft.player == null || minecraft.gui.screen() != null) {
                return;
            }
            while (KeyBinds.KEY_CYCLE_SEATS.consumeClick()) {
                if (minecraft.player.getVehicle() instanceof VehicleEntity) {
                    PacketHandler.sendToServer(new MessageCycleSeats());
                }
            }
        });
    }
}
