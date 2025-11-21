package legends.model;

public class Warrior extends Hero {
    public Warrior(String name, int level, int hp, int mp,
                   int strength, int dexterity, int agility, int gold) {
        super(name, level, hp, mp, strength, dexterity, agility, gold);
    }

    protected void applyFavoredStats() {
        strength = (int) Math.ceil(strength * 1.05);
        agility = (int) Math.ceil(agility * 1.05);
    }

    @Override
    public String getSkillName() {
        return "Power Strike";
    }

    @Override
    public int getSkillMpCost() {
        return 20;
    }

    @Override
    public int castSkillOn(Monster target) {
        if (mp < getSkillMpCost()) {
            return 0;
        }
        mp -= getSkillMpCost();
        int base = calcAttackDamage();
        int dmg = (int) Math.round(base * 1.5);
        target.takeDamage(dmg);
        return dmg;
    }
}
