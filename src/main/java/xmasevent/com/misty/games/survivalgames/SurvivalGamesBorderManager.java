package xmasevent.com.misty.games.survivalgames;


import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;

import java.util.UUID;

public class SurvivalGamesBorderManager
{
    private static final double START_SIZE = 442.0;
    private static final double FINAL_SIZE = 10.0;

    private static final int TOTAL_DURATION = 600;
    private static final int STAGE_DURATION = 60;

    private static final ServerBossEvent bossBar = new ServerBossEvent(
            UUID.randomUUID(),
            Component.literal("Next border closure"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.PROGRESS
    );

    private static MinecraftServer server;

    private static int totalTicks;
    private static int stageTicks;
    private static int completedStages;

    private static boolean running = false;

    public static void registerEvents()
    {
        ServerTickEvents.END_SERVER_TICK.register(minecraftServer ->
        {
            if (!running)
                return;

            totalTicks++;
            stageTicks++;

            updateBossBar();

            if (stageTicks >= STAGE_DURATION * 20)
            {
                completedStages++;
                stageTicks = 0;

                if (completedStages >= 10)
                {
                    finishBorder();
                    return;
                }

                server.getPlayerList().broadcastSystemMessage(
                        Component.literal(
                                "§cThe world border has closed further!"
                        ),
                        false
                );
            }
        });
    }

    public static void start(MinecraftServer minecraftServer)
    {
        stop();

        server = minecraftServer;

        totalTicks = 0;
        stageTicks = 0;
        completedStages = 0;

        running = true;

        var border = server.overworld().getWorldBorder();

        // Set the starting diameter without changing its centre.
        border.setSize(START_SIZE);

        // Begin one continuous 10-minute shrink.
        border.lerpSizeBetween(
                START_SIZE,
                FINAL_SIZE,
                TOTAL_DURATION * 20L,
                server.overworld().getGameTime()
        );

        bossBar.setVisible(true);

        for (var player : server.getPlayerList().getPlayers())
        {
            bossBar.addPlayer(player);
        }

        updateBossBar();

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§cThe world border has started shrinking!"),
                false
        );
    }

    private static void updateBossBar()
    {
        int remainingTicks = STAGE_DURATION * 20 - stageTicks;

        int seconds = (remainingTicks + 19) / 20;

        bossBar.setProgress(
                (float) remainingTicks / (STAGE_DURATION * 20)
        );

        bossBar.setName(
                Component.literal(
                        "§cNext border closure in: " +
                                String.format("%02d:%02d", seconds / 60, seconds % 60)
                )
        );
    }

    private static void finishBorder()
    {
        running = false;

        bossBar.removeAllPlayers();
        bossBar.setVisible(false);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§cThe world border has reached its final size!"),
                false
        );
    }

    public static void stop()
    {
        running = false;

        if (server != null)
        {
            bossBar.removeAllPlayers();

            // Reset the world border after Survival Games
            server.overworld().getWorldBorder().setSize(10000.0);
        }

        bossBar.setVisible(false);
        server = null;

        totalTicks = 0;
        stageTicks = 0;
        completedStages = 0;
    }
}
