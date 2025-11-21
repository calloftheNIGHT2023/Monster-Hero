package legends.market;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import legends.items.Item;
import legends.items.Weapon;
import legends.items.Armor;
import legends.model.Hero;
import legends.party.Party;

public class Market {
    private final List<Item> items = new ArrayList<Item>();

    public Market(List<Item> items) {
        this.items.addAll(items);
    }

    public static Market exampleMarket() {
        List<Item> list = new ArrayList<Item>();
        list.add(new Weapon("Sword", 1, 200, 50, 1));
        list.add(new Weapon("Great Axe", 2, 400, 90, 2));
        list.add(new Armor("Leather Armor", 1, 150, 20));
        return new Market(list);
    }

    public void enter(Party party, Scanner in) {
        boolean done = false;
        while (!done) {
            System.out.println("--- Market ---");
            System.out.println("1) Buy");
            System.out.println("2) Leave");
            System.out.print("Choice: ");
            String line = legends.LegendsGame.readLineAndClear(in);
            if (line.equals("2")) {
                return;
            }
            if (!line.equals("1")) {
                continue;
            }

            java.util.List<Hero> heroes = party.getHeroes();
            for (int i = 0; i < heroes.size(); i++) {
                System.out.println((i + 1) + ") " + heroes.get(i));
            }
            System.out.print("Choose hero (or 0 to cancel): ");
            int idx;
                try {
                idx = Integer.parseInt(legends.LegendsGame.readLineAndClear(in));
            } catch (NumberFormatException e) {
                continue;
            }
            if (idx <= 0 || idx > heroes.size()) {
                continue;
            }
            Hero h = heroes.get(idx - 1);

            for (int i = 0; i < items.size(); i++) {
                Item it = items.get(i);
                System.out.printf("%d) %s  Lv:%d  Price:%d%n",
                        i + 1, it.getName(), it.getLevel(), it.getPrice());
            }
            System.out.print("Choose item to buy (0 cancel): ");
            int itemIdx;
            try {
                itemIdx = Integer.parseInt(legends.LegendsGame.readLineAndClear(in));
            } catch (NumberFormatException e) {
                continue;
            }
            if (itemIdx <= 0 || itemIdx > items.size()) {
                continue;
            }
            Item it = items.get(itemIdx - 1);

            if (h.getLevel() < it.getLevel()) {
                System.out.println("Hero level too low.");
                continue;
            }
            if (!h.spendGold(it.getPrice())) {
                System.out.println("Not enough gold.");
                continue;
            }
            if (it instanceof Weapon) {
                h.equipWeapon((Weapon) it);
                System.out.println(h.getName() + " equipped " + it.getName());
            } else if (it instanceof Armor) {
                h.equipArmor((Armor) it);
                System.out.println(h.getName() + " equipped " + it.getName());
            } else {
                System.out.println("Purchased " + it.getName());
            }
        }
    }
}
