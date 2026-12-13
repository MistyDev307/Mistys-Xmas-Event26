package xmasevent.com.misty.tournament;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.PlayerTeam;
import xmasevent.com.misty.tournament.teams.TeamManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RaceScoring
{
    private static final Map<UUID, Integer> PLAYER_SCORES = new HashMap<>();

    public static void reset()
    {
        PLAYER_SCORES.clear();
    }// end reset method

    public static int calculateTimeScore(long finishingTime, long fastestTime)
    {
        if (fastestTime <= 0 || finishingTime < fastestTime)
        {
            return 100;
        }//end if

        double differenceInMinutes  = (finishingTime - fastestTime) / 60000.0;
        double score = 100 * Math.exp(-0.15 * differenceInMinutes);

        return (int)Math.round(score);
    }// end calculateTimeScore method

    public static int calculatePlacementScore(int position, int totalPlayers)
    {
        if (totalPlayers <= 1)
        {
            return 100;
        }// end if

        return (int)Math.round(100.0 * (totalPlayers - position) / (totalPlayers - 1));
    }// end calculatePlacementScore method

    public static int calculateFinalScore(long finishingTime, long fastestTime, int position, int totalPlayers)
    {
        int timeScore = calculateTimeScore(finishingTime, fastestTime);
        int placementScore = calculatePlacementScore(position, totalPlayers);
        return (int)Math.round((timeScore * 0.5) + (placementScore * 0.5));
    }// end calculateFinalScore method

    public static void awardRacePoints(MinecraftServer server, ServerPlayer player, long finishingTime , long fastestTime, int position, int totalPlayers)
    {
        String teamKey = getTeamKey(server, player);

        if (teamKey == null)
        {
            player.sendSystemMessage(Component.literal("you are not in a team"));
            return;
        }// end if

        int score  = calculateFinalScore(finishingTime, fastestTime, position, totalPlayers);

        PLAYER_SCORES.put(player.getUUID(), score);
        TournamentLeaderboard.awardPoints(server,teamKey,score);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal(
                        player.getName().getString()
                                + " earned " + score
                                + " race points for Team "
                                + TeamManager.TEAMS.get(teamKey) + "!"),false);
    }

    private static String getTeamKey(MinecraftServer server, ServerPlayer player)
    {
        PlayerTeam team = server.getScoreboard().getPlayerTeam(player.getScoreboardName());

        if (team == null)
        {
            return null;
        }// end if

        String teamKey = team.getName().toLowerCase();
        return TeamManager.TEAMS.containsKey(teamKey) ? teamKey : null;
    }// end getTeamkey method
}// end class
