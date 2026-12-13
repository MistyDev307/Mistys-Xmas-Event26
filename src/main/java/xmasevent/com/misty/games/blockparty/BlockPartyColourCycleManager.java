package xmasevent.com.misty.games.blockparty;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;

public class BlockPartyColourCycleManager
{
    private enum Phase
    {
        WAITING,
        CLEARING,
        REGENERATING
    }

    private static boolean running = false;

    private static Phase phase = Phase.WAITING;

    private static MinecraftServer server;

    private static Block selectedColour;

    private static int phaseTicks = 0;
    private static int roundElapsedTicks = 0;
    private static int warningDuration = 5;
    private static int survivalIntervalsAwarded = 0;

    static
    {
        ServerTickEvents.END_SERVER_TICK.register(
                BlockPartyColourCycleManager::tick
        );
    }

    public static void start(MinecraftServer minecraftServer)
    {
        server = minecraftServer;

        running = true;
        phase = Phase.WAITING;

        phaseTicks = 0;
        roundElapsedTicks = 0;
        survivalIntervalsAwarded = 0;

        announceNextColour();
    }

    public static void stop()
    {
        running = false;
        server = null;
        selectedColour = null;
    }

    private static void tick(MinecraftServer minecraftServer)
    {
        if (!running)
            return;

        if (!BlockPartyManager.isGameRunning()
                || !BlockPartyManager.isGameStarted())
            return;

        // Check whether any players have fallen onto the sculk.
        BlockPartyEliminationManager.tick(minecraftServer);

        roundElapsedTicks++;
        phaseTicks++;

        if (roundElapsedTicks % 200 == 0)
        {
            BlockPartyScoring.awardSurvivalTimePoint(minecraftServer);
            survivalIntervalsAwarded++;
        }

        switch (phase)
        {
            case WAITING ->
            {
                if (phaseTicks >= warningDuration * 20)
                {
                    BlockPartyFloorManager.removeOtherColours(
                            minecraftServer,
                            selectedColour
                    );

                    phase = Phase.CLEARING;
                    phaseTicks = 0;
                }
            }

            case CLEARING ->
            {
                // Give players a moment on the remaining wool.
                if (phaseTicks >= 20)
                {
                    BlockPartyFloorManager.regenerateFloor(
                            minecraftServer
                    );

                    phase = Phase.REGENERATING;
                    phaseTicks = 0;
                }
            }

            case REGENERATING ->
            {
                if (phaseTicks >= 10)
                {
                    announceNextColour();
                }
            }
        }
    }

    private static void announceNextColour()
    {
        if (!running || server == null)
            return;

        selectedColour = BlockPartyFloorManager.getRandomColour();

        if (roundElapsedTicks < 30 * 20)
            warningDuration = 5;
        else if (roundElapsedTicks < 60 * 20)
            warningDuration = 4;
        else
            warningDuration = 3;

        phase = Phase.WAITING;
        phaseTicks = 0;

        server.getPlayerList().broadcastSystemMessage(
                Component.literal(
                        "§eFind §l" +
                                selectedColour.getName().getString() +
                                "§e §7(" + warningDuration + " seconds)"
                ),
                false
        );
    }

    public static void awardFinalSurvivalInterval(MinecraftServer server)
    {
        int totalIntervals = BlockPartyArenaConfig.ROUND_DURATION / 10;

        if (survivalIntervalsAwarded < totalIntervals
                && roundElapsedTicks >= (totalIntervals - 1) * 200)
        {
            BlockPartyScoring.awardSurvivalTimePoint(server);
            survivalIntervalsAwarded++;
        }
    }
}