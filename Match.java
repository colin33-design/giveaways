package cory.giveaways;
import java.util.*;
/** Every knockout is drawn at random, so each player has the same chance to win. */
public class Match {
    public final List<String> players;
    public final List<String> out = new ArrayList<>();
    private final Random random;
    private int ticks;
    public Match(List<String> names, Random random) {
        players = List.copyOf(names);
        this.random = random;
    }
    public boolean done() { return players.size() - out.size() <= 1; }
    public void tick() {
        if (done()) return;
        int left = players.size() - out.size();
        if (++ticks < (left > 20 ? 4 : left > 5 ? 20 : 50)) return;
        ticks = 0;
        List<String> alive = new ArrayList<>(players);
        alive.removeAll(out);
        out.add(alive.get(random.nextInt(alive.size())));
    }
    public String winner() {
        if (!done()) return null;
        return players.stream().filter(p -> !out.contains(p)).findFirst().orElse(null);
    }
}
