package xmasevent.com.misty.mixin;

import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xmasevent.com.misty.games.snowballshowdown.SnowballMechanics;
import xmasevent.com.misty.games.spleef.SpleefManager;
import xmasevent.com.misty.games.spleef.SpleefSnowballMechanics;

@Mixin(Snowball.class)
public abstract class SnowballMixin
{
    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void onHitEntity(EntityHitResult hitResult, CallbackInfo ci)
    {
        Snowball snowball = (Snowball)(Object)this;

        if (SpleefManager.isGameRunning())
        {
            SpleefSnowballMechanics.handleSnowballHit(snowball, hitResult);
            return;
        }

        SnowballMechanics.handleSnowballHit(snowball, hitResult);
    }
}