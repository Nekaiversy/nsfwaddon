package io.github.nekaiversy.nsfwaddon.gore;

import java.util.Locale;

public enum GoreLevel {
    LOW, MEDIUM, HARD, REALISTIC, EXTREME;
    public String id() { return name().toLowerCase(Locale.ROOT); }
    public static GoreLevel parse(String id) {
        for (var level : values()) if (level.id().equals(id)) return level;
        return MEDIUM;
    }
    public float blood() { return this==LOW ? .25f : 1; }
    public boolean detailed() { return ordinal() >= HARD.ordinal(); }
    public boolean realistic() { return ordinal() >= REALISTIC.ordinal(); }
    public boolean extreme() { return this == EXTREME; }
    public int stage(double distance,int ticks) {
        if (!Double.isFinite(distance) || ticks<=0) return 0;
        return switch(this) {
            case LOW, MEDIUM -> 0;
            case HARD -> distance<8?0:distance<13?1:distance<21?2:distance<36?3:4;
            case REALISTIC -> distance<6?0:distance<10?1:distance<16||ticks<20?2:distance<26?3:distance<51?4:5;
            case EXTREME -> distance<4?0:distance<7?1:distance<11?2:distance<17||ticks<14?3:distance<28?4:distance<45?5:6;
        };
    }
    public boolean locked(double distance,int ticks) { return realistic() && stage(distance,ticks)>=3; }
}
