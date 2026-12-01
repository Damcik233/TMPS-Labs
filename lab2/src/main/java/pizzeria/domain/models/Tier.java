package pizzeria.domain.models;

public enum Tier {
    GUEST(0), MEMBER(1), VIP(2);

    private final int level;

    Tier(int level) { this.level = level; }

    public boolean atLeast(Tier other) { return level >= other.level; }
}
