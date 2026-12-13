package xmasevent.com.misty.tournament;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class RaceCheckpointManager
{
    private static final int TOTAL_LAPS = 3;

    private static final List<BlockPos> CHECKPOINTS = new ArrayList<>();

    private static final Map<UUID, Integer> PLAYER_CHECKPOINTS = new HashMap<>();
    private static final Map<UUID, Integer> PLAYER_LAPS = new HashMap<>();

    private static final Set<UUID> FINISHED_PLAYERS = new HashSet<>();

    public static void registerCheckpoint(BlockPos position)
    {
        CHECKPOINTS.add(position.immutable());
    }// end registerCheckpoint method

    public static void resetPlayer(ServerPlayer player)
    {
        PLAYER_CHECKPOINTS.put(player.getUUID(), -1);
        PLAYER_LAPS.put(player.getUUID(), 0);
        FINISHED_PLAYERS.remove(player.getUUID());
    }// end resetPlayer method

    public static void resetAll()
    {
        PLAYER_CHECKPOINTS.clear();
        PLAYER_LAPS.clear();
        FINISHED_PLAYERS.clear();
    }// end resetAll method

    public static void tick(MinecraftServer server)
    {
        if (CHECKPOINTS.isEmpty())
        {
            return;
        }// end if

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            UUID uuid = player.getUUID();

            if (FINISHED_PLAYERS.contains(uuid))
            {
                continue;
            }// end if

            int currentCheckpoint = PLAYER_CHECKPOINTS.getOrDefault(uuid, -1);
            int nextCheckpoint = currentCheckpoint + 1;

            if (nextCheckpoint >= CHECKPOINTS.size())
            {
                continue;
            }// end if

            BlockPos checkpoint = CHECKPOINTS.get(nextCheckpoint);

            if (player.blockPosition().equals(checkpoint.above()))
            {
                PLAYER_CHECKPOINTS.put(uuid, nextCheckpoint);
                RaceManager.recordCheckpoint(player,PLAYER_LAPS.getOrDefault(uuid,0), nextCheckpoint, CHECKPOINTS.size());

                player.sendSystemMessage(Component.literal("Checkpoint " + (nextCheckpoint + 1) + "/" + CHECKPOINTS.size() + " reached!"));

                if (nextCheckpoint == CHECKPOINTS.size() - 1)
                {
                    int completedLaps = PLAYER_LAPS.getOrDefault(uuid, 0) + 1;

                    PLAYER_LAPS.put(uuid, completedLaps);
                    PLAYER_CHECKPOINTS.put(uuid, -1);

                    RaceManager.completeLap(player, completedLaps);

                    if (completedLaps >= TOTAL_LAPS)
                    {
                        FINISHED_PLAYERS.add(uuid);

                        RaceManager.finishPlayer(server, player);
                    }// end if
                }// end if
            }// end if
        }// end for
    }// end method
}// end class