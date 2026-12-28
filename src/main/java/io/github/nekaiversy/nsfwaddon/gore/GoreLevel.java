package io.github.nekaiversy.nsfwaddon.gore;

import java.util.Locale;

public enum GoreLevel {
    LOW, MEDIUM, HARD, REALISTIC;
    public String id() { return name().toLowerCase(Locale.ROOT); }
    public static GoreLevel parse(String id) {
        for (var level : values()) if (level.id().equals(id)) return level;
        return MEDIUM;
    }
    public float blood() { return this==LOW ? .25f : 1; }
    public boolean detailed() { return this==HARD || this==REALISTIC; }
    public int stage(double distance,int ticks) {
        if (!Double.isFinite(distance) || ticks<=0) return 0;
        return switch(this) {
            case LOW, MEDIUM -> 0;
            case HARD -> distance<8?0:distance<13?1:distance<21?2:distance<36?3:4;
            case REALISTIC -> distance<6?0:distance<10?1:distance<16||ticks<20?2:distance<26?3:distance<51?4:5;
        };
    }
    public boolean locked(double distance,int ticks) { return this==REALISTIC && stage(distance,ticks)>=3; }
}
