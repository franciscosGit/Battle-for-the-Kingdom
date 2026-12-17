package app;

import exception.InvalidActionException;
import exception.InvalidMoveException;
import model.Archer;
import model.Battlefield;
import model.Character;
import model.Coordinate;
import model.Item;
import model.Mage;
import model.Player;
import model.Warrior;
import service.GameManager;
import service.MatchSummary;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** Two-player text UI. Gameplay rules stay in GameManager and its controllers. */
public final class ConsoleGame {
    private final Scanner input;
    private final GameManager game;
    private final List<Character> roster;
    private int turnNumber = 1;

    public ConsoleGame(Scanner input, GameManager game) {
        this.input = input;
        this.game = game;
        this.roster = new ArrayList<>();
        for (Player player : game.getPlayers()) roster.addAll(player.getCharacters());
    }

    public void run() {
        System.out.println("\n=== BATTLE FOR THE KINGDOM ===");
        System.out.println("Two players | 8x8 battlefield | defeat all opposing units to win");
        help();
        board();
        while (!game.isGameOver()) {
            System.out.print("Turn " + turnNumber + " | P" + game.getCurrentPlayer().getNumber() + " ["
                    + (game.getActiveCharacter() == null ? "choose unit" : game.getActiveCharacter().getName())
                    + "] > ");
            if (!input.hasNextLine()) {
                System.out.println("\nInput ended. Game exited.");
                return;
            }
            String line = input.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] args = line.split("\\s+");
            String command = args[0].toLowerCase(Locale.ROOT);
            try {
                switch (command) {
                    case "help": help(); break;
                    case "board": board(); break;
                    case "status": status(); break;
                    case "summary": summary(); break;
                    case "select":
                        need(args, 2, "select <unit-number>");
                        Character selected = unit(args[1]);
                        if (!game.selectCharacter(selected)) {
                            System.out.println("Cannot select that unit. Choose a living unit on your turn.");
                        } else {
                            System.out.println("Selected P" + selected.getOwnerNumber() + " " + selected.getName());
                        }
                        break;
                    case "move":
                        need(args, 3, "move <row> <column>");
                        int row = number(args[1]), col = number(args[2]);
                        if (row < 0 || col < 0 || row > 7 || col > 7) {
                            System.out.println("Coordinates must be between 0 and 7.");
                            break;
                        }
                        game.moveActiveCharacter(new Coordinate(row, col));
                        System.out.println("Moved to (" + row + ", " + col + ").");
                        board();
                        break;
                    case "attack":
                        need(args, 2, "attack <target-number>");
                        Character target = unit(args[1]);
                        int oldHp = target.getCurrentHealth();
                        game.attack(target);
                        System.out.println("Attack! " + label(target) + " lost "
                                + (oldHp - target.getCurrentHealth()) + " HP.");
                        afterAction();
                        break;
                    case "special":
                        Character actor = game.getActiveCharacter();
                        if (actor == null) { System.out.println("Select your character first."); break; }
                        Character specialTarget = null;
                        if (actor instanceof Archer || actor instanceof Mage) {
                            need(args, 2, "special <target-number>");
                            specialTarget = unit(args[1]);
                        }
                        game.useSpecialAbility(specialTarget);
                        System.out.println(actor.getName() + " used " + (actor instanceof Warrior ? "Shield" :
                                actor instanceof Archer ? "Power Shot" : "Heal") + ".");
                        afterAction();
                        break;
                    case "defend":
                        game.defend();
                        System.out.println("Defending until this character is attacked or selected next turn.");
                        break;
                    case "potion":
                        need(args, 2, "potion <item-number>");
                        Item potion = item(args[1]);
                        game.useItem(potion);
                        System.out.println("Used " + potion.getName() + ".");
                        break;
                    case "transfer":
                        need(args, 3, "transfer <target-number> <item-number>");
                        Character teammate = unit(args[1]);
                        Item gift = item(args[2]);
                        game.transferItem(teammate, gift);
                        System.out.println("Transferred " + gift.getName() + " to " + label(teammate) + ".");
                        break;
                    case "end":
                    case "pass":
                        game.endTurn();
                        if (!game.isGameOver()) {
                            turnNumber++;
                            System.out.println("--- Player " + game.getCurrentPlayer().getNumber() + "'s turn ---");
                            board();
                        }
                        break;
                    case "quit":
                    case "exit":
                        System.out.println("Game exited.");
                        return;
                    default: System.out.println("Unknown command. Type 'help' for commands.");
                }
            } catch (InvalidActionException | InvalidMoveException | IllegalArgumentException |
                     IllegalStateException | IndexOutOfBoundsException e) {
                System.out.println("Invalid action: " + e.getMessage());
            }
        }
        Player winner = null;
        for (Player player : game.getPlayers()) if (!player.hasLost()) winner = player;
        System.out.println("\n*** GAME OVER! " + (winner == null ? "Draw." : "Player "
                + winner.getNumber() + " wins!") + " ***");
        summary();
        board();
    }

    private void afterAction() { status(); }

    private Character unit(String raw) {
        int n = number(raw);
        if (n < 1 || n > roster.size()) throw new IllegalArgumentException("Unit number must be 1-" + roster.size());
        return roster.get(n - 1);
    }

    private Item item(String raw) {
        Character selected = game.getActiveCharacter();
        if (selected == null) throw new IllegalArgumentException("Select your character first.");
        List<Item> items = selected.getInventory().getItems();
        int n = number(raw);
        if (n < 1 || n > items.size()) throw new IllegalArgumentException("Item number must be 1-" + items.size());
        return items.get(n - 1);
    }

    private static int number(String value) {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Use a whole number: " + value); }
    }

    private static void need(String[] arguments, int count, String usage) {
        if (arguments.length < count) throw new IllegalArgumentException("Usage: " + usage);
    }

    private static String label(Character unit) {
        return "P" + unit.getOwnerNumber() + " " + unit.getName();
    }

    private void help() {
        System.out.println("\nCommands (unit IDs are shown in 'status'):");
        System.out.println("  board             Show the battlefield");
        System.out.println("  status            Show units, HP, positions and inventory");
        System.out.println("  summary           Show match totals for each player");
        System.out.println("  select 1          Select your character (once per turn)");
        System.out.println("  move 2 0          Move selected character to row 2, column 0");
        System.out.println("  attack 4          Attack enemy unit #4");
        System.out.println("  special 4         Archer Power Shot at #4 / Mage Heal #4 / Warrior Shield (no target)");
        System.out.println("  defend            Defend with selected character");
        System.out.println("  potion 1          Use selected character's item #1");
        System.out.println("  transfer 2 1      Give item #1 to adjacent friendly unit #2");
        System.out.println("  end               End turn (also 'pass')");
        System.out.println("  quit              Exit game");
        System.out.println("Each turn: choose one character; move once and take one action, in either order.\n");
        status();
    }

    private void summary() {
        System.out.println("\nMatch summary | Turn " + turnNumber);
        for (MatchSummary.PlayerStats stats : MatchSummary.snapshot(game.getPlayers())) {
            System.out.printf(" Player %d: %d/%d units remaining, HP %d/%d%n",
                    stats.playerNumber(), stats.livingUnits(), stats.totalUnits(),
                    stats.currentHealth(), stats.maximumHealth());
        }
        System.out.println();
    }

    private void status() {
        System.out.println("\nUnits:");
        for (int i = 0; i < roster.size(); i++) {
            Character c = roster.get(i);
            String pos = c.getPosition() == null ? "?" : "(" + c.getPosition().getRow() + "," + c.getPosition().getCol() + ")";
            System.out.printf(" %d. %-11s HP %3d/%3d at %-5s %s%n", i + 1, label(c),
                    c.getCurrentHealth(), c.getMaximumHealth(), pos, c.isEliminated() ? "ELIMINATED" : "");
            if (c instanceof Archer) System.out.println("    Power Shot cooldown: " + ((Archer)c).getPowerShotCooldown());
            if (c instanceof Mage) System.out.println("    Heal charges: " + ((Mage)c).getHealCharge());
            if (c instanceof Warrior) System.out.println("    Shield: " + (((Warrior)c).isShielded() ? "active" : "inactive"));
            List<Item> inventory = c.getInventory().getItems();
            for (int j = 0; j < inventory.size(); j++) {
                System.out.println("    Item " + (j + 1) + ": " + inventory.get(j).getName());
            }
        }
        System.out.println();
    }

    /** Render alive units only; the legacy Battlefield printer does not filter eliminated units. */
    private void board() {
        Battlefield board = game.getBattlefield();
        System.out.println("    0 1 2 3 4 5 6 7");
        for (int row = 0; row < board.getRows(); row++) {
            System.out.print(" " + row + "  ");
            for (int col = 0; col < board.getCols(); col++) {
                char symbol = board.getTile(new Coordinate(row, col)).getDisplayCharacter();
                for (Character c : roster) {
                    if (!c.isEliminated() && c.getPosition() != null &&
                            c.getPosition().getRow() == row && c.getPosition().getCol() == col) {
                        symbol = c.getDisplayCharacter();
                        break;
                    }
                }
                System.out.print(symbol + " ");
            }
            System.out.println();
        }
        System.out.println("Uppercase = Player 1 | lowercase = Player 2 | W Warrior, A Archer, M Mage\n");
    }
}
