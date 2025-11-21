package legends.model;

import legends.battle.Fighter;
import legends.items.Weapon;
import legends.items.Armor;

public abstract class Hero implements Fighter {
    protected String name;
    protected int level;
    protected int exp;
    protected int hp;
    protected int mp;
    protected int maxMp;
    protected int strength;
    protected int dexterity;
    protected int agility;
    protected int gold;

    protected Weapon equippedWeapon;
    protected Armor equippedArmor;

    protected int healthPotions;
    protected int manaPotions;

    protected Hero(String name, int level, int hp, int mp,
                   int strength, int dexterity, int agility, int gold) {
        this.name = name;
        this.level = level;
        this.hp = hp;
        this.mp = mp;
        this.maxMp = mp;
        this.strength = strength;
        this.dexterity = dexterity;
        this.agility = agility;
        this.gold = gold;
        this.healthPotions = 3;
        this.manaPotions = 1;
    }

    public static Hero createWarrior(String name) {
        int level = 1;
        int hp = level * 100;
        int mp = 80;
        int strength = 22;
        int dexterity = 10;
        int agility = 16;
        int gold = 300;
        return new Warrior(name, level, hp, mp, strength, dexterity, agility, gold);
    }

    public static Hero createSorcerer(String name) {
        int level = 1;
        int hp = level * 100;
        int mp = 120;
        int strength = 12;
        int dexterity = 22;
        int agility = 18;
        int gold = 300;
        return new Sorcerer(name, level, hp, mp, strength, dexterity, agility, gold);
    }

    public static Hero createPaladin(String name) {
        int level = 1;
        int hp = level * 100;
        int mp = 100;
        int strength = 20;
        int dexterity = 18;
        int agility = 12;
        int gold = 300;
        return new Paladin(name, level, hp, mp, strength, dexterity, agility, gold);
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void takeDamage(int dmg) {
        int reduced = dmg - getArmorReduction();
        if (reduced < 0) {
            reduced = 0;
        }
        hp = Math.max(0, hp - reduced);
    }

    public String getName() {
        return name;
    }

    public double getDodgeChance() {
        return agility * 0.002;
    }

    public int getArmorReduction() {
        return equippedArmor == null ? 0 : equippedArmor.getReduction();
    }

    public int calcAttackDamage() {
        int weaponDamage = (equippedWeapon == null ? 0 : equippedWeapon.getDamage());
        double raw = strength * 1.0 + weaponDamage * 0.5;
        return (int) Math.round(raw);
    }

    public void regenAfterRound() {
        hp = Math.min(getMaxHp(), (int) Math.ceil(hp * 1.1));
        mp = Math.min(getMaxMp(), (int) Math.ceil(mp * 1.05));
    }

    public void gainGold(int amount) {
        gold += amount;
    }

    public boolean spendGold(int amount) {
        if (gold < amount) {
            return false;
        }
        gold -= amount;
        return true;
    }

    public void gainExp(int amount) {
        exp += amount;
        while (exp >= level * 10) {
            exp -= level * 10;
            levelUp();
        }
    }

    protected void levelUp() {
        level++;
        hp = level * 100;
        maxMp = (int) Math.ceil(maxMp * 1.1);
        mp = Math.min(maxMp, (int) Math.ceil(mp * 1.1));
        strength = (int) Math.ceil(strength * 1.05);
        dexterity = (int) Math.ceil(dexterity * 1.05);
        agility = (int) Math.ceil(agility * 1.05);
        applyFavoredStats();
        System.out.println(name + " leveled up to " + level + "!");
    }

    public int getMaxMp() {
        return maxMp;
    }

    protected abstract void applyFavoredStats();

    public abstract String getSkillName();
    public abstract int getSkillMpCost();
    public abstract int castSkillOn(Monster target);

    public int getHealthPotions() {
        return healthPotions;
    }

    public int getManaPotions() {
        return manaPotions;
    }

    public void addHealthPotion() {
        healthPotions++;
    }

    public void addManaPotion() {
        manaPotions++;
    }

    public int getHealthPotionHealAmount() {
        return getMaxHp() / 2;
    }

    public int getManaPotionRestoreAmount() {
        return 50;
    }

    public boolean useHealthPotion() {
        if (healthPotions <= 0) {
            return false;
        }
        healthPotions--;
        int heal = getHealthPotionHealAmount();
        hp = Math.min(getMaxHp(), hp + heal);
        return true;
    }

    public boolean useManaPotion() {
        if (manaPotions <= 0) {
            return false;
        }
        manaPotions--;
        int restore = getManaPotionRestoreAmount();
        mp = Math.min(getMaxMp(), mp + restore);
        return true;
    }

    public void equipWeapon(Weapon w) {
        this.equippedWeapon = w;
    }

    public void equipArmor(Armor a) {
        this.equippedArmor = a;
    }

    public void reviveAtHalf() {
        this.hp = getMaxHp() / 2;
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

    public int getMp() {
        return mp;
    }

    public int getGold() {
        return gold;
    }

    public int getStrength() {
        return strength;
    }

    public int getDexterity() {
        return dexterity;
    }

    public int getAgility() {
        return agility;
    }

    @Override
    public String toString() {
        return String.format(
                "%s (Lv %d) HP=%d/%d MP=%d STR=%d DEX=%d AGI=%d Gold=%d HP Pots=%d MP Pots=%d",
                name, level, hp, getMaxHp(), mp, getMaxMp(), strength, dexterity, agility, gold,
                healthPotions, manaPotions);
    }
}
