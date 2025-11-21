package legends.party;

import java.util.List;
import legends.model.Hero;

public class Party {
    private final List<Hero> heroes;
    private int row;
    private int col;

    public Party(List<Hero> heroes) {
        this.heroes = heroes;
    }

    public List<Hero> getHeroes() {
        return heroes;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public void setPosition(int r, int c) {
        this.row = r;
        this.col = c;
    }

    public void printInfo() {
        for (Hero h : heroes) {
            System.out.println(h);
        }
    }
}
