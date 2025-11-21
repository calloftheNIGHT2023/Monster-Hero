package legends.battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import legends.model.Hero;
import legends.model.Monster;

public class BattleEngine {
    private final List<Hero> heroes;
    private final List<Monster> monsters;
    private final Random rng;
    private final Scanner in;

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String CYAN = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";

    public BattleEngine(List<Hero> heroes, List<Monster> monsters, Random rng, Scanner in) {
        this.heroes = heroes;
        this.monsters = monsters;
        this.rng = rng;
        this.in = in;
    }

    public boolean runBattle() {
        System.out.println("--- Battle Start ---");
        while (anyAliveHero() && anyAliveMonster()) {
            // clear screen each round to give a fresh view
            legends.LegendsGame.clearConsoleStatic();
            printStatus();
            heroesTurn();
            if (!anyAliveMonster()) {
                break;
            }
            monstersTurn();
            for (Hero h : heroes) {
                if (h.isAlive()) {
                    h.regenAfterRound();
                }
            }
        }
        System.out.println("--- Battle End ---");
        return anyAliveHero();
    }

    private void printStatus() {
        System.out.println("Heroes:");
        for (Hero h : heroes) {
            String name = String.format("%-12s", h.getName());
            String hp = hpBar(h.getHp(), h.getMaxHp(), 20);
            String mp = mpBar(h.getMp(), h.getMaxMp(), 10);
            System.out.println("  " + name + " " + hp + "  MP:" + mp.replace("[", ":[") );
            System.out.println("     HP=" + h.getHp() + "/" + h.getMaxHp() + "  MP=" + h.getMp() + "  HP Pots=" + h.getHealthPotions() + " MP Pots=" + h.getManaPotions());
        }
        System.out.println("Monsters:");
        for (int i = 0; i < monsters.size(); i++) {
            Monster m = monsters.get(i);
            String bar = hpBar(m.getHp(), m.getMaxHp(), 20);
            String name = String.format("%-12s", m.getName());
            System.out.println("  [" + (i + 1) + "] " + name + " [" + m.getTier() + "] " + bar + " HP=" + m.getHp() + "/" + m.getMaxHp());
        }
    }

    private String hpBar(int hp, int maxHp, int width) {
        if (maxHp <= 0) {
            maxHp = 1;
        }
        double ratio = (double) hp / maxHp;
        if (ratio < 0.0) {
            ratio = 0.0;
        }
        int filled = (int) Math.round(Math.min(1.0, ratio) * width);
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        // choose color by health level
        String fillColor = GREEN;
        if (ratio <= 0.3) {
            fillColor = RED;
        } else if (ratio <= 0.6) {
            fillColor = YELLOW;
        }
        for (int i = 0; i < width; i++) {
            if (i < filled) {
                sb.append(fillColor).append("█").append(RESET);
            } else {
                sb.append(" ");
            }
        }
        sb.append("]");
        // append percentage
        int percent = (int) Math.round(ratio * 100);
        sb.append(" ").append(percent).append("%");
        return sb.toString();
    }

    private String mpBar(int mp, int maxMp, int width) {
        if (maxMp <= 0) {
            maxMp = 1;
        }
        double ratio = (double) mp / maxMp;
        if (ratio < 0.0) {
            ratio = 0.0;
        }
        int filled = (int) Math.round(Math.min(1.0, ratio) * width);
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < width; i++) {
            if (i < filled) {
                sb.append(CYAN).append("█").append(RESET);
            } else {
                sb.append(" ");
            }
        }
        sb.append("]");
        int percent = (int) Math.round(ratio * 100);
        sb.append(" ").append(percent).append("%");
        return sb.toString();
    }

    private void heroesTurn() {
        System.out.println("Heroes' turn:");
        for (Hero h : heroes) {
            if (!h.isAlive()) {
                continue;
            }
            heroAction(h);
            if (!anyAliveMonster()) {
                return;
            }
        }
    }

    private void heroAction(Hero h) {
        while (true) {
            System.out.println();
            System.out.println("Action for " + h.getName() + ":");
            System.out.println("  1) Normal Attack");
            System.out.println("  2) Use Skill (" + h.getSkillName() + ", MP cost: " + h.getSkillMpCost() + ")");
            System.out.println("  3) Use Health Potion (+" + h.getHealthPotionHealAmount() + " HP)");
            System.out.println("  4) Use Mana Potion (+" + h.getManaPotionRestoreAmount() + " MP)");
            System.out.println("  5) Skip");
            System.out.print("Choose (1-5): ");

            int choice;
                try {
                    choice = Integer.parseInt(legends.LegendsGame.readLineAndClear(in));
                } catch (NumberFormatException e) {
                continue;
            }

            switch (choice) {
                case 1:
                    normalAttack(h);
                    return;
                case 2:
                    if (h.getMp() < h.getSkillMpCost()) {
                        System.out.println("Not enough MP to use " + h.getSkillName() + ".");
                        break;
                    }
                    skillAttack(h);
                    return;
                case 3:
                    if (h.useHealthPotion()) {
                        System.out.println(h.getName() + " used a health potion. HP is now " + h.getHp() + "/" + h.getMaxHp());
                        System.out.println("    " + h.getName() + " " + hpBar(h.getHp(), h.getMaxHp(), 20));
                        return;
                    } else {
                        System.out.println("No health potions left!");
                        break;
                    }
                case 4:
                    if (h.useManaPotion()) {
                        System.out.println(h.getName() + " used a mana potion. MP is now " + h.getMp());
                        System.out.println("    " + h.getName() + " " + mpBar(h.getMp(), h.getMaxMp(), 10));
                        return;
                    } else {
                        System.out.println("No mana potions left!");
                        break;
                    }
                case 5:
                    System.out.println(h.getName() + " skips the turn.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private Monster chooseTarget() {
        List<Monster> alive = new ArrayList<Monster>();
        for (Monster m : monsters) {
            if (m.isAlive()) {
                alive.add(m);
            }
        }
        if (alive.isEmpty()) {
            return null;
        }
        if (alive.size() == 1) {
            return alive.get(0);
        }
        System.out.print("Choose target monster by index: ");
        int idx;
        try {
            idx = Integer.parseInt(legends.LegendsGame.readLineAndClear(in));
        } catch (NumberFormatException e) {
            return alive.get(0);
        }
        if (idx <= 0 || idx > monsters.size() || !monsters.get(idx - 1).isAlive()) {
            return alive.get(0);
        }
        return monsters.get(idx - 1);
    }

    private void normalAttack(Hero h) {
        Monster target = chooseTarget();
        if (target == null) {
            return;
        }
        int dmg = h.calcAttackDamage();
        if (rng.nextDouble() < target.getDodgeChance()) {
            System.out.println(YELLOW + target.getName() + " dodged " + h.getName() + "'s attack!" + RESET);
        } else {
            target.takeDamage(dmg);
            System.out.println(h.getName() + " attacked " + target.getName() + " for " + RED + dmg + RESET + " damage.");
            System.out.println("    " + target.getName() + " " + hpBar(target.getHp(), target.getMaxHp(), 20)
                    + " HP=" + target.getHp() + "/" + target.getMaxHp());
        }
    }

    private void skillAttack(Hero h) {
        Monster target = chooseTarget();
        if (target == null) {
            return;
        }
        if (rng.nextDouble() < target.getDodgeChance()) {
            System.out.println(YELLOW + target.getName() + " dodged " + h.getName() + "'s skill!" + RESET);
        } else {
            int dmg = h.castSkillOn(target);
            System.out.println(h.getName() + " used " + h.getSkillName() + " on "
                    + target.getName() + " for " + RED + dmg + RESET + " damage.");
            System.out.println("    " + target.getName() + " " + hpBar(target.getHp(), target.getMaxHp(), 20)
                    + " HP=" + target.getHp() + "/" + target.getMaxHp());
        }
    }

    private void monstersTurn() {
        System.out.println("Monsters' turn:");
        for (Monster m : monsters) {
            if (!m.isAlive()) {
                continue;
            }
            Hero target = pickRandomAliveHero();
            if (target == null) {
                return;
            }
            int dmg = m.getBaseDamage();
            if (rng.nextDouble() < target.getDodgeChance()) {
                System.out.println(YELLOW + target.getName() + " dodged " + m.getName() + "'s attack!" + RESET);
            } else {
                target.takeDamage(dmg);
                System.out.println(m.getName() + " hit " + target.getName()
                        + " for " + RED + dmg + RESET + " damage.");
                System.out.println("    " + target.getName() + " " + hpBar(target.getHp(), target.getMaxHp(), 20)
                        + " HP=" + target.getHp() + "/" + target.getMaxHp());
            }
        }
    }

    private boolean anyAliveHero() {
        for (Hero h : heroes) {
            if (h.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private boolean anyAliveMonster() {
        for (Monster m : monsters) {
            if (m.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private Hero pickRandomAliveHero() {
        List<Hero> alive = new ArrayList<Hero>();
        for (Hero h : heroes) {
            if (h.isAlive()) {
                alive.add(h);
            }
        }
        if (alive.isEmpty()) {
            return null;
        }
        return alive.get(rng.nextInt(alive.size()));
    }
}
