package xmasevent.com.misty.tournament.teams;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;

import java.util.Map;
import java.util.Optional;

public class TeamManager {

    public static final Map<String, String> TEAMS = Map.of(
            "red", "Red",
            "blue", "Blue",
            "green", "Green",
            "purple", "Purple",
            "yellow", "Yellow");

    public static void registerTeams(MinecraftServer server)
    {
        Scoreboard scoreboard = server.getScoreboard();

        for (String teamName : TEAMS.keySet())
        {
            PlayerTeam playerTeam = scoreboard.getPlayerTeam(teamName);

            if (playerTeam == null)
            {
                playerTeam = scoreboard.addPlayerTeam(teamName);
            }// end if

            playerTeam.setDisplayName(Component.literal(TEAMS.get(teamName)));
            playerTeam.setColor(Optional.of(getTeamColor(teamName)));
        }// end for
    }// end registerTeam method

    public static boolean addPlayer(MinecraftServer server, String playerName, String teamName)
    {
        Scoreboard scoreboard = server.getScoreboard();

        teamName = teamName.toLowerCase().trim();
        playerName = playerName.trim();

        // Check that the requested team exists
        if (!TEAMS.containsKey(teamName))
        {
            return false;
        }// end if

        // Find the team
        PlayerTeam playerTeam = scoreboard.getPlayerTeam(teamName);

        // Create it if it doesn't exist
        if (playerTeam == null)
        {
            playerTeam = scoreboard.addPlayerTeam(teamName);
            playerTeam.setDisplayName(Component.literal(TEAMS.get(teamName)));
            playerTeam.setColor(Optional.of(getTeamColor(teamName)));
        }// end if

        // Already on this team
        if (playerTeam.getPlayers().contains(playerName))
        {
            return true;
        }// end if

        // Check team capacity
        if (playerTeam.getPlayers().size() >= 4)
        {
            return false;
        }// end if

        // Remove player from their previous team
        scoreboard.removePlayerFromTeam(playerName);

        // Assign player to the new team
        return scoreboard.addPlayerToTeam(playerName, playerTeam);
    }// end addPlayer method

    public static boolean removePlayer(MinecraftServer server, String playerName)
    {
        Scoreboard scoreboard = server.getScoreboard();

        playerName = playerName.trim();

        // Remove player from their current team
        return scoreboard.removePlayerFromTeam(playerName);
    }

    private static TeamColor getTeamColor(String team) {
        return switch (team) {
            case "red" -> TeamColor.RED;
            case "blue" -> TeamColor.BLUE;
            case "green" -> TeamColor.GREEN;
            case "purple" -> TeamColor.DARK_PURPLE;
            case "black" -> TeamColor.BLACK;
            case "white" -> TeamColor.WHITE;
            case "pink" -> TeamColor.LIGHT_PURPLE;
            case "yellow" -> TeamColor.YELLOW;
            case "orange" -> TeamColor.GOLD;
            default -> TeamColor.WHITE;};
    }// end teamColor method
}// end class
