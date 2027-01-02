package com.mrcrayfish.vehicle.client.handler;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class ControllerHandler {
    public static boolean rightClickOverride = false;

    public static boolean isRightClicking() {
        Minecraft mc = Minecraft.getInstance();
        return rightClickOverride || mc.options.keyUse.isDown() || GLFW.glfwGetMouseButton(mc.getWindow().handle(), 1) == 1;
    }
}
