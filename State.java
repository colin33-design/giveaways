package cory.giveaways;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
/** Kept while the menu is closed. */
public class State {
    public static String channel = "";
    public static Twitch twitch;
    public static Match match;
    public static int game;
    /** Twitch user to Minecraft name. */
    public static final Map<String, String> entries = new LinkedHashMap<>();
    private static final Map<String, PlayerSkin> skins = new HashMap<>();

    public static void open() {
        close();
        Minecraft mc = Minecraft.getInstance();
        Twitch[] self = new Twitch[1];
        self[0] = twitch = new Twitch(channel, j -> mc.execute(() -> {
            if (twitch == self[0] && match == null && !entries.containsValue(j.name())) entries.putIfAbsent(j.user(), j.name());
        }));
    }
    public static void close() {
        if (twitch != null) twitch.close();
        twitch = null;
    }
    public static void head(GuiGraphicsExtractor g, String name, int x, int y, int size) {
        PlayerSkin skin = skins.get(name);
        if (skin == null) {
            skin = DefaultPlayerSkin.get(UUID.nameUUIDFromBytes(name.getBytes()));
            skins.put(name, skin);
            Minecraft mc = Minecraft.getInstance();
            mc.playerSkinRenderCache().lookup(ResolvableProfile.createUnresolved(name))
                .thenAccept(found -> mc.execute(() -> found.ifPresent(info -> skins.put(name, info.playerSkin()))));
        }
        PlayerFaceExtractor.extractRenderState(g, skin, x, y, size, -1);
    }
}
