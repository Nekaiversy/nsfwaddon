package io.github.nekaiversy.nsfwaddon.gore;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TissueTest {
    @Test void careStopsIschemiaBeforeNecrosis(){
        assertEquals(0,Tissues.progress(3,true,true));
        assertEquals(175,Tissues.progress(179,true,true));
        assertEquals(181,Tissues.progress(180,false,true));
        assertEquals(3,Tissues.stage(180));
        assertEquals(4,Tissues.stage(300));
    }
    @Test void persistentAndBounded(){
        var state=new Tissues();
        var data=state.save();
        data[0]=205;data[1]=-6;data[2]=Integer.MAX_VALUE;
        state.load(data);
        var result=state.save();
        assertEquals(205,result[0]);assertEquals(0,result[1]);assertEquals(360,result[2]);
    }
}
