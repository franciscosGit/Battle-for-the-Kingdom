README
(updated 12/16/2026)

# Object-Oriented Programming Team Project | Battle for the Kingdom
## Game Screenshots

### Battle for the Kingdom — Illustrated Edition
![Battle for the Kingdom - Gameplay](assets/characters/1.png)

![Battle for the Kingdom - Character Selection](assets/characters/2.png)

## Project Overview

A two-player, turn-based strategy game using Java. Each player commands a Warrior, Archer, and Mage. Players alternate turns moving characters, attacking opponents, using special abilities, and managing inventory. The objective is to eliminate all opposing characters.

## Team Members  

- Marina  
- Audrey  
- Swan  
- Kyle  
- Francisco  
- Jason  

The following is a generalized list of contributions from each student. It was very common for us to error check each other's code, resolve any outstanding issues, implement helper functions for each other, etc. 

| Name | Primary Contributions |
|---|---| 
| Marina | Movement Controller and Combat Controller classes; BFS pathfinding, custom exceptions, integration testing, automated testing scripts, GitHub Actions CI, movement documentation, console interface implementation; illustrated Swing UI and character sprites, GUI testing |
| Audrey | Character, Player, Warrior and Game Manager classes; UML diagram and general documentation  |
| Swan | Item, Health Potion, Inventory, and Inventory Manager classes |
| Kyle | Mage class, console interface implementation, documentation |
| Francisco Garcia | Match summary statistics service, console summary command, regression tests, and UML documentation |
| Jason | Battlefield, Coordinate, Tile, and Archer classes; Readme documentation |


## Features  

Here is a list of some notable features:

- If you are familiar with the core concepts of the Fire Emblem games, then you might feel right at home! 
- Numerous exception checks for unit movement, battle, invalid commands, and more
- Customizable board layout and size
- Info and stats on each character can be printed to the screen on demand
- Detailed algorithms for unit movement as well as testing scripts to ensure correctness
- Modular support for ease of implementing new items, character types, and tile types


## Class Design  

Some of the more prominent classes used in the program are listed below:  

| Class | Responsibility |
|---|---| 
| Battlefield | Acts as the game board where the action takes place! Creates and manages the board, checks for unit traversability, if a unit or coordinate is out-of-bounds, and prints the board to the console. |
| Tile (abstract) | The 2D board components that help build the battlefield. Includes obstacle tiles that hinder player units' movement as well as blocks ranged skills. |
| Coordinate | Allows an easy way to input, search, and view locations throughout the battlefield by using matrix-style coordinate notation. Quite useful for unit movement and pathfinding.|
| Player | Represents and manages each player and their characters in-game; 2 players is the default. Also checks for currently alive characters as well as if a loss condition has been triggered. |
| Character (abstract) | Holds the general info for all types of unit archetypes; warrior, archer, and mage are the default units. Includes unit stats like name, player owner, health, attack strength, movement and attack range, current position, and inventory items-- all of which can be printed to the screen. Also incorporates methods for defending, healing, attacking, using unique special abilities, and whether the unit has been eliminated.
| Warrior | A Character subclass. Warriors are frontline fighters that excel at melee combat. Their special ability, Shield, mitigates against and reduces incoming damage. |
| Archer | A Character subclass. Archers are keen at using range to their advantage and can fire at a hostile target several tiles away. Their special ability, Power Shot, deals significant damage-- but at the cost of a lengthy cooldown period. |
| Mage | A Character subclass. Mages tend to inflict massive damage at melee range, although this is tempered by their low health pool. Its unique ability, Heal, does just that-- it restores health to either itself or a friendly unit within 2 tiles. Contains 2 healing charges by default.  |
| Inventory | Models and manages an inventory bag of up to 3 stored items for each character. It can add, remove, or search for items, as well as check bag capacity and whether or not a bag is full. |
| Item (abstract) | Models a generic item object with a name and short description. |
| Health Potion | A usable item that restores a unit's HP. Also checks that the heal amount does not exceed the targeted unit's max HP. |
| Invalid Move / Invalid Action Exception | Exceptions thrown when character units attempt illegal game moves or actions. Examples include attacking an allied unit, attempting to use an unavailable special skill, moving outside the battlefield, transferring an item to a full inventory, or using a recovery potion when a unit is already at max health. |
| Inventory Manager | Facilitates item transfers between characters and processes character item use. |
| Movement Controller | Manages and governs character movement. For example, checks that a unit destination is valid and that the unit has the required movement range to reach it.  |
| Pathfinder | Searches for and confirms that a valid movement path exists for a unit.  |
| Combat Controller | Manages unit combat and special ability use. Checks for valid attack ranges and possible line-of-sight blocking (doubly important for units like Archer). |
| Match Summary | Produces immutable per-player snapshots of surviving units and total health. |
| Turn Movement Coordinator | Responsible for pairing and coordinating movement validation to the current game turn; works in sync with Game Manager.  |

### Test Classes  
These help assist with the overall integrity of the program by confirming that different segments of the program (i.e. movement, custom exceptions, combat) work as expected.

| Test Class | Function |
|---|---| 
| Combat Controller Test | Validates various scenarios which may be experienced during combat, such as diagonal or out-of-range melee attacks, obstacles blocking a unit's attack, or combining several special skills that shouldn't overwrite each other (like Defend + Warrior's Shield). |
| Exception Test | Validates that the custom exceptions are working with unit movement and actions. |
| Game Manager Integration Test | Tests for movement/action ownership, combat, defenses, and cooldowns. |
| Mage Healing Integration Test | Validates the Mage unit's healing parameters such as choosing a valid target, not consuming the unit's action on a failed heal, capping healing amount, etc. |
| Match Summary Test | Checks per-player health and survival totals, input validation, and snapshot immutability. |
| Pathfinder Test | Validates that unit movement and pathing is working as expected. |
| Real Movement Integration Test | Checks that obstacles and edge movement work as expected. |
| Turn Movement Test | Confirms that a player unit's movement is correctly calculated and the move-to destination location is valid. |




## Packages

Our package layout closely follows the layout recommended for our first project (and further refined from our second project).

| Package | Files |
|---|---| 
| App | `Main.java`, `ConsoleGame.java`, `VisualGame.java` |
| Docs | `MovementController.md`, `UML.pdf`, `OOP_Concepts_Report.md` |
| Model | `Player.java`, `Battlefield.java`, `Coordinate.java`, `Inventory.java`, `Character.java` (and its subclasses), `Tile.java` (and its subclasses), `Item.java` (and its subclasses) |
| Service | `GameManager.java`, `MovementController.java`, `CombatController.java`, `InventoryManager.java` |
| Exception | `InvalidMoveException.java`, `InvalidActionException.java` |
| Tests | `ExceptionTest.java`, `PathifinderTest.java` |

## Building  

This specific project was built entirely in VS Code using that program's recommended Java extensions and add-ons, including a JDK. Note that an in-program pdf viewer is required to observe the project's UML diagram.  


## Running the Game

Requires **JDK 21** and a terminal opened in the repository root. No external Java UI framework is required.

### Console game (required assignment interface)

```bash
bash scripts/run-game.sh
```

This launches the two-player console game. Type `help` to see available commands, `status` for player and character details, or `summary` for per-player match totals. The summary also appears when the game ends. Typical commands include `select 1`, `move 1 0`, `attack 4`, `special` (Warrior Shield), `defend`, `potion 1`, `transfer 2 1`, `end`, and `quit`. An attack or movement can only succeed if the game rules permit it. The current player and turn number are displayed. Defend does **not** end the turn; use `end` to hand control to the other player.

### Illustrated Swing edition (optional graphical interface)

```bash
bash scripts/run-visual-game.sh
```

This launches the graphical version on a machine with a desktop display (macOS, Windows, or Linux with Java 21 and GUI support). The script compiles `src/app/VisualGame.java` and opens a Java Swing window.

## Illustrated Swing Interface

`src/app/VisualGame.java` provides a separate visual presentation of the same strategy game. Its interface includes:

- An interactive **8 × 8 board**, including the two obstacle squares and all six starting characters.
- Six illustrated PNG portraits in `assets/characters/`: blue-themed Warrior, Archer, and Mage for Player 1, and red-themed counterparts for Player 2.
- Clickable action buttons for **Move, Attack, Special, Defend, Potion, Transfer, End turn, and New game**.
- A selected-character information panel displaying HP, attack range, damage, class-specific ability status, and inventory item count.
- Current-player indicator, selection outline, contextual guidance, action log, and victory dialog.

**How to play visually:** Click a living character belonging to the current player; select Move, Attack, Special, or Transfer and then click an appropriate tile/target. Defend, Potion, and (for Warriors) Shield act immediately when available. Use **End turn** to switch players. **New game** resets the board. Invalid actions produce feedback without crashing the application.

### Architecture and implementation

The two user interfaces share the same `model` and `service` packages. `VisualGame` delegates selection, movement, attacks, special abilities, item effects, and turn progression to `GameManager` instead of duplicating the combat or movement rules. `MovementController` and `Pathfinder` validate legal paths; `CombatController` validates combat and special abilities; `InventoryManager` handles potion use and transfers. Swing manages drawing, button input, portraits, and action messages only.

The portraits are loaded at runtime from `assets/characters/*.png`; launch the game from the project root using the included script so those files resolve correctly. If a portrait cannot be loaded, the game falls back to a letter-based tile display for that character.

### Automated testing

```bash
bash scripts/run-visual-tests.sh
bash scripts/run-rubric-audit.sh
```

The visual test script validates compilation, checks all six sprite files, and runs a scripted full console match through victory. The rubric audit checks gameplay and code structure. These tests do not replace manually checking the appearance and button interaction in the graphical window.

## Notable Design Decisions and Feedback

Some miscellaneous notes:

- The rough draft UML diagram has been a huge boon with regards to organizing all of our thoughts in brainstorming discussions. The importance of the diagram seems to magnify as the complexity of a project increases; it allows us to take on bite-sized chunks of the program without feeling overwhelmed and gives us a general understanding of how all the classes (and their parameters) interconnect and fit together.
- Likewise with the organization of our file packages-- keeping related classes together in a coordinated and common grouping helps with code readability and re-usability.
- Splitting classes and breaking them down into their own distinct functionalities helps with modularization of the program (i.e. avoiding the god class). For example, when working on the Archer class, it's not necessary to write the pathfinding, line-of-sight, or range checks for their movement and attack skills; the relevant pathfinding and movement controller classes can assist with that instead. This is something that I (Jason) needs to work on!

## Known Limitations  

- The Swing edition requires a graphical desktop and PNG assets in `assets/characters/`; the console edition runs in a terminal. Automated checks do not validate the graphical layout on every operating system.

Thanks for reading!  


## Bonus: Original Brainstorm Notes

Nothing here is final and is open to revisions; suggestions welcome!  

Some general important classes that spring to mind:
- A Battlefield class to represent the 2D board, similar to Project 2's warehouse grid.
  - It may include an abstract tile class again, with the ability to add or alter tiles if needed. The more modular, the better!
  - Each tile checks for traversability and line-of-sight (the latter is important for ranged unit skills).

- An abstract Unit / Character class
  - Warrior, Archer, and Mage may be derived subclasses.
  - It might hold information about a unit's hit points, movement points, attack strength, special skills, item inventory, etc.
      - Special skills can be an inherent part of the abstract Character class, or we can develop our own abstract Special Skills class to place            into it as a private data member.
      - Item inventory can be modeled as an ArrayList, making it easy to trade items between characters using ArrayList functions.

- A Player class to bundle all units, abilities, and possibly items together.
  - Holds specific instances of each unit character as private members.

- A way to keep track of turns
  - Each player is afforded one character move and one attack / special ability use per turn.
    - We can implement a class that acts like a counter, like movesLeft = 1 and attacksLeft = 1, then decrements accordingly after any move or             action is used. This might fit inside a Player class or Simulation class, for example. 
   
- A Simulation class that helps run the game
  - Might include turn checks, attack damage allocation, item use effects, movement, etc.

- A Movement class
  - Checks for valid unit pathing.
  - Total movement points should be modular and assigned by the Character class depending on the unit (ie Warrior moves 1 space, Archer moves 3)
 
- A Main Menu class
  - An example basic main menu:

| Main Menu |
|---        |
| Warrior   |
| Archer    |
| Mage      |
|           |
| End Turn  |
| Save      |
| Exit      |  

  - We could also show infographics about the current player, available units' current statistics like current HP / Max HP, and more.
  - Offers the player a series of commands, like 'Action', 'Move', 'Attack', 'Defend', or 'Use Item'
  - Could create a nested menu. For example, say we wanted to perform an action with our mage:

| Main Menu | Submenu 1  | Submenu 2                     |
|---        |---         |---                            |
| Warrior   |            |                               |
| Archer    |            |                               |
| >> Mage   | Move       | Move to coordinates           |
|           | Attack     | Attack coordinates            |
|           | Special    | Attack coordinates            |
|           | Defend     |                               |
|           | Use Item   | [Select item type from list]  |
|           | Trade Item | Trade with adjacent target    |
| End Turn  |            |                               |
| Save      |            |                               |
| Exit      |            |                               |

More to be added later...


## Interface design

`model.Usable` is the item-effect interface. `Item` implements it, concrete items such as `HealthPotion` supply the `use(Character)` behavior, and `InventoryManager` calls that contract through a `Usable` reference. This allows additional item effects without rewriting inventory use logic.

### Match summary verification

Run `bash scripts/run-match-summary-tests.sh` for the summary regression tests. The focused class diagram is in `docs/MatchSummary.puml` and the final page of `docs/UML.pdf`.
