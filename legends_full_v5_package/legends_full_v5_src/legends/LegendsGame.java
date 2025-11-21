package legends;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import legends.world.WorldMap;
import legends.world.TileType;
import legends.party.Party;
import legends.model.Hero;
import legends.model.Monster;
import legends.battle.BattleEngine;
import legends.market.Market;

public class LegendsGame {

    private static final int MAP_SIZE = 8;

    // ANSI color/style constants used by the banner and battle UI
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String ITALIC = "\u001B[3m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GREEN = "\u001B[32m";
    private static final String CYAN = "\u001B[36m";
    private static final String BLUE = "\u001B[34m";
    private static final String MAGENTA = "\u001B[35m";

    private final Scanner in = new Scanner(System.in);
    private final Random rng = new Random();

    private WorldMap map;
    private Party party;

    public void run() {
        printWelcome();
        initGame();
        gameLoop();
        System.out.println("Thanks for playing Monster&hero!");
    }

    private void printWelcome() {
        // Simple ASCII banner and interactive start menu
        while (true) {
            clearConsole();
            // Print banner with gradient coloring
            // Big ASCII 'Monster&hero' — outline/line style using / \ | _ -
            System.out.println(gradient(" __  __  _____  _   _  _____  _______  ______  _______  _____     _     _____   ____   ____  ", BOLD + ITALIC));
            System.out.println(gradient("|  \\/  ||  _  || \\ | ||  _  \\|__   __||  ____||__   __||  __ \\   | |   |  ___| / __ \\ / __ \\ ", BOLD + ITALIC));
            System.out.println(gradient("| \\  / || | | ||  \\| || | | |   | |   | |__      | |   | |__) |  | |   | |__  | |  | || |  | |", BOLD + ITALIC));
            System.out.println(gradient("| |\\/| || | | || . ` || | | |   | |   |  __|     | |   |  _  /   | |   |  __| | |  | || |  | |", BOLD + ITALIC));
            System.out.println(gradient("| |  | || |_| || |\\  || |_| |   | |   | |____    | |   | | \\ \\   | |___| |___ | |__| || |__| |", BOLD + ITALIC));
            System.out.println(gradient("|_|  |_| \\___/ |_| \\_||_____/   |_|   |______|   |_|   |_|  \\_\\  |_____|_____| \\____/  \\____/ ", BOLD + ITALIC));

            System.out.println(gradient(" __      __  _____   ", BOLD + ITALIC));
            System.out.println(gradient(" \\ \\    / / / ____|  ", BOLD + ITALIC));
            System.out.println(gradient("  \\ \\  / / | (___    ", BOLD + ITALIC));
            System.out.println(gradient("   \\ \\/ /   \\___ \\   ", BOLD + ITALIC));
            System.out.println(gradient("    \\  /    ____) |  ", BOLD + ITALIC));
            System.out.println(gradient("     \\/    |_____/   ", BOLD + ITALIC));

            System.out.println(gradient(" _    _  ______  _____   ____   _____   ____  ", BOLD + ITALIC));
            System.out.println(gradient("| |  | ||  ____||  __ \\ / __ \\ |  __ \\ / __ \\ ", BOLD + ITALIC));
            System.out.println(gradient("| |__| || |__   | |__) | |  | || |__) | |  | |", BOLD + ITALIC));
            System.out.println(gradient("|  __  ||  __|  |  _  /| |  | ||  _  /| |  | |", BOLD + ITALIC));
            System.out.println(gradient("| |  | || |____ | | \\ \\| |__| || | \\ \\| |__| |", BOLD + ITALIC));
            System.out.println(gradient("|_|  |_||______||_|  \\_\\\\____/ |_|  \\_\\\\____/ ", BOLD + ITALIC));

            System.out.println();
            System.out.println();
            System.out.println("Enter a number:");
            System.out.println("1) Start Game");
            System.out.println("2) View Instructions");
            System.out.println("3) Exit");
            System.out.print(": ");

            String line = LegendsGame.readLineAndClear(in);
            if (line.equals("1")) {
                return; // start the game
            } else if (line.equals("2")) {
                showInstructions();
            } else if (line.equals("3")) {
                System.out.println("Goodbye!");
                System.exit(0);
            } else {
                System.out.println("Invalid input. Press Enter to continue...");
                LegendsGame.readLineAndClear(in);
            }
        }
    }

    private void showInstructions() {
        clearConsole();
        System.out.println();
        System.out.println("=== Monster&hero ===");
        System.out.println();
        System.out.println("Controls:");
        System.out.println("  W/A/S/D - Move up/left/down/right on the map.");
        System.out.println("            Common tiles may trigger random battles.");
        System.out.println("  I       - Show detailed party info (HP/MP, stats, gold, equipment).");
        System.out.println("  M       - Enter the Market if you are standing on a Market tile.");
        System.out.println("  Q       - Quit the game.");
        System.out.println();
        System.out.println("Tiles:");
        System.out.println("  Inaccessible (red) - cannot be entered.");
        System.out.println("  Market (green)     - buy and equip weapons/armor.");
        System.out.println("  Common (blue)      - normal ground, battles may occur.");
        System.out.println("-------------------------------------");
        System.out.println("Press Enter to return to the main menu...");
        LegendsGame.readLineAndClear(in);
    }

    // Try to clear console for a cleaner 'new page' look. Works on Windows and
    // many UNIX terminals. This is optional and failures are ignored.
    private void clearConsole() {
        try {
            String os = System.getProperty("os.name");
            if (os != null && os.toLowerCase().contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\u001b[2J\u001b[H");
                System.out.flush();
            }
        } catch (Exception e) {
            // ignore - if we cannot clear, it's not fatal
        }
    }

    // Public static clear that other classes can call to create a new-page effect.
    public static void clearConsoleStatic() {
        try {
            String os = System.getProperty("os.name");
            if (os != null && os.toLowerCase().contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\u001b[2J\u001b[H");
                System.out.flush();
            }
        } catch (Exception e) {
            // ignore
        }
    }

    // Read a line from given scanner, trim it, then clear the console to create
    // a "new page" effect before the next output. Use this everywhere the user
    // inputs data so each step appears on its own page.
    public static String readLineAndClear(Scanner scanner) {
        String line = "";
        try {
            line = scanner.nextLine();
            if (line == null) {
                line = "";
            }
            line = line.trim();
        } catch (Exception e) {
            // if reading fails, return empty string
            line = "";
        }
        clearConsoleStatic();
        return line;
    }

    // Return the input string with a left-to-right color gradient applied.
    private String gradient(String text, String style) {
        String[] colors = new String[] { RED, YELLOW, GREEN, CYAN, BLUE, MAGENTA };
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            String color = colors[i % colors.length];
            sb.append(color).append(style).append(ch).append(RESET);
        }
        return sb.toString();
    }

    private void initGame() {
        map = WorldMap.generateRandom(MAP_SIZE, MAP_SIZE, rng);
        party = createInitialParty();
        int[] start = map.findAnyAccessible();
        party.setPosition(start[0], start[1]);
    }

    private Party createInitialParty() {
        System.out.print("How many heroes (1-3)? ");
        int count = readIntInRange(1, 3);

        List<Hero> heroes = new ArrayList<Hero>();
        for (int i = 0; i < count; i++) {
            System.out.println();
            System.out.println("Choose class for hero " + (i + 1) + ":");
            System.out.println("  1) Warrior  - Frontline fighter. High Strength & Agility,");
            System.out.println("                excels at physical attacks and close combat.");
            System.out.println("  2) Sorcerer - Powerful mage. High Dexterity & Agility,");
            System.out.println("                relies on spells and MP for burst damage.");
            System.out.println("  3) Paladin  - Holy knight. Balanced Strength & Dexterity,");
            System.out.println("                durable and versatile in both offense & defense.");
            System.out.print("Your choice (1-3): ");
            int choice = readIntInRange(1, 3);
            System.out.print("Enter hero name: ");
            String name = LegendsGame.readLineAndClear(in);
            if (name.isEmpty()) {
                name = "Hero" + (i + 1);
            }

            Hero h;
            if (choice == 1) {
                h = Hero.createWarrior(name);
            } else if (choice == 2) {
                h = Hero.createSorcerer(name);
            } else {
                h = Hero.createPaladin(name);
            }
            heroes.add(h);
        }
        return new Party(heroes);
    }

    private int readIntInRange(int lo, int hi) {
        while (true) {
            try {
                String line = LegendsGame.readLineAndClear(in);
                int x = Integer.parseInt(line);
                if (x < lo || x > hi) {
                    throw new NumberFormatException();
                }
                return x;
            } catch (NumberFormatException e) {
                System.out.print("Please enter an integer in [" + lo + "," + hi + "]: ");
            }
        }
    }

    private void gameLoop() {
        boolean running = true;
        while (running) {
            // clear screen at the start of each loop to create a new-page effect
            clearConsole();
            map.print(party);
            System.out.print("Enter command (W/A/S/D, I, M, Q): ");
            String line = LegendsGame.readLineAndClear(in);
            if (line.isEmpty()) {
                continue;
            }
            char c = Character.toUpperCase(line.charAt(0));

            switch (c) {
                case 'W':
                    move(-1, 0);
                    break;
                case 'S':
                    move(1, 0);
                    break;
                case 'A':
                    move(0, -1);
                    break;
                case 'D':
                    move(0, 1);
                    break;
                case 'I':
                    showInfo();
                    break;
                case 'M':
                    enterMarketIfAny();
                    break;
                case 'Q':
                    running = false;
                    break;
                default:
                    System.out.println("Unknown command.");
            }

            if (!running) {
                break;
            }

            TileType tile = map.getTileType(party.getRow(), party.getCol());
            if (tile == TileType.COMMON) {
                maybeStartBattle();
            }
        }
    }

    private void move(int dr, int dc) {
        int nr = party.getRow() + dr;
               int nc = party.getCol() + dc;
        if (!map.inBounds(nr, nc)) {
            System.out.println("You cannot move outside the world.");
            return;
        }
        if (map.getTileType(nr, nc) == TileType.INACCESSIBLE) {
            System.out.println("That tile is inaccessible.");
            return;
        }
        party.setPosition(nr, nc);
    }

    private void showInfo() {
        System.out.println("--- Party Info ---");
        party.printInfo();
    }

    private void enterMarketIfAny() {
        TileType tile = map.getTileType(party.getRow(), party.getCol());
        if (tile != TileType.MARKET) {
            System.out.println("No market here.");
            return;
        }
        Market market = Market.exampleMarket();
        market.enter(party, in);
    }

    private void maybeStartBattle() {
        if (rng.nextDouble() > 0.3) {
            return;
        }
        // Spawn monsters first so we can show them and allow preparation
        java.util.List<Monster> monsters = Monster.spawnForParty(party.getHeroes());
        // Preparation loop: user can choose to fight, flee, or prepare (use potions)
        while (true) {
            System.out.println("Monsters encountered:");
            for (int i = 0; i < monsters.size(); i++) {
                Monster m = monsters.get(i);
                System.out.println("  [" + (i + 1) + "] " + m.getName() + " (Tier " + m.getTier() + ") HP=" + m.getHp() + "/" + m.getMaxHp());
            }
            System.out.println();
            System.out.println("Choose:");
            System.out.println("  1) Fight");
            System.out.println("  2) Attempt to flee");
            System.out.println("  3) Prepare (use potions)");
            System.out.print(": ");

            String choice = LegendsGame.readLineAndClear(in);
            if (choice.equals("1")) {
                // start battle
                System.out.println("Battle starts!");
                BattleEngine engine = new BattleEngine(party.getHeroes(), monsters, rng, in);
                boolean heroesWin = engine.runBattle();
                if (!heroesWin) {
                    System.out.println("All heroes have fallen. Game over.");
                    System.exit(0);
                } else {
                    System.out.println("Heroes won the battle!");
                    Monster.rewardHeroes(party.getHeroes(), monsters);
                }
                break;
            } else if (choice.equals("2")) {
                // flee attempt: chance depends on party average agility and number of monsters
                double fleeChance = computeFleeChance(monsters);
                System.out.printf("Attempting to flee... (Chance: %.0f%%)\n", fleeChance * 100.0);
                if (rng.nextDouble() < fleeChance) {
                    System.out.println("You successfully fled from the battle.");
                    return;
                } else {
                    System.out.println("Flee failed! Battle starts!");
                    BattleEngine engine = new BattleEngine(party.getHeroes(), monsters, rng, in);
                    boolean heroesWin = engine.runBattle();
                    if (!heroesWin) {
                        System.out.println("All heroes have fallen. Game over.");
                        System.exit(0);
                    } else {
                        System.out.println("Heroes won the battle!");
                        Monster.rewardHeroes(party.getHeroes(), monsters);
                    }
                    break;
                }
            } else if (choice.equals("3")) {
                // Preparation: allow using potions on heroes
                while (true) {
                    System.out.println("Prepare - choose a hero to manage (0 to go back):");
                    java.util.List<Hero> heroes = party.getHeroes();
                    for (int i = 0; i < heroes.size(); i++) {
                        Hero h = heroes.get(i);
                        System.out.println("  " + (i + 1) + ") " + h.getName() + " HP=" + h.getHp() + "/" + h.getMaxHp() + " MP=" + h.getMp() + " (HP pots=" + h.getHealthPotions() + ", MP pots=" + h.getManaPotions() + ")");
                    }
                    System.out.print(": ");
                    String s = LegendsGame.readLineAndClear(in);
                    int idx = -1;
                    try {
                        idx = Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        idx = -1;
                    }
                    if (idx == 0) {
                        break; // back to main battle menu
                    }
                    if (idx < 1 || idx > heroes.size()) {
                        System.out.println("Invalid hero index.");
                        continue;
                    }
                    Hero h = heroes.get(idx - 1);
                    System.out.println("Selected " + h.getName() + ". Choose:");
                    System.out.println("  1) Use health potion");
                    System.out.println("  2) Use mana potion");
                    System.out.println("  3) Back");
                    System.out.print(": ");
                    String act = LegendsGame.readLineAndClear(in);
                    if (act.equals("1")) {
                        if (h.useHealthPotion()) {
                            System.out.println(h.getName() + " used a health potion. HP is now " + h.getHp() + "/" + h.getMaxHp());
                        } else {
                            System.out.println("No health potions left for " + h.getName());
                        }
                    } else if (act.equals("2")) {
                        if (h.useManaPotion()) {
                            System.out.println(h.getName() + " used a mana potion. MP is now " + h.getMp());
                        } else {
                            System.out.println("No mana potions left for " + h.getName());
                        }
                    } else {
                        // back to hero selection
                    }
                }
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
        // Compute flee chance based on party average agility and number of monsters.
        // Formula (tunable): base + agility factor - per-monster penalty, clamped [0.05,0.95].
        private double computeFleeChance(java.util.List<Monster> monsters) {
            java.util.List<Hero> heroes = party.getHeroes();
            if (heroes == null || heroes.isEmpty()) {
                return 0.05; // very low chance if no heroes (shouldn't happen)
            }
            double sumAg = 0.0;
            for (Hero h : heroes) {
                sumAg += h.getAgility();
            }
            double avgAg = sumAg / heroes.size();

            // Normalize agility into a factor (e.g., avgAg around 10-25 maps to 0.0-0.6)
            double agFactor = avgAg / 40.0; // conservative scaling

            // Each extra monster reduces chance
            double monsterPenalty = monsters.size() * 0.15;

            double base = 0.15;
            double chance = base + agFactor - monsterPenalty;

            if (chance < 0.05) chance = 0.05;
            if (chance > 0.95) chance = 0.95;
            return chance;
        }
}
