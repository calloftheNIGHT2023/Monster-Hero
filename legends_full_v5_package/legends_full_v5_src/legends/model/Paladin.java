package legends.model;

public class Paladin extends Hero {
    public Paladin(String name, int level, int hp, int mp,
                   int strength, int dexterity, int agility, int gold) {
        super(name, level, hp, mp, strength, dexterity, agility, gold);
    }

    protected void applyFavoredStats() {
        strength = (int) Math.ceil(strength * 1.05);
        dexterity = (int) Math.ceil(dexterity * 1.05);
    }

    @Override
    public String getSkillName() {
        return "Holy Smite";
    }

    @Override
    public int getSkillMpCost() {
        return 25;
    }

    @Override
    public int castSkillOn(Monster target) {
        if (mp < getSkillMpCost()) {
            return 0;
        }
        mp -= getSkillMpCost();
        int dmg = (int) Math.round(strength * 1.2 + dexterity * 1.0);
        target.takeDamage(dmg);
        int heal = getMaxHp() / 5;
        hp = Math.min(getMaxHp(), hp + heal);
        System.out.println(name + " is healed for " + heal + " HP by holy energy.");
        return dmg;
    }
}
