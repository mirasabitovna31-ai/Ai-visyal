package dev.aivisyals.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class AIVisyalsClient implements ClientModInitializer {
    private static KeyBinding openMenu;
    private static long ticks;
    @Override public void onInitializeClient() {
        FeatureCatalog.registerAll(); FeatureManager.load();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.ai_visyals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.ai_visyals"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) client.setScreen(new VisyalsScreen());
            ticks++;
            if (ticks % 20 == 0) FeatureEffects.applyBoosts(client);
        });
        HudRenderCallback.EVENT.register((draw, tickCounter) -> FeatureEffects.render(draw, MinecraftClient.getInstance()));
    }
}
