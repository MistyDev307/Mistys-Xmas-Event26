package xmasevent.com.misty.games.snowballshowdown;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SnowballMechanics
{
    private static final Set<UUID> ELIMINATED_PLAYERS = new HashSet<>();

    public static void reset()
    {
        ELIMINATED_PLAYERS.clear();
    }// end reset method

    public static boolean isEliminated(ServerPlayer player)
    {
        return ELIMINATED_PLAYERS.contains(player.getUUID());
    }// end isEliminated method

    public static void eliminatePlayer(ServerPlayer player)
    {
        if (!SnowballShowdownManager.isMatchRunning() || isEliminated(player))
        {
            return;
        }// end if
        ELIMINATED_PLAYERS.add(player.getUUID());
        player.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
    }// end eliminatePlayer method

    public static void handleSnowballHit(net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball snowball,net.minecraft.world.phys.EntityHitResult hitResult)
    {
        if (xmasevent.com.misty.games.spleef.SpleefManager.isGameRunning())
        {
            xmasevent.com.misty.games.spleef.SpleefSnowballMechanics
                    .handleSnowballHit(snowball, hitResult);
            return;
        }

        if (!SnowballShowdownManager.isMatchRunning())
        {
            return;
        }// end if

        if (!(snowball.getOwner() instanceof ServerPlayer attacker))
        {
            return;
        }// end if

        if (!(hitResult.getEntity()instanceof ServerPlayer target))
        {
            return;
        }// end if

        if (attacker.getUUID().equals(target.getUUID()))
        {
            return;
        }// end if

        if (isEliminated(attacker) || isEliminated(target))
        {
            return;
        }// end if

        var scoreboard = attacker.level().getScoreboard();
        var attackerTeam = scoreboard.getPlayersTeam(attacker.getScoreboardName());
        var targetTeam = scoreboard.getPlayersTeam(target.getScoreboardName());

        if (attackerTeam == null || targetTeam == null)
        {
            return;
        }// end if

        if (attackerTeam.getName().equals(targetTeam.getName()))
        {
            return;
        }// end if

        String attackerTeamName = attackerTeam.getName();
        String targetTeamName = targetTeam.getName();

        boolean bothFinalists = (attackerTeamName.equals(SnowballShowdownManager.getTeamOne())
                || attackerTeamName.equals(SnowballShowdownManager.getTeamTwo()))
                && (targetTeamName.equals(SnowballShowdownManager.getTeamOne())
                || targetTeamName.equals(SnowballShowdownManager.getTeamTwo()));

        if (!bothFinalists)
        {
            return;
        }// end if

        eliminatePlayer(target);

        MinecraftServer server = ((ServerLevel) target.level()).getServer();

        if (!hasActivePlayers(server, targetTeamName))
        {
            SnowballScoring.awardRoundWin(server, attackerTeamName);
        }// end if
    }// end handleSnowballHit method

    private static boolean hasActivePlayers (MinecraftServer server, String teamName)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            var team = server.getScoreboard().getPlayersTeam(player.getScoreboardName());

            if (team != null && team.getName().equals(teamName) && !isEliminated(player))
            {
                return true;
            }// end if
        }//end for
        return false;
    }// end hasActivePlayers method
}// end class
