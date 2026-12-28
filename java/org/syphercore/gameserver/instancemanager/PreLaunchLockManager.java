package org.syphercore.gameserver.instancemanager;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.StringTokenizer;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.commons.util.PropertiesParser;
import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.handler.AdminCommandHandler;
import org.syphercore.gameserver.handler.IAdminCommandHandler;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.skill.AbnormalVisualEffect;
import org.syphercore.gameserver.network.serverpackets.ExShowScreenMessage;
import org.syphercore.gameserver.util.Broadcast;
import org.syphercore.gameserver.util.BuilderUtil;

/**
 * Pre-launch lock: paralyzes non-GM players until launch time.
 */
public class PreLaunchLockManager implements IAdminCommandHandler
{
	private static final Logger LOGGER = Logger.getLogger(PreLaunchLockManager.class.getName());
	private static final String CONFIG_FILE = "./config/Custom/PreLaunchLock.ini";
	private static final String SERVER_NAME = "Eclipse x10";
	private static final String LAUNCH_MESSAGE = SERVER_NAME + " is now LIVE. The gates of Aden are open.";
	private static final String TEST_LIVE_HUD_MESSAGE = SERVER_NAME + " is now LIVE!";
	private static final int HUD_DISPLAY_TIME = 10000;
	private static final DateTimeFormatter LAUNCH_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_prelaunch_status",
		"admin_prelaunch_lock",
		"admin_prelaunch_unlock",
		"admin_prelaunch_countdown",
		"admin_prelaunch_test",
	};
	
	private boolean _enabled;
	private long _launchTimeMillis;
	private int _hudIntervalSeconds = 30;
	private int _systemIntervalSeconds = 60;
	private String _launchTimeDisplay = "not configured";
	private final Set<Integer> _lockedPlayerIds = ConcurrentHashMap.newKeySet();
	
	private volatile boolean _initialized;
	private volatile boolean _manuallyReleased;
	private volatile boolean _manuallyLocked;
	private volatile ScheduledFuture<?> _releaseTask;
	private volatile ScheduledFuture<?> _hudCountdownTask;
	private volatile ScheduledFuture<?> _systemCountdownTask;
	private volatile boolean _testMode;
	private volatile long _testEndTimeMillis;
	private volatile ScheduledFuture<?> _testReleaseTask;
	private volatile ScheduledFuture<?> _testSecondsTask;
	
	public void onPlayerEnterWorld(Player player)
	{
		init();
		if (player == null)
		{
			return;
		}
		if (shouldLock(player))
		{
			applyLock(player);
		}
		else
		{
			releaseLock(player);
		}
	}
	
	@Override
	public boolean useAdminCommand(String command, Player activeChar)
	{
		init();
		if (command.equals("admin_prelaunch_status"))
		{
			BuilderUtil.sendSysMessage(activeChar, "Pre-Launch Lock: " + (isActive() ? "Active" : "Inactive"));
			BuilderUtil.sendSysMessage(activeChar, "Mode: " + (_testMode ? "Test" : "Normal"));
			BuilderUtil.sendSysMessage(activeChar, "Launch Time: " + _launchTimeDisplay);
			if (_testMode)
			{
				BuilderUtil.sendSysMessage(activeChar, "Test Remaining: " + getRemainingTimeDisplay());
				BuilderUtil.sendSysMessage(activeChar, "Real Remaining: " + getRealRemainingTimeDisplay());
			}
			else
			{
				BuilderUtil.sendSysMessage(activeChar, "Remaining: " + getRemainingTimeDisplay());
			}
			BuilderUtil.sendSysMessage(activeChar, "Locked Players: " + getLockedPlayerCount());
		}
		else if (command.equals("admin_prelaunch_lock"))
		{
			_manuallyReleased = false;
			_manuallyLocked = true;
			LOGGER.info("PreLaunchLock: Manually enabled by " + activeChar.getName());
			for (Player player : World.getInstance().getPlayers())
			{
				applyLock(player);
			}
			ensureCountdownSchedulers();
			ensureReleaseScheduler();
			BuilderUtil.sendSysMessage(activeChar, "Pre-Launch Lock enabled.");
		}
		else if (command.equals("admin_prelaunch_unlock"))
		{
			cancelTestMode();
			_manuallyLocked = false;
			_manuallyReleased = true;
			LOGGER.info("PreLaunchLock: Manually released by " + activeChar.getName());
			releaseAll(LAUNCH_MESSAGE);
			BuilderUtil.sendSysMessage(activeChar, "Pre-Launch Lock disabled.");
		}
		else if (command.startsWith("admin_prelaunch_test"))
		{
			final StringTokenizer st = new StringTokenizer(command);
			st.nextToken();
			if (!st.hasMoreTokens())
			{
				BuilderUtil.sendSysMessage(activeChar, "Usage: //prelaunch_test <minutes>");
				return true;
			}
			try
			{
				final int minutes = Integer.parseInt(st.nextToken());
				if (minutes <= 0)
				{
					BuilderUtil.sendSysMessage(activeChar, "Minutes must be greater than 0.");
					return true;
				}
				startTestCountdown(minutes, activeChar);
			}
			catch (NumberFormatException e)
			{
				BuilderUtil.sendSysMessage(activeChar, "Usage: //prelaunch_test <minutes>");
			}
		}
		else if (command.equals("admin_prelaunch_countdown"))
		{
			LOGGER.info("PreLaunchLock: Countdown triggered by " + activeChar.getName());
			sendHudCountdownToAll();
			sendSystemCountdownToAll();
			BuilderUtil.sendSysMessage(activeChar, "Countdown sent to frozen players.");
		}
		return true;
	}
	
	@Override
	public String[] getAdminCommandList()
	{
		return ADMIN_COMMANDS;
	}
	
	private synchronized void init()
	{
		if (_initialized)
		{
			return;
		}
		
		loadConfig();
		AdminCommandHandler.getInstance().registerHandler(this);
		
		if (isActive())
		{
			LOGGER.info("PreLaunchLock: Active");
			LOGGER.info("Launch Time: " + _launchTimeDisplay);
			ensureReleaseScheduler();
			ensureCountdownSchedulers();
		}
		else if (_enabled)
		{
			LOGGER.info("PreLaunchLock: Inactive (launch time has already passed)");
			LOGGER.info("Launch Time: " + _launchTimeDisplay);
		}
		else
		{
			LOGGER.info("PreLaunchLock: Disabled");
		}
		
		_initialized = true;
	}
	
	private void loadConfig()
	{
		final PropertiesParser config = new PropertiesParser(CONFIG_FILE);
		_enabled = config.getBoolean("EnablePreLaunchLock", false);
		_hudIntervalSeconds = config.getInt("PreLaunchMessageInterval", 30);
		_systemIntervalSeconds = config.getInt("PreLaunchSystemMessageInterval", 60);
		_launchTimeMillis = 0;
		
		if (!_enabled)
		{
			return;
		}
		
		try
		{
			final String endTime = config.getString("PreLaunchEndTime", "2026-06-07 18:00");
			final String timeZone = config.getString("PreLaunchTimeZone", "Europe/Rome");
			final ZoneId zoneId = ZoneId.of(timeZone);
			final LocalDateTime localDateTime = LocalDateTime.parse(endTime.trim(), LAUNCH_TIME_FORMAT);
			_launchTimeMillis = localDateTime.atZone(zoneId).toInstant().toEpochMilli();
			_launchTimeDisplay = endTime + " " + timeZone;
		}
		catch (Exception e)
		{
			LOGGER.warning("PreLaunchLock: Invalid config - " + e.getMessage());
			_enabled = false;
		}
	}
	
	private boolean isActive()
	{
		if (!_enabled || (_launchTimeMillis <= 0))
		{
			return false;
		}
		if (_manuallyReleased)
		{
			return false;
		}
		if (_manuallyLocked)
		{
			return true;
		}
		return System.currentTimeMillis() < _launchTimeMillis;
	}
	
	private boolean shouldLock(Player player)
	{
		return (player != null) && !player.isGM() && isActive();
	}
	
	private void applyLock(Player player)
	{
		if (!shouldLock(player))
		{
			return;
		}
		
		player.abortAttack();
		player.abortCast();
		player.stopMove(null);
		player.getAI().setIntention(CtrlIntention.AI_INTENTION_IDLE);
		player.setBlockActions(true);
		player.startParalyze();
		player.getEffectList().startAbnormalVisualEffect(AbnormalVisualEffect.PARALYZE);
		player.broadcastInfo();
		_lockedPlayerIds.add(player.getObjectId());
		sendCountdownToPlayer(player, true, true);
	}
	
	private void releaseLock(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		if (_lockedPlayerIds.remove(player.getObjectId()) || player.hasBlockActions())
		{
			player.getEffectList().stopAbnormalVisualEffect(AbnormalVisualEffect.PARALYZE);
			player.setBlockActions(false);
			player.broadcastInfo();
		}
	}
	
	private void releaseAll(String broadcastMessage)
	{
		cancelTasks();
		for (Player player : World.getInstance().getPlayers())
		{
			releaseLock(player);
		}
		_lockedPlayerIds.clear();
		LOGGER.info("PreLaunchLock: Released");
		LOGGER.info("Server is now LIVE");
		if (broadcastMessage != null)
		{
			Broadcast.toAllOnlinePlayers(broadcastMessage);
			Broadcast.toAllOnlinePlayersOnScreen(broadcastMessage);
		}
	}
	
	private void sendCountdownToPlayer(Player player, boolean hud, boolean system)
	{
		if ((player == null) || !_lockedPlayerIds.contains(player.getObjectId()))
		{
			return;
		}
		
		final long remainingMillis = getRemainingMillis();
		if (remainingMillis <= 0)
		{
			return;
		}
		
		if (hud)
		{
			sendHudToPlayer(player, remainingMillis);
		}
		
		if (system)
		{
			player.sendMessage(buildSystemMessage(remainingMillis));
		}
	}
	
	private void sendHudToPlayer(Player player, long remainingMillis)
	{
		player.sendPacket(new ExShowScreenMessage(buildHudLine1(remainingMillis), ExShowScreenMessage.TOP_CENTER, HUD_DISPLAY_TIME, 0, true, false));
	}
	
	private void sendHudCountdownToAll()
	{
		for (Player player : World.getInstance().getPlayers())
		{
			sendCountdownToPlayer(player, true, false);
		}
	}
	
	private void sendSystemCountdownToAll()
	{
		for (Player player : World.getInstance().getPlayers())
		{
			sendCountdownToPlayer(player, false, true);
		}
	}
	
	private void sendTestCountdownToLocked(boolean hud, boolean system)
	{
		for (int objectId : _lockedPlayerIds.toArray(new Integer[0]))
		{
			final Player player = World.getInstance().getPlayer(objectId);
			sendCountdownToPlayer(player, hud, system);
		}
	}
	
	private void startTestCountdown(int minutes, Player executor)
	{
		if (_testMode)
		{
			BuilderUtil.sendSysMessage(executor, "A test countdown is already running.");
			return;
		}
		if (_lockedPlayerIds.isEmpty())
		{
			BuilderUtil.sendSysMessage(executor, "No locked players online to test.");
			return;
		}
		
		final long durationMillis = minutes * 60000L;
		_testEndTimeMillis = System.currentTimeMillis() + durationMillis;
		_testMode = true;
		LOGGER.info("PreLaunchLock: Test countdown started by " + executor.getName() + " (" + minutes + " minute(s))");
		
		sendTestCountdownToLocked(true, true);
		
		_testReleaseTask = ThreadPool.schedule(this::completeTestCountdown, durationMillis);
		if (durationMillis <= 60000)
		{
			scheduleTestSecondCountdown();
		}
		else
		{
			ThreadPool.schedule(this::scheduleTestSecondCountdown, durationMillis - 60000);
		}
		
		BuilderUtil.sendSysMessage(executor, "Test countdown started for " + minutes + " minute(s).");
	}
	
	private void completeTestCountdown()
	{
		if (!_testMode)
		{
			return;
		}
		
		_testMode = false;
		cancelTestTasks();
		
		for (int objectId : _lockedPlayerIds.toArray(new Integer[0]))
		{
			final Player player = World.getInstance().getPlayer(objectId);
			if (player != null)
			{
				releaseLock(player);
				player.sendPacket(new ExShowScreenMessage(TEST_LIVE_HUD_MESSAGE, ExShowScreenMessage.TOP_CENTER, HUD_DISPLAY_TIME, 0, true, false));
			}
		}
		_lockedPlayerIds.clear();
		
		Broadcast.toAllOnlinePlayers(LAUNCH_MESSAGE);
		LOGGER.info("PreLaunchLock: Test countdown completed");
	}
	
	private void scheduleTestSecondCountdown()
	{
		if (!_testMode)
		{
			return;
		}
		
		cancelTestSecondsTask();
		_testSecondsTask = ThreadPool.scheduleAtFixedRate(() ->
		{
			if (!_testMode)
			{
				cancelTestSecondsTask();
				return;
			}
			
			final long remainingMillis = getRemainingMillis();
			if (remainingMillis <= 0)
			{
				cancelTestSecondsTask();
				return;
			}
			
			if (remainingMillis < 60000)
			{
				sendTestCountdownToLocked(true, false);
			}
		}, 1000, 1000);
	}
	
	private void cancelTestMode()
	{
		if (!_testMode)
		{
			return;
		}
		
		_testMode = false;
		cancelTestTasks();
	}
	
	private void cancelTestTasks()
	{
		if (_testReleaseTask != null)
		{
			_testReleaseTask.cancel(false);
			_testReleaseTask = null;
		}
		cancelTestSecondsTask();
	}
	
	private void cancelTestSecondsTask()
	{
		if (_testSecondsTask != null)
		{
			_testSecondsTask.cancel(false);
			_testSecondsTask = null;
		}
	}
	
	private int getLockedPlayerCount()
	{
		int count = 0;
		for (int objectId : _lockedPlayerIds)
		{
			if (World.getInstance().getPlayer(objectId) != null)
			{
				count++;
			}
		}
		return count;
	}
	
	private long getRemainingMillis()
	{
		if (_testMode)
		{
			return Math.max(0, _testEndTimeMillis - System.currentTimeMillis());
		}
		return getRealRemainingMillis();
	}
	
	private long getRealRemainingMillis()
	{
		if (!_enabled || (_launchTimeMillis <= 0))
		{
			return 0;
		}
		return Math.max(0, _launchTimeMillis - System.currentTimeMillis());
	}
	
	private String getRemainingTimeDisplay()
	{
		return formatDuration(getRemainingMillis());
	}
	
	private String getRealRemainingTimeDisplay()
	{
		return formatDuration(getRealRemainingMillis());
	}
	
	private String formatDuration(long remainingMillis)
	{
		if (remainingMillis <= 0)
		{
			return "0 seconds";
		}
		
		final long totalSeconds = TimeUnit.MILLISECONDS.toSeconds(remainingMillis);
		final long hours = totalSeconds / 3600;
		final long minutes = (totalSeconds % 3600) / 60;
		final long seconds = totalSeconds % 60;
		
		if (hours > 0)
		{
			return hours + "h " + minutes + "m " + seconds + "s";
		}
		if (minutes > 0)
		{
			return minutes + "m " + seconds + "s";
		}
		return seconds + "s";
	}
	
	private void ensureReleaseScheduler()
	{
		if (_releaseTask != null)
		{
			return;
		}
		
		final long delay = getRealRemainingMillis();
		if (delay <= 0)
		{
			return;
		}
		
		_releaseTask = ThreadPool.schedule(() ->
		{
			_releaseTask = null;
			if (isActive() && !_manuallyReleased)
			{
				_manuallyLocked = false;
				releaseAll(LAUNCH_MESSAGE);
			}
		}, delay);
	}
	
	private void ensureCountdownSchedulers()
	{
		final long hudIntervalMillis = _hudIntervalSeconds * 1000L;
		final long systemIntervalMillis = _systemIntervalSeconds * 1000L;
		
		if (_hudCountdownTask == null)
		{
			_hudCountdownTask = ThreadPool.scheduleAtFixedRate(() ->
			{
				if (!isActive())
				{
					cancelCountdown();
					return;
				}
				sendHudCountdownToAll();
			}, hudIntervalMillis, hudIntervalMillis);
		}
		
		if (_systemCountdownTask == null)
		{
			_systemCountdownTask = ThreadPool.scheduleAtFixedRate(() ->
			{
				if (!isActive())
				{
					cancelCountdown();
					return;
				}
				sendSystemCountdownToAll();
			}, systemIntervalMillis, systemIntervalMillis);
		}
	}
	
	private String buildHudLine1(long remainingMillis)
	{
		final long remainingSeconds = TimeUnit.MILLISECONDS.toSeconds(remainingMillis);
		if (remainingSeconds < 60)
		{
			return SERVER_NAME + " Grand Opening begins in " + remainingSeconds + " second" + (remainingSeconds == 1 ? "" : "s");
		}
		final long minutes = (remainingSeconds + 59) / 60;
		return SERVER_NAME + " Grand Opening begins in " + minutes + " minute" + (minutes == 1 ? "" : "s");
	}
	
	private String buildSystemMessage(long remainingMillis)
	{
		final long remainingSeconds = TimeUnit.MILLISECONDS.toSeconds(remainingMillis);
		if (remainingSeconds < 60)
		{
			return SERVER_NAME + " Grand Opening begins in " + remainingSeconds + " second" + (remainingSeconds == 1 ? "" : "s") + ". Please wait for the official launch.";
		}
		final long minutes = (remainingSeconds + 59) / 60;
		return SERVER_NAME + " Grand Opening begins in " + minutes + " minute" + (minutes == 1 ? "" : "s") + ". Please wait for the official launch.";
	}
	
	private void cancelTasks()
	{
		cancelTestMode();
		cancelCountdown();
		if (_releaseTask != null)
		{
			_releaseTask.cancel(false);
			_releaseTask = null;
		}
	}
	
	private void cancelCountdown()
	{
		if (_hudCountdownTask != null)
		{
			_hudCountdownTask.cancel(false);
			_hudCountdownTask = null;
		}
		if (_systemCountdownTask != null)
		{
			_systemCountdownTask.cancel(false);
			_systemCountdownTask = null;
		}
	}
	
	public static PreLaunchLockManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		private static final PreLaunchLockManager INSTANCE = new PreLaunchLockManager();
	}
}
