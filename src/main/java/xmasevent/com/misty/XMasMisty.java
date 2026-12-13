package xmasevent.com.misty;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import xmasevent.com.misty.games.blockparty.BlockPartyEliminationManager;
import xmasevent.com.misty.games.brewingcompetition.*;
import xmasevent.com.misty.games.capturepoint.CapturePointArenaCaptureManager;
import xmasevent.com.misty.games.capturepoint.CapturePointDisplayManager;
import xmasevent.com.misty.games.capturepoint.CapturePointEvents;
import xmasevent.com.misty.games.presenthunt.PresentHuntLocations;
import xmasevent.com.misty.games.presenthunt.PresentHuntManager;
import xmasevent.com.misty.games.presenthunt.PresentHuntMechanics;
import xmasevent.com.misty.games.snowballshowdown.SnowballLocations;
import xmasevent.com.misty.games.spleef.SpleefEliminationManager;
import xmasevent.com.misty.games.survivalgames.SurvivalGamesBorderManager;
import xmasevent.com.misty.games.survivalgames.SurvivalGamesChestHandler;
import xmasevent.com.misty.games.survivalgames.SurvivalGamesManager;
import xmasevent.com.misty.tournament.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import xmasevent.com.misty.comands.TournamentCommands;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import xmasevent.com.misty.games.snowballshowdown.SnowballPickupManager;
import xmasevent.com.misty.games.survivalgames.SurvivalGamesEliminationManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import xmasevent.com.misty.games.capturepoint.CapturePointCaptureManager;
import xmasevent.com.misty.games.spleef.SpleefManager;
import xmasevent.com.misty.games.spleef.SpleefSnowManager;
import xmasevent.com.misty.games.blockparty.BlockPartyManager;

public class XMasMisty implements ModInitializer {
	public static final String MOD_ID = "xmasmisty";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");
		TournamentManager.registerAllGames();

		GameVotingManager.registerTickEvents();

		RaceMechanics.register();
		COUNTDOWN.register();
		PresentHuntMechanics.registerAttackEvent();
		PresentHuntManager.registerDisconnectEvent();
		TournamentLeaderboard leaderboard = new TournamentLeaderboard();
		SnowballPickupManager.register();
		SurvivalGamesChestHandler.register();
		SurvivalGamesEliminationManager.registerEvents();
		SurvivalGamesBorderManager.registerEvents();
		ServerTickEvents.END_SERVER_TICK.register(CapturePointCaptureManager::tick);
		CapturePointEvents.register();
		ServerTickEvents.END_SERVER_TICK.register(CapturePointArenaCaptureManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(CapturePointDisplayManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(SpleefEliminationManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(MusicManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(BlockPartyEliminationManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(BrewingSectionSelectionTimer::tick);
		ServerTickEvents.END_SERVER_TICK.register(BrewingSubmissionManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(BrewingIngredientSpawnManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(BrewingChestManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(BrewingNetherWartManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(BrewingCompetitionTimer::tick);
		BrewingSectionCommand.register();
		ReadyCheckCommand.register();

		SpleefSnowManager.register();

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
		{
			ReadyCheckManager.sendReadyCheckMessage(handler.player);
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
		{
			ReadyCheckManager.removePlayer(handler.player);
		});




		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			leaderboard.createLeaderBoard(server);
			// Initialise Present Hunt locations
			PresentHuntLocations.setHiderSpawn(new BlockPos(1010, 4, 998));
			PresentHuntLocations.setSeekerSpawn(new BlockPos(1001, 4, 998));
			PresentHuntLocations.setSeekerReleaseSpawn(new BlockPos(1010, 4, 998));
			PresentHuntLocations.setExplorationSpawn(new BlockPos(1010, 4, 998));
			// Snowball Showdown locations
			SnowballLocations.setTeamOneSpawn(new BlockPos(474,2,521));
			SnowballLocations.setTeamTwoSpawn(new BlockPos(474,2,434));
			SnowballLocations.setSpectatorSpawn(new BlockPos(474,2,479));


			MusicManager.playLobbyMusic(server);
			BrewingCompetitionLocationSetup.registerLocations();


		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
		{
			SpleefEliminationManager.handleDisconnect(handler.player, server);
		});

		TournamentCommands.register();
		TournamentCommands.registerCountdownCommands();

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			TournamentManager.handlePlayerJoin(handler.player);
			SurvivalGamesManager.handlePlayerJoin(handler.player);
			SpleefManager.handlePlayerJoin(handler.player);
			BlockPartyManager.handlePlayerJoin(handler.player);
			MusicManager.playCurrentMusicForPlayer(handler.player);
			BrewingTeamManager.registerPlayerFromTournament(handler.player, server);
		});

	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static final TournamentCountdown COUNTDOWN = new TournamentCountdown();


}
