package dev.monovisuals;

public enum Module {
    WATERMARK("watermark", false, 4, 4),
    INFO("info", true, 4, 20),
    POTIONS("potions", true, 4, 68),
    ARMOR("armor", false, 4, 140),
    KEYSTROKES("keystrokes", false, 120, 4),
    DEATH("death", false, 120, 60),
    CROSSHAIR("crosshair", true, -1, -1),
    LOW_HEALTH("low_health", false, -1, -1);

    public final String id;
    public boolean enabled;
    public int x, y;

    Module(String id, boolean enabled, int x, int y) {
        this.id = id;
        this.enabled = enabled;
        this.x = x;
        this.y = y;
    }

    public boolean movable() {
        return x >= 0;
    }
}
