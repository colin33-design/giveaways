package cory.giveaways;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Client implements ClientModInitializer {
    @Override public void onInitializeClient() {
        KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping("Open giveaways", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G, KeyMapping.Category.register(Identifier.fromNamespaceAndPath("cory33ops_giveaways", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) if (mc.gui.screen() == null) mc.gui.setScreen(new Menu());
            if (State.match != null) State.match.tick();
        });
    }
}
