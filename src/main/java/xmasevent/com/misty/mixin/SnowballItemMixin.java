package xmasevent.com.misty.mixin;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import xmasevent.com.misty.games.snowballshowdown.SnowballMechanics;
import xmasevent.com.misty.games.snowballshowdown.SnowballShowdownManager;

@Mixin(SnowballItem.class)
public abstract class SnowballItemMixin
{
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void xmasmisty$restrictSnowballUse(
            Level level,
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir)
    {
        if (!(player instanceof ServerPlayer serverPlayer))
        {
            return;
        }// end if

        if (!SnowballShowdownManager.isMatchRunning())
        {
            return;
        }// end if

        if (!SnowballShowdownManager.isRoundRunning() || SnowballMechanics.isEliminated(serverPlayer))
        {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }// end if

        var team = player.level().getScoreboard().getPlayersTeam(player.getScoreboardName());

        if (team == null)
        {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }// end if

        String teamName = team.getName();

        boolean finalist = teamName.equals(SnowballShowdownManager.getTeamOne()) || teamName.equals(SnowballShowdownManager.getTeamTwo());

        if (!finalist)
        {
            cir.setReturnValue(InteractionResult.FAIL);
        }// end if
    }// end method
}// end class