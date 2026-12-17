package service;

import java.util.ArrayList;
import java.util.List;
import model.Character;
import model.Player;

/** Read-only match statistics for display in the console or other interfaces. */
public final class MatchSummary {
    public record PlayerStats(int playerNumber, int livingUnits, int totalUnits,
                              long currentHealth, long maximumHealth) {}

    private MatchSummary() {}

    public static List<PlayerStats> snapshot(List<Player> players) {
        if (players == null) throw new IllegalArgumentException("Players cannot be null.");
        List<PlayerStats> result = new ArrayList<>();
        for (Player player : players) {
            if (player == null) throw new IllegalArgumentException("Player cannot be null.");
            int living = 0;
            long health = 0;
            long maximum = 0;
            List<Character> units = player.getCharacters();
            for (Character unit : units) {
                if (!unit.isEliminated()) living++;
                health += unit.getCurrentHealth();
                maximum += unit.getMaximumHealth();
            }
            result.add(new PlayerStats(player.getNumber(), living, units.size(), health, maximum));
        }
        return List.copyOf(result);
    }
}
