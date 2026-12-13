package xmasevent.com.misty.games.blockparty;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

import java.util.*;

public class BlockPartyPlayerManager
{
    private static final Map<UUID, GameType> ORIGINAL_GAME_MODES = new HashMap<>();
    private static final Map<UUID, List<ItemStack>> ORIGINAL_INVENTORIES = new HashMap<>();
    private static final Set<UUID> PARTICIPANTS = new HashSet<>();

    public static void preparePlayers(MinecraftServer server)
    {
        PARTICIPANTS.clear();

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            UUID uuid = player.getUUID();

            PARTICIPANTS.add(uuid);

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
        }
    }

    public static void releasePlayers(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (PARTICIPANTS.contains(player.getUUID())
                    && !BlockPartyEliminationManager.isEliminated(player))
            {
                player.setGameMode(GameType.SURVIVAL);
            }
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
            {
                player.setGameMode(originalMode);
            }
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

    public static void teleportPlayers(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!PARTICIPANTS.contains(player.getUUID()))
                continue;

            server.getCommands().performPrefixedCommand(
                    server.createCommandSourceStack(),
                    "execute as " + player.getName().getString()
                            + " in minecraft:overworld run tp @s -127.62 61.00 801.93 -502.96 54.34"
            );
        }
    }

    public static void prepareForNextRound(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (!PARTICIPANTS.contains(player.getUUID()))
                continue;

            player.setGameMode(GameType.ADVENTURE);
        }
    }
}