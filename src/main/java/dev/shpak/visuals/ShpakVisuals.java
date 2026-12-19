package dev.shpak.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShpakVisuals implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("ShpakVisuals");

    /** Чи затиснута клавіша зуму (читає GameRendererMixin). */
    public static volatile boolean zooming = false;

    private static KeyBinding zoomKey;
    private static boolean nightVisionApplied = false;

    @Override
    public void onInitializeClient() {
        ModuleConfig.load();
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.shpakvisuals.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.shpakvisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            int y = 4;
            if (ModuleConfig.hudFps) {
                ctx.drawTextWithShadow(mc.textRenderer, mc.getCurrentFps() + " FPS", 4, y, 0xFFFFFFFF);
                y += 11;
            }
            if (ModuleConfig.hudCoords) {
                String xyz = String.format("XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
                ctx.drawTextWithShadow(mc.textRenderer, xyz, 4, y, 0xFFFFFFFF);
            }
        });
        LOGGER.info("Shpak Visuals завантажено");
    }

    private void tick(MinecraftClient mc) {
        zooming = ModuleConfig.zoom && zoomKey.isPressed();
        if (mc.player == null) {
            nightVisionApplied = false;
            return;
        }
        // Fullbright: тихий клієнтський ефект нічного бачення без частинок і значка
        if (ModuleConfig.fullbright) {
            mc.player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION, 420, 0, false, false, false));
            nightVisionApplied = true;
        } else if (nightVisionApplied) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            nightVisionApplied = false;
        }
    }
}
