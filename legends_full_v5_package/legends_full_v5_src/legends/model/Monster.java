package legends.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import legends.battle.Fighter;
import legends.items.Item;
import legends.items.Weapon;
import legends.items.Armor;

public abstract class Monster implements Fighter {
    protected String name;
    protected int level;
    protected int hp;
    protected int baseDamage;
    protected int defense;
    protected double dodge;

    protected Monster(String name, int level, int baseDamage, int defense, double dodge) {
        this.name = name;
        this.level = level;
        this.hp = level * 100;
        this.baseDamage = baseDamage;
        this.defense = defense;
        this.dodge = dodge;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void takeDamage(int dmg) {
        int reduced = dmg - defense;
        if (reduced < 0) {
            reduced = 0;
        }
        hp = Math.max(0, hp - reduced);
    }

    public String getName() {
        return name;
    }

    public double getDodgeChance() {
        return dodge;
    }

    public int getBaseDamage() {
        return baseDamage;
    }

    public int getDefense() {
        return defense;
    }

    public int getLevel() {
        return level;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return level * 100;
    }

    public String getTier() {
        return (level <= 2) ? "Beginner" : "Advanced";
    }

    @Override
    public String toString() {
        return String.format("%s [%s] (Lv %d) HP=%d DMG=%d DEF=%d DODGE=%.2f",
                name, getTier(), level, hp, baseDamage, defense, dodge);
    }

    public static List<Monster> spawnForParty(java.util.List<Hero> heroes) {
        int maxLevel = 1;
        for (Hero h : heroes) {
            maxLevel = Math.max(maxLevel, h.getLevel());
        }
        int n = heroes.size();
        List<Monster> result = new ArrayList<Monster>();
        Random rng = new Random();

        String[] beginnerDragons = { "Young Red Dragon", "Whelp Flamewing", "Tiny Ember Drake" };
        String[] beginnerExos = { "Rusty Shell", "Bronze Carapace", "Cracked Exoskeleton" };
        String[] beginnerSpirits = { "Faint Spirit", "Whispering Shade", "Lost Soul" };

        String[] advancedDragons = { "Ancient Red Dragon", "Crimson Tyrant", "Skyflame Dragon" };
        String[] advancedExos = { "Iron Wall", "Titan Shell", "Obsidian Carapace" };
        String[] advancedSpirits = { "Wailing Banshee", "Void Wraith", "Nightmare Spirit" };

        // Use registered factories when available (factory/registry pattern)
        for (int i = 0; i < n; i++) {
            boolean beginner = (maxLevel <= 2);
            int typeIdx = rng.nextInt(3);
            String chosenType = null;
            String chosenName = null;
            if (typeIdx == 0) {
                chosenType = "Dragon";
                chosenName = beginner
                        ? beginnerDragons[rng.nextInt(beginnerDragons.length)]
                        : advancedDragons[rng.nextInt(advancedDragons.length)];
            } else if (typeIdx == 1) {
                chosenType = "Exoskeleton";
                chosenName = beginner
                        ? beginnerExos[rng.nextInt(beginnerExos.length)]
                        : advancedExos[rng.nextInt(advancedExos.length)];
            } else {
                chosenType = "Spirit";
                chosenName = beginner
                        ? beginnerSpirits[rng.nextInt(beginnerSpirits.length)]
                        : advancedSpirits[rng.nextInt(advancedSpirits.length)];
            }

            // If registry has factory for chosen type, use it. Otherwise fall back to constructors.
            try {
                if (legends.factory.MonsterRegistry.has(chosenType)) {
                    legends.factory.MonsterFactory fac = legends.factory.MonsterRegistry.get(chosenType);
                    Monster m = fac.create(chosenName, maxLevel);
                    result.add(m);
                } else {
                    if ("Dragon".equals(chosenType)) {
                        result.add(new Dragon(chosenName, maxLevel));
                    } else if ("Exoskeleton".equals(chosenType)) {
                        result.add(new Exoskeleton(chosenName, maxLevel));
                    } else {
                        result.add(new Spirit(chosenName, maxLevel));
                    }
                }
            } catch (Exception e) {
                // on any failure, fall back to simple constructor
                if ("Dragon".equals(chosenType)) {
                    result.add(new Dragon(chosenName, maxLevel));
                } else if ("Exoskeleton".equals(chosenType)) {
                    result.add(new Exoskeleton(chosenName, maxLevel));
                } else {
                    result.add(new Spirit(chosenName, maxLevel));
                }
            }
        }
        return result;
    }

    public static void rewardHeroes(java.util.List<Hero> heroes, java.util.List<Monster> monsters) {
        int goldReward = 0;
        List<Item> loot = new ArrayList<Item>();
        Random rng = new Random();

        for (Monster m : monsters) {
            int baseGold = m.level * 50;
            goldReward += baseGold;
            if (m instanceof Dragon) {
                goldReward += m.level * 50;
                loot.add(new Weapon("Dragonfang Greatsword (Lv " + m.level + ")",
                        m.level,
                        m.level * 300,
                        m.level * 40,
                        2));
            } else if (m instanceof Exoskeleton) {
                goldReward += m.level * 30;
                loot.add(new Armor("Exo Plate Armor (Lv " + m.level + ")",
                        m.level,
                        m.level * 250,
                        m.level * 30));
            } else if (m instanceof Spirit) {
                goldReward += m.level * 40;
                loot.add(new Weapon("Spirit Wand (Lv " + m.level + ")",
                        m.level,
                        m.level * 220,
                        m.level * 25,
                        1));
            }

            if (rng.nextDouble() < 0.30) {
                if (!heroes.isEmpty()) {
                    heroes.get(0).addHealthPotion();
                }
            }
            if (rng.nextDouble() < 0.20) {
                if (!heroes.isEmpty()) {
                    heroes.get(0).addManaPotion();
                }
            }
        }

        int expReward = monsters.size() * 2;

        System.out.println("Battle rewards:");
        System.out.println("  Total Gold: " + goldReward);
        System.out.println("  EXP per surviving hero: " + expReward);
        if (!loot.isEmpty()) {
            System.out.println("  Loot dropped:");
            for (Item it : loot) {
                System.out.println("    - " + it.toString());
            }
        }

        int aliveCount = 0;
        for (Hero h : heroes) {
            if (h.isAlive()) {
                aliveCount++;
            }
        }
        int goldPerHero = aliveCount > 0 ? goldReward / aliveCount : 0;

        for (Hero h : heroes) {
            if (!h.isAlive()) {
                h.reviveAtHalf();
            } else {
                h.gainGold(goldPerHero);
                h.gainExp(expReward);
            }
        }

        if (!heroes.isEmpty() && !loot.isEmpty()) {
            Hero first = heroes.get(0);
            System.out.println("Equipping loot to " + first.getName() + ":");
            for (Item it : loot) {
                if (it instanceof Weapon) {
                    first.equipWeapon((Weapon) it);
                    System.out.println("  Equipped weapon: " + it.getName());
                } else if (it instanceof Armor) {
                    first.equipArmor((Armor) it);
                    System.out.println("  Equipped armor: " + it.getName());
                }
            }
        }
    }
}
