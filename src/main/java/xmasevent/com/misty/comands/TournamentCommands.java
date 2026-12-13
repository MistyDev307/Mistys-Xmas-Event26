package xmasevent.com.misty.comands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

import xmasevent.com.misty.XMasMisty;
import xmasevent.com.misty.tournament.teams.TeamManager;
import xmasevent.com.misty.tournament.TournamentManager;
import xmasevent.com.misty.tournament.TournamentLeaderboard;

import java.util.Map;

public class TournamentCommands {

    private static final Map<String, String> TEAMS = Map.of(
            "red", "Red",
            "blue", "Blue",
            "green", "Green",
            "purple", "Purple",
            "black", "Black",
            "white", "White",
            "pink", "Pink",
            "yellow", "Yellow",
            "orange", "Orange"
    );

    // Player name suggestions
    private static com.mojang.brigadier.suggestion.SuggestionProvider<net.minecraft.commands.CommandSourceStack> onlinePlayerSuggestions =
            (context, builder) -> {
                for (var player : context.getSource().getServer()
                        .getPlayerList().getPlayers()) {
                    builder.suggest(player.getGameProfile().name());
                }
                return builder.buildFuture();
            };

    public static void register() {

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            // TEAM POINTS
            dispatcher.register(
                    Commands.literal("teampoints")
                            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                            .then(Commands.argument("team", StringArgumentType.word())
                                    .suggests((context, builder) ->
                                            com.mojang.brigadier.suggestion.Suggestions.empty())
                                    .suggests((context, builder) ->
                                            net.minecraft.commands.SharedSuggestionProvider.suggest(TEAMS.keySet(), builder))
                                    .then(Commands.argument("points", IntegerArgumentType.integer())
                                            .executes(context -> {
                                                String team = StringArgumentType.getString(context, "team").toLowerCase();
                                                int points = IntegerArgumentType.getInteger(context, "points");
                                                return addTeamPoints(context.getSource(), team, points);
                                            }))
                            )
            );

            // TEAM ADD
            dispatcher.register(
                    Commands.literal("teamadd")
                            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                            .then(Commands.argument("player", StringArgumentType.word())
                                    .suggests(onlinePlayerSuggestions)
                                    .then(Commands.argument("team", StringArgumentType.word())
                                            .suggests((context, builder) ->
                                                    net.minecraft.commands.SharedSuggestionProvider.suggest(
                                                            TeamManager.TEAMS.keySet(), builder))
                                            .executes(context -> {

                                                String player = StringArgumentType.getString(context, "player");
                                                String team = StringArgumentType.getString(context, "team").toLowerCase().trim();

                                                var server = context.getSource().getServer();

                                                TeamManager.registerTeams(server);

                                                boolean success = TeamManager.addPlayer(server, player, team);

                                                if (!success) {
                                                    context.getSource().sendFailure(
                                                            Component.literal("Could not add player! Check the team name and its player limit."));
                                                    return 0;
                                                }

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal("Added " + player + " to " + TeamManager.TEAMS.get(team) + "!"),
                                                        true
                                                );

                                                return 1;
                                            }))
                            )
            );

            // START TOURNAMENT
            dispatcher.register(
                    Commands.literal("starttournament")
                            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                            .executes(context -> {
                                TournamentManager.startTournament(context.getSource().getServer());
                                return 1;
                            })
            );

            // RESET TOURNAMENT
            dispatcher.register(
                    Commands.literal("resettournament")
                            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                            .executes(context -> {
                                TournamentManager.resetTournament(context.getSource().getServer());
                                return 1;
                            })
            );

            // LEADERBOARD
            dispatcher.register(
                    Commands.literal("lb")
                            .executes(context -> {
                                TournamentLeaderboard.displayLeaderboards(context.getSource());
                                return 1;
                            })
            );

            // TEAM REMOVE
            dispatcher.register(
                    Commands.literal("teamremove")
                            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                            .then(Commands.argument("player", StringArgumentType.word())
                                    .suggests(onlinePlayerSuggestions)
                                    .executes(context -> {

                                        String player = StringArgumentType.getString(context, "player");

                                        boolean success = TeamManager.removePlayer(
                                                context.getSource().getServer(),
                                                player
                                        );

                                        if (!success) {
                                            context.getSource().sendFailure(
                                                    Component.literal(player + " is not on a team!")
                                            );
                                            return 0;
                                        }

                                        context.getSource().sendSuccess(
                                                () -> Component.literal("Removed " + player + " from their team!"),
                                                true
                                        );

                                        return 1;
                                    }))
            );

            // START GAME DIRECTLY
            dispatcher.register(
                    Commands.literal("startgame")
                            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                            .then(Commands.argument("game", StringArgumentType.word())
                                    .suggests((context, builder) ->
                                            net.minecraft.commands.SharedSuggestionProvider.suggest(
                                                    TournamentManager.getRegisteredGameNames(), builder))
                                    .executes(context -> {

                                        String game = StringArgumentType.getString(context, "game")
                                                .toLowerCase()
                                                .trim();

                                        var server = context.getSource().getServer();

                                        if (TournamentManager.getCurrentGame() != null) {
                                            context.getSource().sendFailure(
                                                    Component.literal("A game is already running!")
                                            );
                                            return 0;
                                        }

                                        if (!TournamentManager.getRegisteredGameNames().contains(game)) {
                                            context.getSource().sendFailure(
                                                    Component.literal("That game does not exist!")
                                            );
                                            return 0;
                                        }

                                        XMasMisty.COUNTDOWN.stop();
                                        TournamentManager.startGame(server, game);

                                        return 1;
                                    }))
            );

        });

    }

    private static int addTeamPoints(
            net.minecraft.commands.CommandSourceStack source,
            String team,
            int points) {

        String displayName = TEAMS.get(team);

        if (displayName == null) {
            source.sendFailure(Component.literal("That team does not exist!"));
            return 0;
        }

        var scoreboard = source.getServer().getScoreboard();
        var objective = scoreboard.getObjective("tournament");

        if (objective == null) {
            source.sendFailure(Component.literal("Tournament scoreboard has not been created!"));
            return 0;
        }

        if (scoreboard.getPlayerTeam(team) == null) {
            source.sendFailure(Component.literal("That team has not been registered!"));
            return 0;
        }

        TournamentLeaderboard.awardPoints(
                source.getServer(),
                team,
                points
        );

        var score = scoreboard.getOrCreatePlayerScore(
                net.minecraft.world.scores.ScoreHolder.forNameOnly(team),
                objective
        );

        score.add(points);

        source.sendSuccess(
                () -> Component.literal(
                        "Added " + points + " points to " + displayName +
                                "! New score: " + score.get()),
                true
        );

        return 1;
    }

    // COUNTDOWN COMMANDS
    public static void registerCountdownCommands() {

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            dispatcher.register(
                    Commands.literal("countdown")
                            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))

                            // Pause countdown
                            .then(Commands.literal("pause")
                                    .executes(context -> {

                                        XMasMisty.COUNTDOWN.pause();

                                        context.getSource().sendSuccess(
                                                () -> Component.literal("Countdown paused!"),
                                                true
                                        );

                                        return 1;
                                    }))

                            // Resume countdown
                            .then(Commands.literal("resume")
                                    .executes(context -> {

                                        XMasMisty.COUNTDOWN.resume();

                                        context.getSource().sendSuccess(
                                                () -> Component.literal("Countdown resumed!"),
                                                true
                                        );

                                        return 1;
                                    }))

                            // Start countdown
                            .then(Commands.literal("start")
                                    .then(Commands.argument("seconds", IntegerArgumentType.integer(1))
                                            .executes(context -> {

                                                int seconds = IntegerArgumentType.getInteger(context, "seconds");

                                                XMasMisty.COUNTDOWN.start(
                                                        context.getSource().getServer(),
                                                        seconds,
                                                        "Ends in: "
                                                );

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal("Countdown started for " + seconds + " seconds!"),
                                                        true
                                                );

                                                return 1;
                                            })))
            );

        });
    }

}