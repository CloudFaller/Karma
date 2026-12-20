package com.strikecannon.module;

public final class Modules {
    public static final Module CANNON = new Module("Orbital Strike Cannon", "Fire at the block you look at");
    public static final Setting.Mode MODE = new Setting.Mode("Mode", 0, "Nuke", "Stab Shot", "Wither Cannon");
    public static final Setting.Number AMOUNT = new Setting.Number("Amount", 1, 500, 1, 150);
    public static final Setting.Number RADIUS = new Setting.Number("Radius", 1, 40, 1, 12);
    public static final Setting.Number HEIGHT = new Setting.Number("Height", 10, 250, 5, 60);
    static { CANNON.settings.add(MODE); CANNON.settings.add(AMOUNT); CANNON.settings.add(RADIUS); CANNON.settings.add(HEIGHT); }
    private Modules() {}
}
