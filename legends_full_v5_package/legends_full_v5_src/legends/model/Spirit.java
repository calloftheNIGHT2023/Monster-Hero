package legends.model;

public class Spirit extends Monster {
    public Spirit(String name, int level) {
        super(name, level,
                level * 10,
                level * 4,
                0.15 + level * 0.02
        );
    }
}
