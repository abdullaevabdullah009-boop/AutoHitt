package abdulla.autohit;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import org.lwjgl.glfw.GLFW;

public class AutoHitClient implements ClientModInitializer {
    private static boolean enabled = false;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "AutoHit toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "AutoHit"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("AutoHit: " + (enabled ? "ON" : "OFF")), true);
                }
            }

            if (!enabled || client.player == null || client.world == null
                    || client.interactionManager == null) return;

            ClientPlayerEntity p = client.player;
            if (p.getAttackCooldownProgress(0.5f) < 1.0f) return;

            double reach = 3.0;
            Box box = p.getBoundingBox().expand(reach);
            Entity target = null;
            double best = Double.MAX_VALUE;

            for (Entity e : client.world.getOtherEntities(p, box,
                    en -> en instanceof HostileEntity && en.isAlive())) {
                double d = p.distanceTo(e);
                if (d <= reach && d < best && p.canSee(e)) {
                    best = d;
                    target = e;
                }
            }

            if (target != null) {
                client.interactionManager.attackEntity(p, target);
                p.swingHand(Hand.MAIN_HAND);
            }
        });
    }
}
