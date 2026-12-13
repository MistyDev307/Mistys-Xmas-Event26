package xmasevent.com.misty.tournament;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


import xmasevent.com.misty.tournament.teams.TeamManager;

public class ReadyCheckManager
{
    private static boolean individualActive = false;
    private static boolean teamActive = false;

    private static final Set<UUID> individualReady = new HashSet<>();
    private static final Set<String> teamsReady = new HashSet<>();

    private static MinecraftServer server;


    public static void startIndividual(MinecraftServer minecraftServer)
    {
        server = minecraftServer;
        individualReady.clear();
        individualActive = true;

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(" ")
            );

            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§6§lREADY CHECK")
            );

            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("Click below when you are ready.")
            );

            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§a[READY]")
                            .withStyle(style -> style
                                    .withClickEvent(new net.minecraft.network.chat.ClickEvent.RunCommand(
                                            "/readycheck confirm"
                                    ))
                                    .withUnderlined(true)
                            )
            );
        }

        server.getPlayerList().broadcastSystemMessage(
                net.minecraft.network.chat.Component.literal("§eAn individual ready check has started!"),
                false
        );
    }

    public static void startTeam(MinecraftServer minecraftServer)
    {
        server = minecraftServer;
        teamsReady.clear();
        teamActive = true;

        String[] teams = {"red", "blue", "green", "purple", "yellow"};

        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§6§lTEAM READY CHECK")
            );

            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("Your team must confirm that everyone is ready.")
            );

            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§a[TEAM READY]")
                            .withStyle(style -> style
                                    .withClickEvent(new net.minecraft.network.chat.ClickEvent.RunCommand(
                                            "/readycheck confirmteam"
                                    ))
                                    .withUnderlined(true)
                            )
            );
        }

        server.getPlayerList().broadcastSystemMessage(
                net.minecraft.network.chat.Component.literal("§eA team ready check has started!"),
                false
        );
    }

    public static void confirmIndividual(ServerPlayer player)
    {
        if (!individualActive)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§cThere is no active individual ready check.")
            );
            return;
        }

        if (!individualReady.add(player.getUUID()))
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§eYou have already marked yourself ready!")
            );
            return;
        }

        server.getPlayerList().broadcastSystemMessage(
                net.minecraft.network.chat.Component.literal("§a" + player.getName().getString() + " is ready!"),
                false
        );
        boolean everyoneReady = server.getPlayerList().getPlayers().stream()
                .allMatch(onlinePlayer -> individualReady.contains(onlinePlayer.getUUID()));

        if (everyoneReady)
        {
            individualActive = false;

            server.getPlayerList().broadcastSystemMessage(
                    net.minecraft.network.chat.Component.literal("§a§lEveryone is ready! Individual ready check complete."),
                    false
            );
        }
    }

    public static void showList(ServerPlayer player)
    {
        if (!individualActive && !teamActive)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§cThere is no active ready check.")
            );
            return;
        }

        player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal("§6§l===== READY CHECK STATUS =====")
        );

        if (individualActive)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§eIndividual players still needed:")
            );

            for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers())
            {
                if (!individualReady.contains(onlinePlayer.getUUID()))
                {
                    player.sendSystemMessage(
                            net.minecraft.network.chat.Component.literal("§c- " + onlinePlayer.getName().getString())
                    );
                }
            }

            if (individualReady.size() == server.getPlayerList().getPlayers().size())
            {
                player.sendSystemMessage(
                        net.minecraft.network.chat.Component.literal("§aEveryone is ready!")
                );
            }
        }

        if (teamActive)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§eTeams still needed:")
            );

            String[] teams = {"red", "blue", "green", "purple", "yellow"};

            for (String team : teams)
            {
                if (!teamsReady.contains(team))
                {
                    player.sendSystemMessage(
                            net.minecraft.network.chat.Component.literal("§c- " + team.toUpperCase())
                    );
                }
            }

            if (teamsReady.size() == teams.length)
            {
                player.sendSystemMessage(
                        net.minecraft.network.chat.Component.literal("§aAll teams are ready!")
                );
            }
        }
    }

    private static String getPlayerTeam(ServerPlayer player)
    {
        var team = player.getTeam();

        if (team == null)
        {
            return null;
        }

        String teamName = team.getName().toLowerCase();

        return TeamManager.TEAMS.containsKey(teamName) ? teamName : null;
    }

    public static void confirmTeam(ServerPlayer player)
    {
        if (!teamActive)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§cThere is no active team ready check.")
            );
            return;
        }

        String team = getPlayerTeam(player);

        if (team == null)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§cYou are not assigned to a tournament team!")
            );
            return;
        }

        if (!teamsReady.add(team))
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§eYour team has already marked itself ready!")
            );
            return;
        }

        server.getPlayerList().broadcastSystemMessage(
                net.minecraft.network.chat.Component.literal("§a" + TeamManager.TEAMS.get(team) + " team is ready!"),
                false
        );

        boolean allTeamsReady = TeamManager.TEAMS.keySet().stream()
                .allMatch(teamsReady::contains);

        if (allTeamsReady)
        {
            teamActive = false;

            server.getPlayerList().broadcastSystemMessage(
                    net.minecraft.network.chat.Component.literal("§a§lAll teams are ready! Team ready check complete."),
                    false
            );
        }

    }

    public static void sendReadyCheckMessage(ServerPlayer player)
    {
        if (individualActive)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§6§lINDIVIDUAL READY CHECK")
            );

            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§a[READY]")
                            .withStyle(style -> style
                                    .withClickEvent(new net.minecraft.network.chat.ClickEvent.RunCommand(
                                            "/readycheck confirm"
                                    ))
                                    .withUnderlined(true)
                            )
            );
        }

        if (teamActive)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§6§lTEAM READY CHECK")
            );

            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§a[TEAM READY]")
                            .withStyle(style -> style
                                    .withClickEvent(new net.minecraft.network.chat.ClickEvent.RunCommand(
                                            "/readycheck confirmteam"
                                    ))
                                    .withUnderlined(true)
                            )
            );
        }
    }

    public static void removePlayer(ServerPlayer player)
    {
        individualReady.remove(player.getUUID());
    }

    public static void cancel(ServerPlayer player)
    {
        if (!individualActive && !teamActive)
        {
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§cThere are no active ready checks to cancel.")
            );
            return;
        }

        individualActive = false;
        teamActive = false;

        individualReady.clear();
        teamsReady.clear();

        server.getPlayerList().broadcastSystemMessage(
                net.minecraft.network.chat.Component.literal("§c§lThe ready check has been cancelled!"),
                false
        );
    }
}
