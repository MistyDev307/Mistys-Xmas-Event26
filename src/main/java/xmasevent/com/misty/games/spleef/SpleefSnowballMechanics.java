package xmasevent.com.misty.games.spleef;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.phys.EntityHitResult;

public class SpleefSnowballMechanics
{
    public static void handleSnowballHit(
            Snowball snowball,
            EntityHitResult hitResult)
    {
        if (!SpleefManager.isGameRunning()
                || !SpleefManager.isGameStarted())
            return;

        if (!(snowball.getOwner() instanceof ServerPlayer attacker))
            return;

        if (!(hitResult.getEntity() instanceof ServerPlayer target))
            return;

        if (!SpleefPlayerManager.isParticipant(attacker)
                || !SpleefPlayerManager.isParticipant(target))
            return;

        if (attacker.getUUID().equals(target.getUUID()))
            return;

        if (SpleefEliminationManager.isEliminated(attacker)
                || SpleefEliminationManager.isEliminated(target))
            return;

        var scoreboard = attacker.level().getScoreboard();

        var attackerTeam = scoreboard.getPlayersTeam(
                attacker.getScoreboardName()
        );

        var targetTeam = scoreboard.getPlayersTeam(
                target.getScoreboardName()
        );

        if (attackerTeam == null || targetTeam == null)
            return;

        // Prevent friendly fire.
        if (attackerTeam.getName().equals(targetTeam.getName()))
            return;

        // Deal 2 hearts of damage (4 health points).
        // If this hit would be lethal, eliminate the player directly.
        // This avoids triggering Minecraft's normal death process.
        if (target.getHealth() <= 4.0F)
        {
            SpleefEliminationManager.eliminateBySnowball(
                    target,
                    attacker,
                    ((ServerLevel) target.level()).getServer()
            );

            return;
        }

        // Otherwise, deal 2 hearts of damage.
        ServerLevel level = (ServerLevel) target.level();

        target.hurtServer(
                level,
                target.damageSources().thrown(snowball, attacker),
                4.0F
        );
    }
}