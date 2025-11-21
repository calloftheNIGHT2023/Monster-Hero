package legends.world;

import java.util.Random;
import legends.party.Party;

public class WorldMap {
    private final int rows;
    private final int cols;
    private final TileType[][] grid;

    private static final String RESET = "\u001B[0m";
    private static final String BG_RED = "\u001B[41m";
    private static final String BG_GREEN = "\u001B[42m";
    private static final String BG_BLUE = "\u001B[44m";
    private static final String BG_YELLOW = "\u001B[43m";
    private static final String FG_WHITE = "\u001B[37m";

    public WorldMap(int rows, int cols, TileType[][] grid) {
        this.rows = rows;
        this.cols = cols;
        this.grid = grid;
    }

    public static WorldMap generateRandom(int rows, int cols, Random rng) {
        TileType[][] g = new TileType[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double x = rng.nextDouble();
                if (x < 0.2) {
                    g[r][c] = TileType.INACCESSIBLE;
                } else if (x < 0.5) {
                    g[r][c] = TileType.MARKET;
                } else {
                    g[r][c] = TileType.COMMON;
                }
            }
        }
        return new WorldMap(rows, cols, g);
    }

    public boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    public TileType getTileType(int r, int c) {
        return grid[r][c];
    }

    public int[] findAnyAccessible() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] != TileType.INACCESSIBLE) {
                    return new int[]{ r, c };
                }
            }
        }
        return new int[]{ 0, 0 };
    }

    public void print(Party party) {
        System.out.println("World Map:");
        // column headers
        StringBuilder header = new StringBuilder();
        header.append("   ");
        for (int c = 0; c < cols; c++) {
            header.append(String.format(" %2d", c));
        }
        System.out.println(header.toString());

        for (int r = 0; r < rows; r++) {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%2d ", r));
            for (int c = 0; c < cols; c++) {
                boolean isHero = (r == party.getRow() && c == party.getCol());
                TileType t = grid[r][c];
                String cell;
                if (isHero) {
                    cell = BG_YELLOW + FG_WHITE + "H " + RESET;
                } else if (t == TileType.INACCESSIBLE) {
                    cell = BG_RED + " X" + RESET;
                } else if (t == TileType.MARKET) {
                    cell = BG_GREEN + " $" + RESET;
                } else {
                    cell = BG_BLUE + "  " + RESET;
                }
                sb.append("[").append(cell).append("]");
            }
            System.out.println(sb.toString());
        }
        printLegend();
    }

    private void printLegend() {
        System.out.println("Legend:");
        System.out.println("[" + BG_YELLOW + FG_WHITE + "H " + RESET + "] Hero position");
        System.out.println("[" + BG_RED + " X" + RESET + "] Inaccessible");
        System.out.println("[" + BG_GREEN + " $" + RESET + "] Market");
        System.out.println("[" + BG_BLUE + "  " + RESET + "] Common (battle may happen)");
    }
}
