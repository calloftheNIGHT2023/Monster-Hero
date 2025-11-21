package legends.model;

public class Dragon extends Monster {
    public Dragon(String name, int level) {
        super(name, level,
                level * 12,
                level * 4,
                0.08 + level * 0.01
        );
    }
}
