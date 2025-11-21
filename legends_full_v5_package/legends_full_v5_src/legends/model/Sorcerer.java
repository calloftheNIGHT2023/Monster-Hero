package legends.model;

public class Sorcerer extends Hero {
    public Sorcerer(String name, int level, int hp, int mp,
                    int strength, int dexterity, int agility, int gold) {
        super(name, level, hp, mp, strength, dexterity, agility, gold);
    }

    protected void applyFavoredStats() {
        dexterity = (int) Math.ceil(dexterity * 1.05);
        agility = (int) Math.ceil(agility * 1.05);
    }

    @Override
    public String getSkillName() {
        return "Arcane Blast";
    }

    @Override
    public int getSkillMpCost() {
        return 30;
    }

    @Override
    public int castSkillOn(Monster target) {
        if (mp < getSkillMpCost()) {
            return 0;
        }
        mp -= getSkillMpCost();
        int dmg = (int) Math.round(dexterity * 1.5 + strength * 0.5);
        target.takeDamage(dmg);
        return dmg;
    }
}
