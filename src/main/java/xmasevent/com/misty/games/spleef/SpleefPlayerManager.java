package xmasevent.com.misty.games.spleef;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

public class SpleefPlayerManager
{
    private static final Map<UUID, GameType> ORIGINAL_GAME_MODES = new HashMap<>();

    private static final Map<UUID, List<ItemStack>> ORIGINAL_INVENTORIES = new HashMap<>();
    private static final Set<UUID> PARTICIPANTS = new HashSet<>();

    public static void preparePlayers(MinecraftServer server, int arenaIndex)
    {
        if (arenaIndex == 0)
        {
            PARTICIPANTS.clear();

            for (ServerPlayer player : server.getPlayerList().getPlayers())
            {
                PARTICIPANTS.add(player.getUUID());
            }
        }

        var spawn = SpleefArenaConfig.ARENA_SPAWNS[arenaIndex];

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!PARTICIPANTS.contains(player.getUUID()))
                continue;

            UUID uuid = player.getUUID();

            ORIGINAL_GAME_MODES.putIfAbsent(
                    uuid,
                    player.gameMode.getGameModeForPlayer()
            );

            if (!ORIGINAL_INVENTORIES.containsKey(uuid))
            {
                List<ItemStack> inventory = new ArrayList<>();

                for (int i = 0; i < player.getInventory().getContainerSize(); i++)
                {
                    inventory.add(player.getInventory().getItem(i).copy());
                }

                ORIGINAL_INVENTORIES.put(uuid, inventory);
            }

            player.getInventory().clearContent();
            player.setGameMode(GameType.ADVENTURE);

            player.teleportTo(
                    spawn.getX() + 0.5,
                    spawn.getY(),
                    spawn.getZ() + 0.5
            );
        }
    }

    public static void releasePlayers(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!PARTICIPANTS.contains(player.getUUID()))
                continue;

            if (ORIGINAL_GAME_MODES.containsKey(player.getUUID()))
                player.setGameMode(GameType.SURVIVAL);
        }
    }

    public static void restorePlayers(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            UUID uuid = player.getUUID();

            List<ItemStack> inventory = ORIGINAL_INVENTORIES.get(uuid);

            if (inventory != null)
            {
                player.getInventory().clearContent();

                for (int i = 0; i < inventory.size(); i++)
                {
                    player.getInventory().setItem(i, inventory.get(i).copy());
                }
            }

            GameType originalMode = ORIGINAL_GAME_MODES.get(uuid);

            if (originalMode != null)
                player.setGameMode(originalMode);
        }

        ORIGINAL_INVENTORIES.clear();
        ORIGINAL_GAME_MODES.clear();
        PARTICIPANTS.clear();
    }

    public static void makeLateJoinerSpectator(ServerPlayer player)
    {
        ORIGINAL_GAME_MODES.putIfAbsent(
                player.getUUID(),
                player.gameMode.getGameModeForPlayer()
        );

        player.setGameMode(GameType.SPECTATOR);
    }

    public static boolean isParticipant(ServerPlayer player)
    {
        return PARTICIPANTS.contains(player.getUUID());
    }
}