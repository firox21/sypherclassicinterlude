package org.emrgcore.gameserver;

import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.Calendar;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;

import org.emrgcore.Config;
import org.emrgcore.commons.database.DatabaseFactory;
import org.emrgcore.commons.enums.ServerMode;
import org.emrgcore.commons.network.ConnectionBuilder;
import org.emrgcore.commons.network.ConnectionHandler;
import org.emrgcore.commons.threads.ThreadPool;
import org.emrgcore.commons.util.DeadLockDetector;
import org.emrgcore.commons.util.PropertiesParser;
import org.emrgcore.gameserver.cache.HtmCache;
import org.emrgcore.gameserver.data.BotReportTable;
import org.emrgcore.gameserver.data.SchemeBufferTable;
import org.emrgcore.gameserver.data.sql.AnnouncementsTable;
import org.emrgcore.gameserver.data.sql.CharInfoTable;
import org.emrgcore.gameserver.data.sql.CharSummonTable;
import org.emrgcore.gameserver.data.sql.ClanTable;
import org.emrgcore.gameserver.data.sql.CrestTable;
import org.emrgcore.gameserver.data.sql.IndividualVoteTable;
import org.emrgcore.gameserver.data.sql.OfflineTraderTable;
import org.emrgcore.gameserver.data.sql.PartyMatchingHistoryTable;
import org.emrgcore.gameserver.data.xml.ActionData;
import org.emrgcore.gameserver.data.xml.AdminData;
import org.emrgcore.gameserver.data.xml.AppearanceItemData;
import org.emrgcore.gameserver.data.xml.ArmorSetData;
import org.emrgcore.gameserver.data.xml.AttendanceRewardData;
import org.emrgcore.gameserver.data.xml.BeautyShopData;
import org.emrgcore.gameserver.data.xml.BuyListData;
import org.emrgcore.gameserver.data.xml.CategoryData;
import org.emrgcore.gameserver.data.xml.ClanHallData;
import org.emrgcore.gameserver.data.xml.ClassListData;
import org.emrgcore.gameserver.data.xml.CombinationItemsData;
import org.emrgcore.gameserver.data.xml.CubicData;
import org.emrgcore.gameserver.data.xml.DailyMissionData;
import org.emrgcore.gameserver.data.xml.DoorData;
import org.emrgcore.gameserver.data.xml.CustomQuestRateData;
import org.emrgcore.gameserver.data.xml.DynamicExpRateData;
import org.emrgcore.gameserver.data.xml.ElementalAttributeData;
import org.emrgcore.gameserver.data.xml.EnchantItemData;
import org.emrgcore.gameserver.data.xml.EnchantItemGroupsData;
import org.emrgcore.gameserver.data.xml.EnchantItemHPBonusData;
import org.emrgcore.gameserver.data.xml.EnchantItemOptionsData;
import org.emrgcore.gameserver.data.xml.EnchantSkillGroupsData;
import org.emrgcore.gameserver.data.xml.ExperienceData;
import org.emrgcore.gameserver.data.xml.FakePlayerData;
import org.emrgcore.gameserver.data.xml.FenceData;
import org.emrgcore.gameserver.data.xml.FishData;
import org.emrgcore.gameserver.data.xml.FishingMonstersData;
import org.emrgcore.gameserver.data.xml.FishingRodsData;
import org.emrgcore.gameserver.data.xml.HennaData;
import org.emrgcore.gameserver.data.xml.HitConditionBonusData;
import org.emrgcore.gameserver.data.xml.InitialEquipmentData;
import org.emrgcore.gameserver.data.xml.InitialShortcutData;
import org.emrgcore.gameserver.data.xml.ItemCrystallizationData;
import org.emrgcore.gameserver.data.xml.ItemData;
import org.emrgcore.gameserver.data.xml.KarmaData;
import org.emrgcore.gameserver.data.xml.LevelUpCrystalData;
import org.emrgcore.gameserver.data.xml.MultisellData;
import org.emrgcore.gameserver.data.xml.NpcData;
import org.emrgcore.gameserver.data.xml.NpcNameLocalisationData;
import org.emrgcore.gameserver.data.xml.OptionData;
import org.emrgcore.gameserver.data.xml.PetDataTable;
import org.emrgcore.gameserver.data.xml.PetSkillData;
import org.emrgcore.gameserver.data.xml.PlayerTemplateData;
import org.emrgcore.gameserver.data.xml.PlayerXpPercentLostData;
import org.emrgcore.gameserver.data.xml.PrimeShopData;
import org.emrgcore.gameserver.data.xml.RecipeData;
import org.emrgcore.gameserver.data.xml.ResidenceFunctionsData;
import org.emrgcore.gameserver.data.xml.SayuneData;
import org.emrgcore.gameserver.data.xml.SecondaryAuthData;
import org.emrgcore.gameserver.data.xml.SendMessageLocalisationData;
import org.emrgcore.gameserver.data.xml.ShuttleData;
import org.emrgcore.gameserver.data.xml.SiegeScheduleData;
import org.emrgcore.gameserver.data.xml.SkillData;
import org.emrgcore.gameserver.data.xml.SkillRoutes;
import org.emrgcore.gameserver.data.xml.SkillTreeData;
import org.emrgcore.gameserver.data.xml.SpawnData;
import org.emrgcore.gameserver.data.xml.StaticObjectData;
import org.emrgcore.gameserver.data.xml.TeleporterData;
import org.emrgcore.gameserver.data.xml.TransformData;
import org.emrgcore.gameserver.data.xml.VariationData;
import org.emrgcore.gameserver.data.xml.VipData;
import org.emrgcore.gameserver.data.xml.VoteSiteData;
import org.emrgcore.gameserver.data.xml.emerge.ManagerTeleportsData;
import org.emrgcore.gameserver.geoengine.GeoEngine;
import org.emrgcore.gameserver.handler.ConditionHandler;
import org.emrgcore.gameserver.handler.DailyMissionHandler;
import org.emrgcore.gameserver.handler.EffectHandler;
import org.emrgcore.gameserver.handler.SkillConditionHandler;
import org.emrgcore.gameserver.instancemanager.AntiFeedManager;
import org.emrgcore.gameserver.instancemanager.BoatManager;
import org.emrgcore.gameserver.instancemanager.CaptchaManager;
import org.emrgcore.gameserver.instancemanager.CastleManager;
import org.emrgcore.gameserver.instancemanager.CastleManorManager;
import org.emrgcore.gameserver.instancemanager.ClanHallAuctionManager;
import org.emrgcore.gameserver.instancemanager.CursedWeaponsManager;
import org.emrgcore.gameserver.instancemanager.CustomMailManager;
import org.emrgcore.gameserver.instancemanager.DBSpawnManager;
import org.emrgcore.gameserver.instancemanager.DailyResetManager;
import org.emrgcore.gameserver.instancemanager.DimensionalRiftManager;
import org.emrgcore.gameserver.instancemanager.FakePlayerChatManager;
import org.emrgcore.gameserver.instancemanager.FishingChampionshipManager;
import org.emrgcore.gameserver.instancemanager.GlobalVariablesManager;
import org.emrgcore.gameserver.instancemanager.GrandBossManager;
import org.emrgcore.gameserver.instancemanager.IdManager;
import org.emrgcore.gameserver.instancemanager.InstanceManager;
import org.emrgcore.gameserver.instancemanager.ItemAuctionManager;
import org.emrgcore.gameserver.instancemanager.ItemCommissionManager;
import org.emrgcore.gameserver.instancemanager.ItemsOnGroundManager;
import org.emrgcore.gameserver.instancemanager.MailManager;
import org.emrgcore.gameserver.instancemanager.MapRegionManager;
import org.emrgcore.gameserver.instancemanager.MatchingRoomManager;
import org.emrgcore.gameserver.instancemanager.MentorManager;
import org.emrgcore.gameserver.instancemanager.PcCafePointsManager;
import org.emrgcore.gameserver.instancemanager.PetitionManager;
import org.emrgcore.gameserver.instancemanager.PrecautionaryRestartManager;
import org.emrgcore.gameserver.instancemanager.PremiumManager;
import org.emrgcore.gameserver.instancemanager.PunishmentManager;
import org.emrgcore.gameserver.instancemanager.QuestManager;
import org.emrgcore.gameserver.instancemanager.SellBuffsManager;
import org.emrgcore.gameserver.instancemanager.ServerRestartManager;
import org.emrgcore.gameserver.instancemanager.SiegeGuardManager;
import org.emrgcore.gameserver.instancemanager.SiegeManager;
import org.emrgcore.gameserver.instancemanager.WalkingManager;
import org.emrgcore.gameserver.instancemanager.ZoneManager;
import org.emrgcore.gameserver.instancemanager.events.EventDropManager;
import org.emrgcore.gameserver.instancemanager.games.LotteryManager;
import org.emrgcore.gameserver.instancemanager.games.MonsterRaceManager;
import org.emrgcore.gameserver.model.AutoSpawnHandler;
import org.emrgcore.gameserver.model.World;
import org.emrgcore.gameserver.model.events.EventDispatcher;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.OnServerStart;
import org.emrgcore.gameserver.model.olympiad.Hero;
import org.emrgcore.gameserver.model.olympiad.Olympiad;
import org.emrgcore.gameserver.model.ranking.ClanPvPRankingManager;
import org.emrgcore.gameserver.model.ranking.OlympiadRankingManager;
import org.emrgcore.gameserver.model.ranking.ClanRankingManager;
import org.emrgcore.gameserver.model.ranking.LevelRankingManager;
import org.emrgcore.gameserver.model.ranking.PKRankingManager;
import org.emrgcore.gameserver.model.ranking.PvPRankingManager;
import org.emrgcore.gameserver.model.sevensigns.SevenSigns;
import org.emrgcore.gameserver.model.sevensigns.SevenSignsFestival;
import org.emrgcore.gameserver.model.vip.VipManager;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.GamePacketHandler;
import org.emrgcore.gameserver.network.NpcStringId;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.scripting.ScriptEngineManager;
import org.emrgcore.gameserver.taskmanager.GameTimeTaskManager;
import org.emrgcore.gameserver.taskmanager.ItemLifeTimeTaskManager;
import org.emrgcore.gameserver.taskmanager.ItemsAutoDestroyTaskManager;
import org.emrgcore.gameserver.taskmanager.TaskManager;
import org.emrgcore.gameserver.taskmanager.VipExpirationTaskManager;
import org.emrgcore.gameserver.ui.Gui;
import org.emrgcore.tools.dashboard.bridge.DashboardProfile;
import org.emrgcore.tools.dashboard.bridge.RuntimeManagementAgent;
import org.emrgcore.tools.dashboard.bridge.RuntimeManagementBean;
import org.emrgcore.gameserver.util.Broadcast;

public class GameServer
{
	private static final Logger LOGGER = Logger.getLogger(GameServer.class.getName());
	
	private final DeadLockDetector _deadDetectThread;
	private static GameServer INSTANCE;
	public static final Calendar dateTimeServerStarted = Calendar.getInstance();
	
	public long getUsedMemoryMB()
	{
		return (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576;
	}
	
	public DeadLockDetector getDeadLockDetectorThread()
	{
		return _deadDetectThread;
	}
	
	public GameServer() throws Exception
	{
		final long serverLoadStart = System.currentTimeMillis();
		
		// Create log folder
		final File logFolder = new File(".", "log");
		logFolder.mkdir();
		
		// Create input stream for log file -- or store file data into memory
		try (InputStream is = new FileInputStream(Config.resolveRuntimeFile("log.cfg")))
		{
			LogManager.getLogManager().readConfiguration(is);
		}
		
		// Initialize config before GUI, scripting, and datapack loaders.
		Config.load(ServerMode.GAME);
		
		// GUI
		final PropertiesParser interfaceConfig = new PropertiesParser(Config.resolveRuntimeFile(Config.INTERFACE_CONFIG_FILE));
		Config.ENABLE_GUI = interfaceConfig.getBoolean("EnableGUI", true);
		if (RuntimeManagementAgent.isManagedProcess())
		{
			System.out.println("GameServer: Running under " + DashboardProfile.MANAGEMENT_LABEL + " management.");
		}
		else if (Config.ENABLE_GUI && !GraphicsEnvironment.isHeadless())
		{
			Config.DARK_THEME = interfaceConfig.getBoolean("DarkTheme", true);
			System.out.println("GameServer: Running in GUI mode.");
			new Gui();
		}
		
		printSection("Database");
		DatabaseFactory.init();
		
		printSection("ThreadPool");
		ThreadPool.init();
		
		// Start game time task manager early
		GameTimeTaskManager.getInstance();
		
		printSection("IdManager");
		IdManager.getInstance();
		
		printSection("Scripting Engine");
		EventDispatcher.getInstance();
		ScriptEngineManager.getInstance();
		
		printSection("Skills");
		SkillConditionHandler.getInstance().executeScript();
		EffectHandler.getInstance().executeScript();
		EnchantSkillGroupsData.getInstance();
		SkillTreeData.getInstance();
		SkillData.getInstance();
		PetSkillData.getInstance();
		
		printSection("World");
		World.getInstance();
		MapRegionManager.getInstance();
		ZoneManager.getInstance();
		GrandBossManager.getInstance().initZones();
		DoorData.getInstance();
		FenceData.getInstance();
		AnnouncementsTable.getInstance();
		GlobalVariablesManager.getInstance();
		
		printSection("Data");
		ActionData.getInstance();
		CategoryData.getInstance();
		DynamicExpRateData.getInstance();
		CustomQuestRateData.getInstance();
		SecondaryAuthData.getInstance();
		CombinationItemsData.getInstance();
		SayuneData.getInstance();
		// ClanRewardData.getInstance();
		DailyMissionHandler.getInstance().executeScript();
		DailyMissionData.getInstance();
		SkillRoutes.getInstance();
		
		printSection("Vote System");
		if (Config.CUSTOM_VOTE_ENABLE)
		{
			VoteSiteData.getInstance();
			IndividualVoteTable.getInstance();
		}
		
		printSection("Items");
		ConditionHandler.getInstance().executeScript();
		ItemData.getInstance();
		EnchantItemGroupsData.getInstance();
		EnchantItemData.getInstance();
		EnchantItemOptionsData.getInstance();
		ElementalAttributeData.getInstance();
		ItemCrystallizationData.getInstance();
		OptionData.getInstance();
		VariationData.getInstance();
		EnchantItemHPBonusData.getInstance();
		BuyListData.getInstance();
		MultisellData.getInstance();
		RecipeData.getInstance();
		ArmorSetData.getInstance();
		FishData.getInstance();
		FishingMonstersData.getInstance();
		FishingRodsData.getInstance();
		HennaData.getInstance();
		PrimeShopData.getInstance();
		PcCafePointsManager.getInstance();
		AppearanceItemData.getInstance();
		ItemCommissionManager.getInstance();
		// LuckyGameData.getInstance();
		AttendanceRewardData.getInstance();
		VipData.getInstance();
		ItemLifeTimeTaskManager.getInstance();
		
		printSection("Characters");
		ClassListData.getInstance();
		InitialEquipmentData.getInstance();
		InitialShortcutData.getInstance();
		ExperienceData.getInstance();
		PlayerXpPercentLostData.getInstance();
		KarmaData.getInstance();
		HitConditionBonusData.getInstance();
		PlayerTemplateData.getInstance();
		CharInfoTable.getInstance();
		PartyMatchingHistoryTable.getInstance();
		AdminData.getInstance();
		PetDataTable.getInstance();
		CubicData.getInstance();
		CharSummonTable.getInstance().init();
		CaptchaManager.getInstance();
		BeautyShopData.getInstance();
		MentorManager.getInstance();
		VipManager.getInstance();
		
		if (Config.PREMIUM_SYSTEM_ENABLED)
		{
			LOGGER.info("PremiumManager: Premium system is enabled.");
			PremiumManager.getInstance();
		}
		
		if (Config.ALT_FISH_CHAMPIONSHIP_ENABLED)
		{
			FishingChampionshipManager.getInstance();
		}
		
		printSection("Clans");
		ClanTable.getInstance();
		ResidenceFunctionsData.getInstance();
		ClanHallData.getInstance();
		ClanHallAuctionManager.getInstance();
		// ClanEntryManager.getInstance();
		
		printSection("Geodata");
		GeoEngine.getInstance();
		
		printSection("NPCs");
		NpcData.getInstance();
		AutoSpawnHandler.loadMammonGiranSpawnXml();
		LevelUpCrystalData.getInstance();
		FakePlayerData.getInstance();
		FakePlayerChatManager.getInstance();
		SpawnData.getInstance();
		WalkingManager.getInstance();
		StaticObjectData.getInstance();
		ItemAuctionManager.getInstance();
		CastleManager.getInstance().loadInstances();
		SchemeBufferTable.getInstance();
		
		EventDropManager.getInstance();
		
		printSection("Instance");
		InstanceManager.getInstance();
		VipExpirationTaskManager.start();
		
		printSection("Olympiad");
		Olympiad.getInstance();
		Hero.getInstance();
		
		// Call to load caches
		printSection("Cache");
		HtmCache.getInstance();
		CrestTable.getInstance();
		TeleporterData.getInstance();
		MatchingRoomManager.getInstance();
		PetitionManager.getInstance();
		CursedWeaponsManager.getInstance();
		TransformData.getInstance();
		BotReportTable.getInstance();
		if (Config.SELLBUFF_ENABLED)
		{
			SellBuffsManager.getInstance();
		}
		if (Config.MULTILANG_ENABLE)
		{
			SystemMessageId.loadLocalisations();
			NpcStringId.loadLocalisations();
			SendMessageLocalisationData.getInstance();
			NpcNameLocalisationData.getInstance();
		}
		
		printSection("Scripts");
		QuestManager.getInstance();
		BoatManager.getInstance();
		ShuttleData.getInstance();
		
		try
		{
			LOGGER.info(getClass().getSimpleName() + ": Loading server scripts:");
			ScriptEngineManager.getInstance().executeScript(ScriptEngineManager.getMasterHandlerFile());
			ScriptEngineManager.getInstance().executeScriptList();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Failed to execute script list!", e);
		}
		
		SpawnData.getInstance().init();
		DimensionalRiftManager.getInstance();
		DBSpawnManager.getInstance();
		
		printSection("Siege");
		SiegeManager.getInstance().getSieges();
		CastleManager.getInstance().activateInstances();
		// No fortresses
		// FortManager.getInstance().loadInstances();
		// FortManager.getInstance().activateInstances();
		// FortSiegeManager.getInstance();
		SiegeScheduleData.getInstance();
		CastleManorManager.getInstance();
		SiegeGuardManager.getInstance();
		QuestManager.getInstance().report();
		if (Config.SAVE_DROPPED_ITEM)
		{
			ItemsOnGroundManager.getInstance();
		}
		if ((Config.AUTODESTROY_ITEM_AFTER > 0) || (Config.HERB_AUTO_DESTROY_TIME > 0))
		{
			ItemsAutoDestroyTaskManager.getInstance();
		}
		MonsterRaceManager.getInstance();
		LotteryManager.getInstance();
		TaskManager.getInstance();
		DailyResetManager.getInstance();
		AntiFeedManager.getInstance().registerEvent(AntiFeedManager.GAME_ID);
		SevenSigns.getInstance().spawnSevenSignsNPC();
		SevenSignsFestival.getInstance();
		AutoSpawnHandler.getInstance();
		LOGGER.info("AutoSpawnHandler: Loaded " + AutoSpawnHandler.getInstance().size() + " handlers in total.");
		if (Config.ENABLE_OFFLINE_PLAY_COMMAND)
		{
			AntiFeedManager.getInstance().registerEvent(AntiFeedManager.OFFLINE_PLAY);
		}
		if (Config.ALLOW_MAIL)
		{
			MailManager.getInstance();
		}
		if (Config.CUSTOM_MAIL_MANAGER_ENABLED)
		{
			CustomMailManager.getInstance();
		}
		if (EventDispatcher.getInstance().hasListener(EventType.ON_SERVER_START))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnServerStart());
		}
		PunishmentManager.getInstance();
		
		Runtime.getRuntime().addShutdownHook(Shutdown.getInstance());
		LOGGER.info("IdManager: Free ObjectID's remaining: " + IdManager.getInstance().size());
		
		if ((Config.OFFLINE_TRADE_ENABLE || Config.OFFLINE_CRAFT_ENABLE) && Config.RESTORE_OFFLINERS)
		{
			OfflineTraderTable.getInstance().restoreOfflineTraders();
		}
		if (Config.SERVER_RESTART_SCHEDULE_ENABLED)
		{
			ServerRestartManager.getInstance();
		}
		if (Config.PRECAUTIONARY_RESTART_ENABLED)
		{
			PrecautionaryRestartManager.getInstance();
		}
		if (Config.DEADLOCK_DETECTOR)
		{
			_deadDetectThread = new DeadLockDetector(Duration.ofSeconds(Config.DEADLOCK_CHECK_INTERVAL), () ->
			{
				if (Config.RESTART_ON_DEADLOCK)
				{
					Broadcast.toAllOnlinePlayers("Server has stability issues - restarting now.");
					Shutdown.getInstance().startShutdown(null, 60, true);
				}
			});
			_deadDetectThread.setDaemon(true);
			_deadDetectThread.start();
		}
		else
		{
			_deadDetectThread = null;
		}
		
		// L2 Emerge Manager XML
		ManagerTeleportsData.getInstance();
		if (Config.ENABLE_PVP_RANKING)
			PvPRankingManager.getInstance().load();
		if (Config.ENABLE_PK_RANKING)
			PKRankingManager.getInstance().load();
		if (Config.ENABLE_LEVEL_RANKING)
			LevelRankingManager.getInstance().load();
		if (Config.ENABLE_CLAN_RANKING)
			ClanRankingManager.getInstance().load();
		if (Config.ENABLE_CLAN_PVP_RANKING)
			ClanPvPRankingManager.getInstance().load();
		if (Config.ENABLE_OLYMPIAD_RANKING)
			OlympiadRankingManager.getInstance().load();

		System.gc();
		final long totalMem = Runtime.getRuntime().maxMemory() / 1048576;
		LOGGER.info(getClass().getSimpleName() + ": Started, using " + getUsedMemoryMB() + " of " + totalMem + " MB total memory.");
		LOGGER.info(getClass().getSimpleName() + ": Maximum number of connected players is " + Config.MAXIMUM_ONLINE_USERS + ".");
		LOGGER.info(getClass().getSimpleName() + ": Server loaded in " + ((System.currentTimeMillis() - serverLoadStart) / 1000) + " seconds.");
		
		final ConnectionHandler<GameClient> connectionHandler = new ConnectionBuilder<>(new InetSocketAddress(Config.PORT_GAME), GameClient::new, new GamePacketHandler(), ThreadPool::execute).build();
		connectionHandler.start();
		
		LoginServerThread.getInstance().start();
		
		RuntimeManagementAgent.publish(new RuntimeManagementBean("GameServer", () -> LoginServerThread.getInstance().getServerName(), () -> World.getInstance().getPlayers().size(), () -> Config.MAXIMUM_ONLINE_USERS, () -> -1, () -> -1, seconds -> Shutdown.getInstance().startShutdown(null, seconds, false), seconds -> Shutdown.getInstance().startShutdown(null, seconds, true), () ->
		{
			Shutdown.getInstance().abort(null);
			return true;
		}), LOGGER);
		
		Toolkit.getDefaultToolkit().beep();
	}
	
	public long getStartedTime()
	{
		return ManagementFactory.getRuntimeMXBean().getStartTime();
	}
	
	public String getUptime()
	{
		final long uptime = ManagementFactory.getRuntimeMXBean().getUptime() / 1000;
		final long hours = uptime / 3600;
		final long mins = (uptime - (hours * 3600)) / 60;
		final long secs = ((uptime - (hours * 3600)) - (mins * 60));
		if (hours > 0)
		{
			return hours + "hrs " + mins + "mins " + secs + "secs";
		}
		return mins + "mins " + secs + "secs";
	}
	
	public static void main(String[] args) throws Exception
	{
		INSTANCE = new GameServer();
	}
	
	private void printSection(String section)
	{
		String s = "=[ " + section + " ]";
		while (s.length() < 61)
		{
			s = "-" + s;
		}
		LOGGER.info(s);
	}
	
	public static GameServer getInstance()
	{
		return INSTANCE;
	}
}
