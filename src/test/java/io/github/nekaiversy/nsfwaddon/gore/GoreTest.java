package io.github.nekaiversy.nsfwaddon.gore;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GoreTest {
    @Test void defaultsAndNames() {
        assertEquals(GoreLevel.MEDIUM, GoreLevel.parse(null));
        assertEquals(GoreLevel.MEDIUM, GoreLevel.parse("future"));
        for (var level : GoreLevel.values()) assertEquals(level, GoreLevel.parse(level.id()));
        assertEquals(.25f, GoreLevel.LOW.blood());
    }
    @Test void heightAndDurationAreIndependent() {
        for(var level : new GoreLevel[]{GoreLevel.LOW,GoreLevel.MEDIUM})
            assertEquals(0, level.stage(100,80));
        assertEquals(0,GoreLevel.HARD.stage(7.99,30));
        assertEquals(1,GoreLevel.HARD.stage(8,13));
        assertEquals(2,GoreLevel.HARD.stage(13,19));
        assertEquals(3,GoreLevel.HARD.stage(21,24));
        assertEquals(4,GoreLevel.HARD.stage(36,35));
        assertFalse(GoreLevel.HARD.locked(90,70));
        assertEquals(1,GoreLevel.REALISTIC.stage(6,10));
        assertFalse(GoreLevel.REALISTIC.locked(15.99,21));
        assertFalse(GoreLevel.REALISTIC.locked(30,19));
        assertTrue(GoreLevel.REALISTIC.locked(16,20));
        assertEquals(5,GoreLevel.REALISTIC.stage(51,50));
        assertTrue(GoreLevel.EXTREME.detailed());
        assertTrue(GoreLevel.EXTREME.realistic());
        assertTrue(GoreLevel.EXTREME.extreme());
        assertEquals(1,GoreLevel.EXTREME.stage(4,10));
        assertEquals(3,GoreLevel.EXTREME.stage(16,20));
        assertTrue(GoreLevel.EXTREME.locked(11,30));
        assertEquals(6,GoreLevel.EXTREME.stage(45,50));
    }
    @Test void injuryAndTotem() {
        assertEquals(60, Trauma.terminalTicks(0,0));
        assertEquals(300, Trauma.terminalTicks(1,1));
        assertTrue(Trauma.terminalTicks(.2f,.8f)<Trauma.terminalTicks(.8f,.8f));
        assertFalse(Trauma.shattered(.499f));
        assertTrue(Trauma.shattered(.5f));
        assertEquals(.25f, Trauma.floor(.1f,.25f));
        assertEquals(.8f, Trauma.floor(.8f,.25f));
    }
}
