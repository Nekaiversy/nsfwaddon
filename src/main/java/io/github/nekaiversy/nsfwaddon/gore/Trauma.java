package io.github.nekaiversy.nsfwaddon.gore;

public final class Trauma {
    private Trauma() {}
    public static int terminalTicks(float blood,float oxygen) {
        return 60+Math.round(240*Math.clamp(.65f*blood+.35f*oxygen,0,1));
    }
    public static float floor(float value,float minimum) { return Math.max(value,minimum); }
    public static boolean shattered(float phase) { return phase>=.5f; }
}
