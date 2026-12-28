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
                if(part.isLeg())assertSame(original,hits);
            }
        }
    }
    @Test void angularMomentumAndCap(){
        assertTrue(Tumble.angularSpeed(3,.4,0,0)>Tumble.angularSpeed(3,.1,0,0));
        assertTrue(Tumble.angularSpeed(4,10,1,1)<=.39f);
    }
}
