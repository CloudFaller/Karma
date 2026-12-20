package com.strikecannon.module;

public abstract class Setting {
    public final String name;
    protected Setting(String name) { this.name = name; }

    public static class Number extends Setting {
        public final double min, max, step; public double value;
        public Number(String name, double min, double max, double step, double value) {
            super(name); this.min = min; this.max = max; this.step = step; this.value = value;
        }
        public int asInt() { return (int) Math.round(value); }
        public void setFromFraction(double f) {
            double v = min + Math.max(0, Math.min(1, f)) * (max - min);
            value = Math.max(min, Math.min(max, Math.round(v / step) * step));
        }
        public double fraction() { return (value - min) / (max - min); }
    }

    public static class Mode extends Setting {
        public final String[] modes; public int index;
        public Mode(String name, int index, String... modes) { super(name); this.modes = modes; this.index = index; }
        public String get() { return modes[index]; }
        public void cycle() { index = (index + 1) % modes.length; }
    }
}
