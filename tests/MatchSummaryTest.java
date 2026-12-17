import java.util.List;
import model.Player;
import model.Warrior;
import model.Mage;
import service.MatchSummary;

public class MatchSummaryTest {
    private static int passed;

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
        System.out.println("PASS: " + message);
    }

    public static void main(String[] args) {
        Player first = new Player(1);
        Player second = new Player(2);
        Warrior warrior = new Warrior(first);
        Mage mage = new Mage(first);
        first.addCharacter(warrior);
        first.addCharacter(mage);

        var initial = MatchSummary.snapshot(List.of(first, second));
        check(initial.size() == 2 && initial.get(0).playerNumber() == 1
                && initial.get(1).playerNumber() == 2, "Preserves player order");
        long max = (long) warrior.getMaximumHealth() + mage.getMaximumHealth();
        check(initial.get(0).livingUnits() == 2 && initial.get(0).totalUnits() == 2
                && initial.get(0).currentHealth() == max && initial.get(0).maximumHealth() == max,
                "Full health totals");
        check(initial.get(1).livingUnits() == 0 && initial.get(1).maximumHealth() == 0,
                "Empty roster totals");
        warrior.takeDamage(1000);
        var updated = MatchSummary.snapshot(List.of(first)).get(0);
        check(updated.livingUnits() == 1 && updated.currentHealth() == mage.getCurrentHealth()
                && updated.maximumHealth() == max, "Eliminated units excluded from living count");
        check(initial.get(0).livingUnits() == 2 && initial.get(0).currentHealth() == max,
                "Earlier snapshot remains unchanged");
        try {
            initial.clear();
            throw new AssertionError("Expected immutable list");
        } catch (UnsupportedOperationException expected) {
            check(true, "Snapshot list is immutable");
        }
        try {
            MatchSummary.snapshot(null);
            throw new AssertionError("Expected invalid input");
        } catch (IllegalArgumentException expected) {
            check(true, "Rejects null player list");
        }
        try {
            MatchSummary.snapshot(java.util.Arrays.asList(first, null));
            throw new AssertionError("Expected invalid player");
        } catch (IllegalArgumentException expected) {
            check(true, "Rejects null player");
        }
        System.out.println("ALL MATCH SUMMARY TESTS PASSED: " + passed);
    }
}
