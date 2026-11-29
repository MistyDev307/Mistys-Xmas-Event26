package xmasevent.com.misty.games.snowballshowdown;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import xmasevent.com.misty.tournament.teams.TeamManager;

public class SnowballScoring
{
    private static final int WINS_REQUIRED = 5;

    public static void awardRoundWin(MinecraftServer server, String winningTeam)
    {
        if (!SnowballShowdownManager.isMatchRunning())
        {
            return;
        }// end if

        if (winningTeam.equals(SnowballShowdownManager.getTeamOne()))
        {
            SnowballShowdownManager.addTeamOneRoundWin();
        }//end if
        else if (winningTeam.equals(SnowballShowdownManager.getTeamTwo()))
        {
            SnowballShowdownManager.addTeamTwoRoundWin();
        }// end else if
        else
        {
            return;
        }// end else
        int teamOneWins = SnowballShowdownManager.getTeamOneRoundWins();
        int teamTwoWins = SnowballShowdownManager.getTeamTwoRoundWins();

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6Snowball Showdown: §c" +
                                TeamManager.TEAMS.get(SnowballShowdownManager.getTeamOne()) +
                                " §f" + teamOneWins + " - " + teamTwoWins + " §b" +
                                TeamManager.TEAMS.get(SnowballShowdownManager.getTeamTwo())), false);

        if (teamOneWins >= WINS_REQUIRED || teamTwoWins >= WINS_REQUIRED)
        {
            SnowballShowdownManager.endMatch(server,winningTeam)
        }// end if
    }//end awardRoundWin method
}// end class
