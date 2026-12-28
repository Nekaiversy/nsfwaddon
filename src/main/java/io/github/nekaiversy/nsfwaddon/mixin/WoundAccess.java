package io.github.nekaiversy.nsfwaddon.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets="io.github.safedecimal.decayingaftermath.blooda.BloodDelta$Wound",remap=false)
public interface WoundAccess {
    @Accessor("kind") int nsfwaddon$kind();
    @Accessor("size") int nsfwaddon$size();
    @Accessor("dressing") int nsfwaddon$dressing();
    @Accessor("face") Direction nsfwaddon$face();
    @Accessor("position") Vec3 nsfwaddon$position();
}
