package xmasevent.com.misty.games.capturepoint;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import xmasevent.com.misty.XMasMisty;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import xmasevent.com.misty.tournament.MusicManager;

public class CapturePointRoundManager
{
    public enum Result
    {
        TEAM_ONE_WIN,
        TEAM_TWO_WIN,
        DRAW
    }

    private static class ArenaMatch
    {
        private final CapturePointArena arena;
        private final String teamOne;
        private final String teamTwo;
        private boolean started = false;

        private boolean finished = false;

        private ArenaMatch(
                CapturePointArena arena,
                String teamOne,
                String teamTwo)
        {
            this.arena = arena;
            this.teamOne = teamOne;
            this.teamTwo = teamTwo;
        }

    }
    private static class TeamStats
    {
        private int wins = 0;
        private int losses = 0;
        private int draws = 0;
        private int matchesPlayed = 0;
    }

    public record MatchResultRecord(
            int round,
            String arena,
            String teamOne,
            String teamTwo,
            Result result
    ) {}

    private static final Map<String, TeamStats> TEAM_STATS =
            new HashMap<>();

    private static final List<MatchResultRecord> MATCH_RESULTS =
            new ArrayList<>();

    private static MinecraftServer server;

    private static int currentRound = 1;

    private static boolean tournamentRunning = false;
    private static boolean roundRunning = false;

    private static final Map<String, ArenaMatch> ACTIVE_MATCHES =
            new HashMap<>();

    private static final Map<UUID, GameType> ORIGINAL_GAME_MODES =
            new HashMap<>();

    private static final int PREPARATION_TIME = 10;
    private static final int INTERMISSION_TIME = 10;

    private static final int[][] SPAWN_OFFSETS =
            {
                    {-1, -1},
                    {1, -1},
                    {-1, 1},
                    {1, 1}
            };

    // =====================================================
    // START TOURNAMENT
    // =====================================================

    public static void start(MinecraftServer minecraftServer)
    {
        if (tournamentRunning)
            return;

        server = minecraftServer;

        currentRound = 1;
        tournamentRunning = true;

        TEAM_STATS.clear();
        MATCH_RESULTS.clear();

        ORIGINAL_GAME_MODES.clear();

        startRound();
    }

    // =====================================================
    // START ROUND
    // =====================================================

    private static void startRound()
    {
        if (!tournamentRunning)
            return;

        CapturePointRotation.Round round =
                CapturePointRotation.getRound(currentRound);

        if (round == null)
        {
            finishTournament();
            return;
        }

        ACTIVE_MATCHES.clear();
        roundRunning = true;

        announceRound(round);

        List<CapturePointArena> arenas =
                CapturePointArenaConfig.ARENAS;

        for (int i = 0; i < round.matches().size(); i++)
        {
            CapturePointRotation.Match match =
                    round.matches().get(i);

            CapturePointArena arena = arenas.get(i);

            ArenaMatch arenaMatch = new ArenaMatch(
                    arena,
                    match.teamOne(),
                    match.teamTwo()
            );

            ACTIVE_MATCHES.put(arena.name(), arenaMatch);
        }

        preparePlayers(round);

        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§eBoth arenas will open in "
                        + PREPARATION_TIME + " seconds!"),
                false
        );

        XMasMisty.COUNTDOWN.start(
                server,
                PREPARATION_TIME,
                "Round starts in",
                CapturePointRoundManager::beginRound
        );
    }

    // =====================================================
    // ROUND ANNOUNCEMENTS
    // =====================================================

    private static void announceRound(CapturePointRotation.Round round)
    {
        broadcast("§6========== CAPTURE POINT ==========");

        broadcast("§eROUND " + currentRound + " OF "
                + CapturePointRotation.getTotalRounds());

        for (int i = 0; i < round.matches().size(); i++)
        {
            CapturePointRotation.Match match =
                    round.matches().get(i);

            broadcast(
                    "§6Arena " + (i + 1) + ": §a"
                            + match.teamOne().toUpperCase()
                            + " §7VS §c"
                            + match.teamTwo().toUpperCase()
            );
        }

        broadcast("§e"
                + round.byeTeam().toUpperCase()
                + " TEAM HAS A BYE!");
    }

    // =====================================================
    // PREPARE PLAYERS
    // =====================================================

    private static void preparePlayers(CapturePointRotation.Round round)
    {
        for (ServerPlayer player :
                server.getPlayerList().getPlayers())
        {
            PlayerTeam scoreboardTeam =
                    server.getScoreboard().getPlayersTeam(
                            player.getScoreboardName()
                    );

            if (scoreboardTeam == null)
                continue;

            String team = scoreboardTeam.getName().toLowerCase();

            saveOriginalGameMode(player);

            player.setGameMode(GameType.ADVENTURE);

            boolean assigned = false;

            for (ArenaMatch match : ACTIVE_MATCHES.values())
            {
                if (match.teamOne.equals(team))
                {
                    teleportToSpawn(
                            player,
                            match.arena.teamOneSpawn(),
                            team
                    );

                    assigned = true;
                    break;
                }

                if (match.teamTwo.equals(team))
                {
                    teleportToSpawn(
                            player,
                            match.arena.teamTwoSpawn(),
                            team
                    );

                    assigned = true;
                    break;
                }
            }

            // Players whose team has a bye go to the break area.
            if (!assigned)
            {
                player.teleportTo(
                        CapturePointArenaConfig.MAIN_BREAK_AREA.getX() + 0.5,
                        CapturePointArenaConfig.MAIN_BREAK_AREA.getY(),
                        CapturePointArenaConfig.MAIN_BREAK_AREA.getZ() + 0.5
                );
            }
        }
    }

    private static void teleportToSpawn(
            ServerPlayer player,
            BlockPos spawn,
            String team)
    {
        int playerIndex = 0;

        for (ServerPlayer other :
                server.getPlayerList().getPlayers())
        {
            if (other == player)
                break;

            PlayerTeam otherTeam =
                    server.getScoreboard().getPlayersTeam(
                            other.getScoreboardName()
                    );

            if (otherTeam != null
                    && otherTeam.getName().equalsIgnoreCase(team))
            {
                playerIndex++;
            }
        }

        if (playerIndex >= SPAWN_OFFSETS.length)
        {
            throw new IllegalStateException(
                    "Team " + team + " has more than four players!"
            );
        }

        int offsetX = SPAWN_OFFSETS[playerIndex][0];
        int offsetZ = SPAWN_OFFSETS[playerIndex][1];

        player.teleportTo(
                spawn.getX() + offsetX + 0.5,
                spawn.getY(),
                spawn.getZ() + offsetZ + 0.5
        );
    }

    private static void saveOriginalGameMode(ServerPlayer player)
    {
        ORIGINAL_GAME_MODES.putIfAbsent(
                player.getUUID(),
                player.gameMode.getGameModeForPlayer()
        );
    }

    // =====================================================
    // START BOTH MATCHES
    // =====================================================

    private static void beginRound(MinecraftServer minecraftServer)
    {
        if (!tournamentRunning || !roundRunning)
            return;

        MusicManager.playCapturePointMusic(minecraftServer);

        ServerLevel level = minecraftServer.overworld();

        for (ArenaMatch match : ACTIVE_MATCHES.values())
        {
            CapturePointBarrierManager.removeBarriers(
                    level,
                    match.arena
            );
            CapturePointEliminationManager.startMatch(
                    minecraftServer,
                    match.arena.name(),
                    match.teamOne,
                    match.teamTwo
            );
            match.started = true;

            CapturePointDisplayManager.start(level, match.arena);

            CapturePointArenaCaptureManager.start(match.arena.name());

            setTeamGameMode(match.teamOne, GameType.SURVIVAL);
            setTeamGameMode(match.teamTwo, GameType.SURVIVAL);

            giveTeamEquipment(match.teamOne);
            giveTeamEquipment(match.teamTwo);
        }

        broadcast("§aBOTH ARENAS ARE OPEN! FIGHT!");
    }

    private static void setTeamGameMode(
            String team,
            GameType gameType)
    {
        for (ServerPlayer player :
                server.getPlayerList().getPlayers())
        {
            PlayerTeam scoreboardTeam =
                    server.getScoreboard().getPlayersTeam(
                            player.getScoreboardName()
                    );

            if (scoreboardTeam != null
                    && scoreboardTeam.getName().equalsIgnoreCase(team))
            {
                player.setGameMode(gameType);
            }
        }
    }

    // =====================================================
    // FINISH ONE ARENA
    // =====================================================

    public static void finishArenaMatch(
            String arenaName,
            Result result)
    {
        if (!tournamentRunning)
            return;

        ArenaMatch match = ACTIVE_MATCHES.get(arenaName);

        if (match == null || match.finished)
            return;

        match.finished = true;
        recordMatchResult(arenaName, match, result);

        // Clear both teams' inventories at the end of the match.
        clearTeamInventory(match.teamOne);
        clearTeamInventory(match.teamTwo);

        ServerLevel level = server.overworld();

        CapturePointDisplayManager.remove(arenaName);
        CapturePointArenaCaptureManager.stop(arenaName);
        CapturePointBarrierManager.restoreBarriers(
                level,
                match.arena
        );
        CapturePointEliminationManager.removeMatch(arenaName);

        setTeamGameMode(match.teamOne, GameType.ADVENTURE);
        setTeamGameMode(match.teamTwo, GameType.ADVENTURE);

        sendTeamToBreakArea(match.teamOne);
        sendTeamToBreakArea(match.teamTwo);

        String winner = switch (result)
        {
            case TEAM_ONE_WIN -> match.teamOne;
            case TEAM_TWO_WIN -> match.teamTwo;
            case DRAW -> null;
        };

        if (winner == null)
        {
            broadcast("§e" + arenaName + " ended in a draw!");
        }
        else
        {
            broadcast("§6" + winner.toUpperCase()
                    + " TEAM WINS IN " + arenaName.toUpperCase() + "!");
        }

        checkRoundFinished();
    }

    private static void sendTeamToBreakArea(String team)
    {
        BlockPos breakArea =
                CapturePointArenaConfig.MAIN_BREAK_AREA;

        for (ServerPlayer player :
                server.getPlayerList().getPlayers())
        {
            PlayerTeam scoreboardTeam =
                    server.getScoreboard().getPlayersTeam(
                            player.getScoreboardName()
                    );

            if (scoreboardTeam == null
                    || !scoreboardTeam.getName().equalsIgnoreCase(team))
                continue;

            player.teleportTo(
                    breakArea.getX() + 0.5,
                    breakArea.getY(),
                    breakArea.getZ() + 0.5
            );
        }
    }

    // =====================================================
    // CHECK WHETHER BOTH MATCHES HAVE FINISHED
    // =====================================================

    private static void checkRoundFinished()
    {
        for (ArenaMatch match : ACTIVE_MATCHES.values())
        {
            if (!match.finished)
                return;
        }

        roundRunning = false;

        if (currentRound >= CapturePointRotation.getTotalRounds())
        {
            finishTournament();
            return;
        }

        broadcast("§eBoth matches are complete!");

        XMasMisty.COUNTDOWN.start(
                server,
                INTERMISSION_TIME,
                "Next round starts in",
                minecraftServer ->
                {
                    currentRound++;
                    startRound();
                }
        );
    }

    // =====================================================
    // FINISH TOURNAMENT
    // =====================================================

    private static void finishTournament()
    {
        XMasMisty.COUNTDOWN.stop();
        CapturePointArenaCaptureManager.reset();
        CapturePointDisplayManager.removeAll();
        CapturePointEliminationManager.reset();

        CapturePointBarrierManager.restoreAll(server.overworld());

        for (ServerPlayer player :
                server.getPlayerList().getPlayers())
        {
            GameType original =
                    ORIGINAL_GAME_MODES.get(player.getUUID());

            if (original != null)
                player.setGameMode(original);
        }

        ORIGINAL_GAME_MODES.clear();
        ACTIVE_MATCHES.clear();

        tournamentRunning = false;
        roundRunning = false;

        broadcast("§6CAPTURE POINT TOURNAMENT COMPLETE!");
        xmasevent.com.misty.tournament.TournamentManager.finishCurrentGame(server);
    }

    // =====================================================
    // STOP / CANCEL
    // =====================================================

    public static void stop()
    {
        XMasMisty.COUNTDOWN.stop();
        CapturePointArenaCaptureManager.reset();
        CapturePointDisplayManager.removeAll();
        CapturePointEliminationManager.reset();

        if (server != null)
        {
            CapturePointBarrierManager.restoreAll(
                    server.overworld()
            );

            for (ServerPlayer player :
                    server.getPlayerList().getPlayers())
            {
                GameType original =
                        ORIGINAL_GAME_MODES.get(player.getUUID());

                if (original != null)
                    player.setGameMode(original);
            }
        }

        ORIGINAL_GAME_MODES.clear();
        ACTIVE_MATCHES.clear();

        tournamentRunning = false;
        roundRunning = false;

        currentRound = 1;
        server = null;
    }

    // =====================================================
    // GETTERS
    // =====================================================

    public static boolean isTournamentRunning()
    {
        return tournamentRunning;
    }

    public static boolean isRoundRunning()
    {
        return roundRunning;
    }

    public static boolean isArenaMatchRunning(String arenaName)
    {
        ArenaMatch match = ACTIVE_MATCHES.get(arenaName);

        return match != null && !match.finished;
    }

    public static String getArenaTeamOne(String arenaName)
    {
        ArenaMatch match = ACTIVE_MATCHES.get(arenaName);

        return match == null ? null : match.teamOne;
    }

    public static String getArenaTeamTwo(String arenaName)
    {
        ArenaMatch match = ACTIVE_MATCHES.get(arenaName);

        return match == null ? null : match.teamTwo;
    }

    public static int getCurrentRound()
    {
        return currentRound;
    }

    private static void broadcast(String message)
    {
        server.getPlayerList().broadcastSystemMessage(
                Component.literal(message),
                false
        );
    }
    public static boolean isArenaMatchActive(String arenaName)
    {
        ArenaMatch match = ACTIVE_MATCHES.get(arenaName);

        return match != null && match.started && !match.finished;
    }
    private static void recordMatchResult(
            String arenaName,
            ArenaMatch match,
            Result result)
    {
        TeamStats teamOneStats = TEAM_STATS.computeIfAbsent(
                match.teamOne,
                team -> new TeamStats()
        );

        TeamStats teamTwoStats = TEAM_STATS.computeIfAbsent(
                match.teamTwo,
                team -> new TeamStats()
        );

        teamOneStats.matchesPlayed++;
        teamTwoStats.matchesPlayed++;

        switch (result)
        {
            case TEAM_ONE_WIN ->
            {
                teamOneStats.wins++;
                teamTwoStats.losses++;
            }

            case TEAM_TWO_WIN ->
            {
                teamTwoStats.wins++;
                teamOneStats.losses++;
            }

            case DRAW ->
            {
                teamOneStats.draws++;
                teamTwoStats.draws++;
            }
        }

        MATCH_RESULTS.add(new MatchResultRecord(
                currentRound,
                arenaName,
                match.teamOne,
                match.teamTwo,
                result
        ));
    }
    public static int getTeamWins(String team)
    {
        TeamStats stats = TEAM_STATS.get(team.toLowerCase());
        return stats == null ? 0 : stats.wins;
    }

    public static int getTeamLosses(String team)
    {
        TeamStats stats = TEAM_STATS.get(team.toLowerCase());
        return stats == null ? 0 : stats.losses;
    }

    public static int getTeamDraws(String team)
    {
        TeamStats stats = TEAM_STATS.get(team.toLowerCase());
        return stats == null ? 0 : stats.draws;
    }

    public static int getTeamMatchesPlayed(String team)
    {
        TeamStats stats = TEAM_STATS.get(team.toLowerCase());
        return stats == null ? 0 : stats.matchesPlayed;
    }

    public static List<MatchResultRecord> getMatchResults()
    {
        return List.copyOf(MATCH_RESULTS);
    }

    private static void giveTeamEquipment(String team)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            PlayerTeam scoreboardTeam =
                    server.getScoreboard().getPlayersTeam(
                            player.getScoreboardName()
                    );

            if (scoreboardTeam == null
                    || !scoreboardTeam.getName().equalsIgnoreCase(team))
                continue;

            // Don't give equipment to eliminated players.
            if (CapturePointEliminationManager.isEliminated(player.getUUID()))
                continue;

            // Clear existing inventory.
            player.getInventory().clearContent();

            // Iron armour.
            player.setItemSlot(
                    EquipmentSlot.HEAD,
                    new ItemStack(Items.IRON_HELMET)
            );

            player.setItemSlot(
                    EquipmentSlot.CHEST,
                    new ItemStack(Items.IRON_CHESTPLATE)
            );

            player.setItemSlot(
                    EquipmentSlot.LEGS,
                    new ItemStack(Items.IRON_LEGGINGS)
            );

            player.setItemSlot(
                    EquipmentSlot.FEET,
                    new ItemStack(Items.IRON_BOOTS)
            );

            // Iron sword.
            player.getInventory().add(
                    new ItemStack(Items.IRON_SWORD)
            );
        }
    }

    private static void clearTeamInventory(String team)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            PlayerTeam scoreboardTeam =
                    server.getScoreboard().getPlayersTeam(
                            player.getScoreboardName()
                    );

            if (scoreboardTeam == null
                    || !scoreboardTeam.getName().equalsIgnoreCase(team))
                continue;

            player.getInventory().clearContent();
        }
    }

    public static void teleportEliminatedPlayerToTeamSpawn(ServerPlayer player)
    {
        String arenaName =
                CapturePointEliminationManager.getPlayerArena(player.getUUID());

        String team =
                CapturePointEliminationManager.getPlayerTeam(player.getUUID());

        if (arenaName == null || team == null)
            return;

        ArenaMatch match = ACTIVE_MATCHES.get(arenaName);

        if (match == null)
            return;

        BlockPos spawn;

        if (team.equalsIgnoreCase(match.teamOne))
        {
            spawn = match.arena.teamOneSpawn();
        }
        else if (team.equalsIgnoreCase(match.teamTwo))
        {
            spawn = match.arena.teamTwoSpawn();
        }
        else
        {
            return;
        }

        teleportToSpawn(player, spawn, team);
    }
}