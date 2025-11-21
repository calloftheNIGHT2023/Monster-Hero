package legends.model;

public class Exoskeleton extends Monster {
    public Exoskeleton(String name, int level) {
        super(name, level,
                level * 8,
                level * 10,
                0.05 + level * 0.005
        );
    }
}
