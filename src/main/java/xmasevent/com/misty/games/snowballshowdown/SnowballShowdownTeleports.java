package xmasevent.com.misty.games.snowballshowdown;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SnowballShowdownTeleports
{
    public static boolean areLocationsSet()
    {
        return SnowballLocations.getTeamOneSpawn() != null && SnowballLocations.getTeamTwoSpawn() != null &&  SnowballLocations.getSpectatorSpawn() != null;
    }// end areLocationsSet method

    public static void teleportPlayer(ServerPlayer player, BlockPos position)
    {
        player.teleportTo(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
    }// end teleportPlayer method

    public static void preparePlayersForRound(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            player.getInventory().clearContent();
            PlayerTeam playerTeam = server.getScoreboard().getPlayersTeam(player.getScoreboardName());

            if (playerTeam == null)
            {
                player.setGameMode(GameType.SPECTATOR);
                teleportPlayer(player, SnowballLocations.getSpectatorSpawn());
                continue;
            }// end if

            String teamName = playerTeam.getName();

            if (teamName.equals(SnowballShowdownManager.getTeamOne()))
            {
                player.setGameMode(GameType.ADVENTURE);
                teleportPlayer(player, SnowballLocations.getTeamOneSpawn());

            }// end if
            else if (teamName.equals(SnowballShowdownManager.getTeamTwo()))
            {
                player.setGameMode(GameType.ADVENTURE);
                teleportPlayer(player, SnowballLocations.getTeamTwoSpawn());


            }// end else if
            else
            {
                player.setGameMode(GameType.SPECTATOR);
                teleportPlayer(player, SnowballLocations.getSpectatorSpawn());
            }// end else
        }// end for
    }// end preparePlayersForRound method
}// end class
