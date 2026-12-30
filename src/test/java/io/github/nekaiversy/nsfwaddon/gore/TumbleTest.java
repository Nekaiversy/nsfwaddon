package io.github.nekaiversy.nsfwaddon.gore;

import io.github.safedecimal.decayingaftermath.medical.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TumbleTest {
    @Test void impactBudget(){
        for(float amount:new float[]{0,1,8,13,25,43,128}){
            var original=FallTrauma.hits(amount);
            for(var part:BodyPart.values()){
                var hits=Tumble.redirect(original,part);
                assertEquals(amount,hits.stream().mapToDouble(FallTrauma.Hit::amount).sum(),.0001);
                if(amount>0) assertEquals(part,hits.stream().max(java.util.Comparator.comparingDouble(FallTrauma.Hit::amount))
                        .orElseThrow().part());
            }
        }
    }
    @Test void heightMatrix(){
        int[] heights={3,6,8,12,16,25,50,100};
        int[] hard={0,0,1,1,2,3,4,4},real={0,1,1,2,3,3,4,5},extreme={0,1,2,3,3,4,6,6};
        for(int i=0;i<heights.length;i++){
            assertEquals(hard[i],GoreLevel.HARD.stage(heights[i],48));
            assertEquals(real[i],GoreLevel.REALISTIC.stage(heights[i],48));
            assertEquals(extreme[i],GoreLevel.EXTREME.stage(heights[i],48));
        }
    }
    @Test void angularMomentumAndCap(){
        assertTrue(Tumble.angularSpeed(3,.4,0,0)>Tumble.angularSpeed(3,.1,0,0));
        assertTrue(Tumble.angularSpeed(4,10,1,1)<=.39f);
    }
}
