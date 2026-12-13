package xmasevent.com.misty.tournament;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

public class RaceManager
{
    private static boolean raceRunning  = false;

    private static long raceStartTime;

    private static final Map<UUID, Long> LAP_START_TIMES = new HashMap<>();
    private static final Map<UUID, Long> FINISH_TIMES = new HashMap<>();
    private static final Map<UUID, Integer> FINISH_POSITIONS = new HashMap<>();
    private static final List<UUID> LAP_COMPLETION_ORDER = new ArrayList<>();
    private static final Map<UUID, Integer> PLAYER_PROGRESS = new HashMap<>();
    private static final Map<UUID, Long> LAST_CHECKPOINT_TIMES = new HashMap<>();

    private static int nextFinishPosition = 1;
    private static int TOTAL_RACE_PLAYERS = 0;

    public static void startRace(MinecraftServer server)
    {
        TOTAL_RACE_PLAYERS = server.getPlayerList().getPlayers().size();
        RaceScoring.reset();

        raceRunning = true;
        raceStartTime = System.currentTimeMillis();

        LAP_START_TIMES.clear();
        FINISH_TIMES.clear();
        FINISH_POSITIONS.clear();
        LAP_COMPLETION_ORDER.clear();
        PLAYER_PROGRESS.clear();
        LAST_CHECKPOINT_TIMES.clear();

        nextFinishPosition = 1;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            LAP_START_TIMES.put(player.getUUID(), System.currentTimeMillis());
            RaceCheckpointManager.resetPlayer(player);
        }// end for

        server.getPlayerList().broadcastSystemMessage(Component.literal("The race has started! 3 laps to go!"),false);


    }// end startRace method

    public static void completeLap(ServerPlayer player, int lap)
    {
        if (!raceRunning)
        {
            return;
        }// end if

        UUID uuid = player.getUUID();

        long now = System.currentTimeMillis();
        long lapStart = LAP_START_TIMES.getOrDefault(uuid, raceStartTime);

        long lapTime = now  - lapStart;

        LAP_START_TIMES.put(uuid, lapTime);

        LAP_COMPLETION_ORDER.remove(uuid);
        LAP_COMPLETION_ORDER.add(uuid);

        int position = getRacePosition(player);

        Component message = Component.literal(
                player.getName().getString()
                        + " completed lap " + lap + "/3"
                        + " in " + formatTime(lapTime)
                        + "! Current lap-completion position: #" + position);

        player.level().getServer().getPlayerList().broadcastSystemMessage(message, false);

    }// end completeLap

    public static void finishPlayer(MinecraftServer server, ServerPlayer player)
    {
        if (!raceRunning)
        {
            return;
        }// end if

        UUID uuid = player.getUUID();


        if (FINISH_TIMES.containsKey(uuid))
        {
            return;
        }// end if

        long now = System.currentTimeMillis();
        long totalTime = now - raceStartTime;

        FINISH_TIMES.put(uuid, totalTime);
        FINISH_POSITIONS.put(uuid, nextFinishPosition);

        int position = nextFinishPosition;

        // Find the fastest finishing time
        long fastestTime = FINISH_TIMES.values().stream().mapToLong(Long::longValue).min().orElse(totalTime);

        player.sendSystemMessage(Component.literal("You finished in position " + position+ "! Total time: " + formatTime(totalTime)));

        // Award tournament points
        RaceScoring.awardRacePoints(server,player,totalTime,fastestTime,position,TOTAL_RACE_PLAYERS);
        nextFinishPosition++;
        if (FINISH_TIMES.size() >= TOTAL_RACE_PLAYERS)
        {
            finishRace(server);
        }
    }

    public static String formatTime(long milliseconds)
    {
        long minutes = milliseconds / 60000;
        long seconds = (milliseconds % 60000) / 1000;
        long millis = milliseconds % 1000;

        return String.format("%02d:%02d.%03d", minutes, seconds, millis);
    }// end formatTime method

    public static boolean isRaceRunning()
    {
        return raceRunning;
    }// end isRaceRunning method

    public static void recordCheckpoint(ServerPlayer player, int completedLaps, int checkpointIndex, int totalCheckPoints)
    {
        UUID uuid = player.getUUID();

        int progress = completedLaps * totalCheckPoints + checkpointIndex + 1;

        PLAYER_PROGRESS.put(uuid, progress);
        LAST_CHECKPOINT_TIMES.put(uuid, System.currentTimeMillis());
    }// end recordCheckpoint

    public static int getRacePosition(ServerPlayer player)
    {
        UUID uuid = player.getUUID();

        int playerProgress = PLAYER_PROGRESS.getOrDefault(uuid, 0);
        long playerCheckpointTime = LAST_CHECKPOINT_TIMES.getOrDefault(uuid, 0L);
        int position = 1;

        for (UUID otherUUID : PLAYER_PROGRESS.keySet())
        {
            if (otherUUID.equals(uuid))
            {
                continue;
            }// end if

            int otherProgress = PLAYER_PROGRESS.getOrDefault(otherUUID, 0);
            long otherCheckpointTime = LAST_CHECKPOINT_TIMES.getOrDefault(otherUUID, raceStartTime);

            if (otherProgress > playerProgress || (otherProgress == playerProgress && otherCheckpointTime < playerCheckpointTime))
            {
                position++;
            }// end if
        }// end for

        return position;
    }// end getRacePosistion

    private static void finishRace(MinecraftServer server)
    {
        if (!raceRunning)
        {
            return;
        }// end if

        raceRunning = false;
        server.getPlayerList().broadcastSystemMessage(Component.literal("===== RACE RESULTS ====="),false);

        List<Map.Entry<UUID, Integer>> results =new ArrayList<>(FINISH_POSITIONS.entrySet());

        results.sort(Map.Entry.comparingByValue());

        for (Map.Entry<UUID, Integer> result: results)
        {
            ServerPlayer player = server.getPlayerList().getPlayer(result.getKey());
            String playerName = player != null ? player.getName().getString() : "Unknown player";

            long finishingTime = FINISH_TIMES.get(result.getKey());

            server.getPlayerList().broadcastSystemMessage(Component.literal(result.getValue() + ". " + playerName+ " - " + formatTime(finishingTime)),false);
            server.getPlayerList().broadcastSystemMessage(Component.literal("The race had ended"), false);
        }// end for
    }// end finishRace method
}// end class
