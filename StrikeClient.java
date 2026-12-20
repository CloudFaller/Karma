package com.strikecannon.client;

import com.strikecannon.StrikePayload;
import com.strikecannon.client.gui.ClickGui;
import com.strikecannon.module.Modules;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class StrikeClient implements ClientModInitializer {
    public static KeyBinding guiKey, fireKey;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("strikecannon", "main"));
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.strikecannon.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        fireKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.strikecannon.fire", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (guiKey.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new ClickGui());
            while (fireKey.wasPressed()) if (mc.currentScreen == null) fire(mc);
        });
    }

    private void fire(MinecraftClient mc) {
        if (mc.player == null || !Modules.CANNON.enabled) return;
        HitResult hit = mc.player.raycast(256, 1.0f, false);
        if (hit.getType() != HitResult.Type.BLOCK) { mc.player.sendMessage(Text.literal("§cLook at a block to target."), true); return; }
        Vec3d pos = ((BlockHitResult) hit).getPos();
        ClientPlayNetworking.send(new StrikePayload(Modules.MODE.index, pos.x, pos.y, pos.z,
                Modules.AMOUNT.asInt(), Modules.RADIUS.asInt(), Modules.HEIGHT.asInt()));
        mc.player.sendMessage(Text.literal("§dFiring: " + Modules.MODE.get()), true);
    }
}
