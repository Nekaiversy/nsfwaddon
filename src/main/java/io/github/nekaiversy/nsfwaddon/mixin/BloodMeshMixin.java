package io.github.nekaiversy.nsfwaddon.mixin;

import io.github.nekaiversy.nsfwaddon.client.GoreClient;
import io.github.nekaiversy.nsfwaddon.gore.GoreLevel;
import io.github.safedecimal.decayingaftermath.anatomy.Segment;
import io.github.safedecimal.decayingaftermath.medical.BodyPart;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="io.github.safedecimal.decayingaftermath.blooda.BloodMesh",remap=false)
abstract class BloodMeshMixin {
    @Shadow private void voxel(Vec3 p,Vec3 u,Vec3 v,Vec3 n,double x,double y,double x1,double y1,double depth,int top,int side){throw new AssertionError();}
    @ModifyVariable(method="quad",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private int nsfwaddon$blood(int rgba){
        return (rgba&0xffffff)|((int)((rgba>>>24)*GoreClient.level.blood())<<24);
    }
    @Inject(method="wound",at=@At("TAIL"))
    private void nsfwaddon$wound(Segment s,@Coerce Object wound,boolean player,long now,float opacity,CallbackInfo ci){
        if(!GoreClient.level.detailed())return;
        WoundAccess w=(WoundAccess)wound;
        int kind=w.nsfwaddon$kind(),size=w.nsfwaddon$size();
        if(w.nsfwaddon$dressing()!=0||!(kind==1||kind==0&&size>=11))return;
        Vec3 normal=w.nsfwaddon$face().getUnitVec3();
        Vec3 u=Math.abs(normal.y)>.8?new Vec3(1,0,0):new Vec3(normal.z,0,-normal.x);
        Vec3 v=normal.cross(u),half=s.half(),point=w.nsfwaddon$position().multiply(half);
        double a=Math.abs(u.dot(half)),b=Math.abs(v.dot(half));
        double r=Math.min(.026+.0035*size,Math.min(a,b)*.85);
        if(r<.003)return;
        double x=u.dot(point),y=v.dot(point);
        point=point.add(u.scale(Math.clamp(x,r-a,a-r)-x)).add(v.scale(Math.clamp(y,r-b,b-r)-y));
        Vec3 p=s.toWorld(point.add(normal.scale(.005+(player?half.z*.125:0))));
        u=s.rotate(u).scale(r);v=s.rotate(v).scale(r);
        Vec3 n=s.rotate(normal).scale(r);
        int alpha=(int)(opacity*245)<<24;
        voxel(p,u,v,n,-.74,-.48,.74,.48,.04,alpha|0x320f1d,alpha|0x541221);
        voxel(p,u,v,n,-.83,-.64,-.18,-.35,.19,alpha|0xb54946,alpha|0x782331);
        voxel(p,u,v,n,.08,.34,.83,.63,.18,alpha|0xd57765,alpha|0x8b2332);
        if(size>=13&&(s.part()==BodyPart.TORSO||s.part()==BodyPart.HEAD)){
            double d=GoreClient.level.extreme()?.98:GoreClient.level.realistic()?.85:.26;
            voxel(p,u,v,n,-.56,-.31,-.04,.34,d*.73,alpha|0xd8867e,alpha|0x982e46);
            voxel(p,u,v,n,.03,-.23,.51,.26,d,alpha|0xc9666b,alpha|0x853341);
        }
    }
}
