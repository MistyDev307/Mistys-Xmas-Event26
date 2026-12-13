package xmasevent.com.misty.games.snowballshowdown;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.scores.PlayerTeam;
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
        }// end if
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

        String teamOneKey = SnowballShowdownManager.getTeamOne();
        String teamTwoKey = SnowballShowdownManager.getTeamTwo();

        PlayerTeam teamOne = server.getScoreboard().getPlayerTeam(teamOneKey);
        PlayerTeam teamTwo = server.getScoreboard().getPlayerTeam(teamTwoKey);

        MutableComponent teamOneName = Component.literal(TeamManager.TEAMS.get(teamOneKey));
        MutableComponent teamTwoName = Component.literal(TeamManager.TEAMS.get(teamTwoKey));

        if (teamOne != null)
        {
            teamOne.getColor().ifPresent(color ->teamOneName.withColor(color.textColor()));
        }// end if

        if (teamTwo != null)
        {
            teamTwo.getColor().ifPresent(color ->teamTwoName.withColor(color.textColor()));
        }// end if

        Component message = Component.literal("Snowball Showdown: ")
                .withStyle(net.minecraft.ChatFormatting.GOLD)
                .append(teamOneName)
                .append(Component.literal(" " + teamOneWins + " - " + teamTwoWins + " "))
                .append(teamTwoName);

        server.getPlayerList().broadcastSystemMessage(message, false);

        if (teamOneWins >= WINS_REQUIRED)
        {
            SnowballShowdownManager.endMatch(server, teamOneKey);
        }// end if
        else if (teamTwoWins >= WINS_REQUIRED)
        {
            SnowballShowdownManager.endMatch(server, teamTwoKey);
        }// end else if
        else
        {
            SnowballShowdownManager.endRound(server);
        }// end else
    }// end method
}// end class