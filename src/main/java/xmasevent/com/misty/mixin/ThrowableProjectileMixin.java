package xmasevent.com.misty.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import xmasevent.com.misty.games.snowballshowdown.SnowballMechanics;
import xmasevent.com.misty.games.snowballshowdown.SnowballShowdownManager;

@Mixin(ThrowableProjectile.class)
public abstract class ThrowableProjectileMixin
{
    @Unique
    private boolean xmasmisty$enhanced = false;

    @Inject(method = "tick", at = @At("HEAD"))
    private void xmasmisty$enhanceSnowball(CallbackInfo ci)
    {
        if (xmasmisty$enhanced)
        {
            return;
        }// end if

        if (!((Object)this instanceof Snowball snowball))
        {
            return;
        }// end if

        if (!SnowballShowdownManager.isMatchRunning() || !SnowballShowdownManager.isRoundRunning())
        {
            return;
        }// end if

        if (!(snowball.getOwner() instanceof ServerPlayer owner))
        {
            return;
        }// end if

        if (SnowballMechanics.isEliminated(owner))
        {
            return;
        }// end if

        // Increase projectile speed by 35%.
        snowball.setDeltaMovement(snowball.getDeltaMovement().scale(1.35));

        // Remove gravity for a straighter trajectory.
        snowball.setNoGravity(true);

        xmasmisty$enhanced = true;
    }// end method
}// end class
