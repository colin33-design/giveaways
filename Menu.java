package cory.giveaways;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class Menu extends Screen {
    static final String[] GAMES = {"King of the Hill", "Floor is Lava", "Parkour"};
    private EditBox channel;
    public Menu() { super(Component.literal("Cory33op's Giveaways")); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
    }
    @Override protected void init() {
        int mid = width / 2;
        if (State.match != null) {
            button("Back to menu", mid - 75, height - 28, 150, () -> { State.match = null; rebuildWidgets(); });
            return;
        }
        channel = new EditBox(font, mid - 150, 24, 180, 20, Component.literal("Twitch channel"));
        channel.setMaxLength(25);
        channel.setValue(State.channel);
        channel.setResponder(s -> State.channel = s.trim().toLowerCase());
        addRenderableWidget(channel);
        button("1. Open joins", mid + 35, 24, 115, () -> { if (State.channel.matches("\\w{1,25}")) State.open(); });
        for (int i = 0; i < 3; i++) {
            int n = i;
            button((State.game == i ? "> " : "") + GAMES[i], mid - 150 + i * 101, height - 54, 98, () -> { State.game = n; rebuildWidgets(); });
        }
        button("3. START", mid - 150, height - 28, 196, () -> {
            if (State.entries.size() < 2) return;
            State.close();
            State.match = new Match(new ArrayList<>(State.entries.values()), new Random());
            rebuildWidgets();
        });
        button("Clear", mid + 52, height - 28, 98, () -> State.entries.clear());
    }

    private int columns() { return Math.max(1, (width - 20) / 100); }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        if (super.mouseClicked(e, doubled)) return true;
        if (State.match != null || e.y() < 66 || e.y() >= height - 62) return false;
        int col = (int) (e.x() - 10) / 100, row = (int) (e.y() - 66) / 18;
        if (e.x() < 10 || col >= columns()) return false;
        int i = row * columns() + col;
        var users = new ArrayList<>(State.entries.keySet());
        if (i >= users.size()) return false;
        State.entries.remove(users.get(i));
        return true;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        g.centeredText(font, "Cory33op's Giveaways", width / 2, 8, 0xFFFFD54A);
        if (State.match != null) { arena(g, State.match); return; }
        String status = State.twitch == null ? "Type your Twitch channel name, then open joins" : State.twitch.status;
        g.centeredText(font, status + "  |  " + State.entries.size() + " joined (click a player to remove)", width / 2, 50, 0xFFFFFFFF);
        int i = 0;
        for (String name : State.entries.values()) {
            int x = 10 + i % columns() * 100, y = 66 + i / columns() * 18;
            if (y + 16 > height - 62) { g.text(font, "+" + (State.entries.size() - i) + " more", 10, height - 66, 0xFFAAAAAA); break; }
            State.head(g, name, x, y, 16);
            g.text(font, font.plainSubstrByWidth(name, 78), x + 19, y + 4, 0xFFFFFFFF);
            i++;
        }
    }

    private void arena(GuiGraphicsExtractor g, Match m) {
        String winner = m.winner();
        if (winner != null) {
            State.head(g, winner, width / 2 - 32, height / 2 - 40, 64);
            g.centeredText(font, "WINNER: " + winner, width / 2, height / 2 + 34, 0xFF55FF55);
            return;
        }
        int left = 20, top = 40, w = width - 40, h = height - 80, n = m.players.size();
        g.centeredText(font, GAMES[State.game] + " - " + (n - m.out.size()) + " left", width / 2, 22, 0xFFFFFFFF);
        g.fill(left, top, left + w, top + h, State.game == 1 ? 0xFF3A2A20 : State.game == 0 ? 0xFF2E5E2E : 0xFF24344D);
        int cols = (int) Math.ceil(Math.sqrt(n * (double) w / h)), rows = (n + cols - 1) / cols;
        int cw = w / cols, ch = h / rows, size = Math.max(4, Math.min(24, Math.min(cw, ch) - 4));
        long time = System.currentTimeMillis();
        for (int i = 0; i < n; i++) {
            String name = m.players.get(i);
            boolean dead = m.out.contains(name);
            int x = left + i % cols * cw + (cw - size) / 2, y = top + i / cols * ch + (ch - size) / 2;
            double wave = Math.sin(time / 200.0 + i);
            if (State.game == 1) g.fill(x - 2, y - 2, x + size + 2, y + size + 2, dead ? 0xFFFF6A00 : 0xFF777777);
            if (State.game == 2) g.fill(x - 2, y + size + 1, x + size + 2, y + size + 4, 0xFFCCCCCC);
            if (dead) continue;
            if (State.game == 0) x += (int) (wave * 3);
            if (State.game == 2) y -= (int) (Math.abs(wave) * 5);
            State.head(g, name, x, y, size);
        }
        if (!m.out.isEmpty()) {
            String[] how = {" was knocked off the hill", " fell in the lava", " missed the jump"};
            g.centeredText(font, m.out.get(m.out.size() - 1) + how[State.game], width / 2, height - 38, 0xFFFF7777);
        }
    }
    @Override public boolean isPauseScreen() { return false; }
}
