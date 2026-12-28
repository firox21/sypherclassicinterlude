package handlers.admincommandhandlers;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.xml.NpcData;
import org.syphercore.gameserver.handler.IAdminCommandHandler;
import org.syphercore.gameserver.instancemanager.GrandBossManager;
import org.syphercore.gameserver.instancemanager.QuestManager;
import org.syphercore.gameserver.instancemanager.ZoneManager;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.GrandBoss;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.zone.type.BossZone;
import org.syphercore.gameserver.model.zone.type.NoRestartZone;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;
import org.syphercore.gameserver.util.GMAudit;

public class AdminGrandBoss implements IAdminCommandHandler
{
	private static final Logger LOGGER = Logger.getLogger(AdminGrandBoss.class.getName());
	
	private static final Set<Integer> LEGACY_ANTHARAS_IDS = Set.of(29019, 29066, 29067);
	
	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
	
	private static final String HTML_DIR = "data/html/admin/grandboss/";
	
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_grandboss",
		"admin_grandboss_skip",
		"admin_grandboss_respawn",
		"admin_grandboss_minions",
		"admin_grandboss_abort",
	};
	
	private enum Action
	{
		SET_DEAD_1D("Set Dead (1 day)"),
		SET_DEAD_3D("Set Dead (3 days)"),
		SET_DEAD_7D("Set Dead (7 days)"),
		SET_ALIVE("Set Alive / Respawn Now"),
		RESET_RESPAWN("Reset Respawn Timer"),
		SPAWN_RESPAWN("Spawn / Respawn Boss"),
		DELETE_SPAWN("Delete Active Spawn"),
		ABORT_FIGHT("Abort Active Fight"),
		DESPAWN_MINIONS("Despawn Minions"),
		SKIP_WAITING("Skip Waiting Time");
		
		private final String label;
		
		Action(String label)
		{
			this.label = label;
		}
		
		String label()
		{
			return label;
		}
		
		static Action fromToken(String token)
		{
			return Action.valueOf(token.toUpperCase(Locale.ENGLISH));
		}
		
		boolean isLoggable()
		{
			return true;
		}
	}
	
	private record BossCapabilities(boolean adminHooks, boolean abortFight, int abortMinStatus, String abortEvent, String abortNote, boolean skipWaiting, int skipWaitingStatus, boolean despawnMinions, int despawnMinionsStatus)
	{
		static BossCapabilities simpleHooks()
		{
			return new BossCapabilities(true, false, 2, null, null, false, 1, false, 2);
		}
		
		static BossCapabilities antharas()
		{
			return new BossCapabilities(true, true, 2, "ABORT_FIGHT", null, true, 1, true, 2);
		}
		
		static BossCapabilities baium()
		{
			return new BossCapabilities(true, true, 2, "ABORT_FIGHT", null, false, 1, true, 2);
		}
		
		static BossCapabilities valakas()
		{
			return new BossCapabilities(true, true, 1, "ADMIN_ABORT_FIGHT", null, false, 1, false, 2);
		}
		
		static BossCapabilities frintezza()
		{
			return new BossCapabilities(true, true, 1, "ADMIN_ABORT_FIGHT", "Resets status and ousts players. Full instance script state is not fully torn down.", false, 1, false, 2);
		}
		
		static BossCapabilities dbOnly()
		{
			return new BossCapabilities(false, false, 2, null, null, false, 1, false, 2);
		}
	}
	
	private record BossMeta(String questName, int aliveStatus, int deadStatus, boolean multiState, int zoneId, Location entryTeleport, BossCapabilities capabilities)
	{
	}
	
	private static final BossMeta META_ANTHARAS = new BossMeta("Antharas", 0, 3, true, 70050, new Location(154525, 121152, -3809), BossCapabilities.antharas());
	private static final BossMeta META_VALAKAS = new BossMeta("Valakas", 0, 3, true, 12010, new Location(203940, -111840, 66), BossCapabilities.valakas());
	private static final BossMeta META_BAIUM = new BossMeta("Baium", 0, 3, true, 70051, new Location(115996, 11243, 10080), BossCapabilities.baium());
	private static final BossMeta META_FRINTEZZA = new BossMeta("Frintezza", 0, 3, true, 12011, new Location(172600, -86600, -7200), BossCapabilities.frintezza());
	private static final BossMeta META_QUEEN = new BossMeta("QueenAnt", 0, 1, false, 12012, null, BossCapabilities.simpleHooks());
	private static final BossMeta META_CORE = new BossMeta("Core", 0, 1, false, 0, null, BossCapabilities.simpleHooks());
	private static final BossMeta META_ORFEN = new BossMeta("Orfen", 0, 1, false, 0, null, BossCapabilities.simpleHooks());
	private static final BossMeta META_ZAKEN = new BossMeta("Zaken", 0, 1, false, 12016, new Location(58095, 209928, -2464), BossCapabilities.simpleHooks());
	
	@Override
	public boolean useAdminCommand(String command, Player activeChar)
	{
		if (!activeChar.isGM())
		{
			return false;
		}
		
		final StringTokenizer st = new StringTokenizer(command, " ");
		final String actualCommand = st.nextToken();
		
		switch (actualCommand.toLowerCase(Locale.ENGLISH))
		{
			case "admin_grandboss":
			{
				if (!st.hasMoreTokens())
				{
					sendMainList(activeChar);
					return true;
				}
				
				final String sub = st.nextToken().toLowerCase(Locale.ENGLISH);
				switch (sub)
				{
					case "view":
					{
						if (st.hasMoreTokens())
						{
							sendDetailPage(activeChar, parseBossId(st.nextToken(), activeChar));
						}
						break;
					}
					case "confirm":
					{
						if (st.countTokens() >= 2)
						{
							sendConfirmPage(activeChar, Action.fromToken(st.nextToken()), parseBossId(st.nextToken(), activeChar));
						}
						break;
					}
					case "act":
					{
						if (st.countTokens() >= 2)
						{
							executeAction(activeChar, Action.fromToken(st.nextToken()), parseBossId(st.nextToken(), activeChar));
						}
						break;
					}
					case "teleport":
					{
						if (st.countTokens() >= 2)
						{
							teleport(activeChar, st.nextToken(), parseBossId(st.nextToken(), activeChar));
						}
						break;
					}
					default:
					{
						try
						{
							sendDetailPage(activeChar, Integer.parseInt(sub));
						}
						catch (NumberFormatException e)
						{
							activeChar.sendMessage("Unknown grandboss command.");
						}
					}
				}
				break;
			}
			case "admin_grandboss_skip":
			{
				if (st.hasMoreTokens())
				{
					executeAction(activeChar, Action.SKIP_WAITING, parseBossId(st.nextToken(), activeChar));
				}
				break;
			}
			case "admin_grandboss_respawn":
			{
				if (st.hasMoreTokens())
				{
					executeAction(activeChar, Action.SPAWN_RESPAWN, parseBossId(st.nextToken(), activeChar));
				}
				break;
			}
			case "admin_grandboss_minions":
			{
				if (st.hasMoreTokens())
				{
					executeAction(activeChar, Action.DESPAWN_MINIONS, parseBossId(st.nextToken(), activeChar));
				}
				break;
			}
			case "admin_grandboss_abort":
			{
				if (st.hasMoreTokens())
				{
					executeAction(activeChar, Action.ABORT_FIGHT, parseBossId(st.nextToken(), activeChar));
				}
				break;
			}
		}
		return true;
	}
	
	private static int parseBossId(String token, Player activeChar)
	{
		try
		{
			final int bossId = Integer.parseInt(token);
			if (!isTrackedBoss(bossId))
			{
				activeChar.sendMessage("Boss ID " + bossId + " is not a tracked Grand Boss.");
				return -1;
			}
			return bossId;
		}
		catch (NumberFormatException e)
		{
			activeChar.sendMessage("Invalid boss ID: " + token);
			return -1;
		}
	}
	
	private static boolean isTrackedBoss(int bossId)
	{
		return !LEGACY_ANTHARAS_IDS.contains(bossId) && GrandBossManager.getInstance().getStatSet(bossId) != null;
	}
	
	private static BossMeta resolveMeta(int bossId)
	{
		return switch (bossId)
		{
			case 29068 -> META_ANTHARAS;
			case 29028 -> META_VALAKAS;
			case 29020 -> META_BAIUM;
			case 29045 -> META_FRINTEZZA;
			case 29001 -> META_QUEEN;
			case 29006 -> META_CORE;
			case 29014 -> META_ORFEN;
			case 29022 -> META_ZAKEN;
			default -> buildFallbackMeta(bossId);
		};
	}
	
	private static BossMeta buildFallbackMeta(int bossId)
	{
		final NpcTemplate template = NpcData.getInstance().getTemplate(bossId);
		final String questName = template != null ? template.getName().replace(" ", "") : null;
		return new BossMeta(questName, 0, 1, false, 0, null, BossCapabilities.dbOnly());
	}
	
	private void sendMainList(Player activeChar)
	{
		sendHtml(activeChar, HtmCache.getInstance().getHtm(activeChar, HTML_DIR + "grandboss.htm"));
	}
	
	private void sendDetailPage(Player activeChar, int bossId)
	{
		if (bossId < 0)
		{
			return;
		}
		
		final NpcTemplate template = NpcData.getInstance().getTemplate(bossId);
		final StatSet info = GrandBossManager.getInstance().getStatSet(bossId);
		final BossMeta meta = resolveMeta(bossId);
		final int status = GrandBossManager.getInstance().getStatus(bossId);
		final GrandBoss liveBoss = GrandBossManager.getInstance().getBoss(bossId);
		
		String html = HtmCache.getInstance().getHtm(activeChar, HTML_DIR + "grandboss_detail.htm");
		html = html.replace("%boss_name%", formatBossDisplayName(bossId, template));
		html = html.replace("%boss_id%", String.valueOf(bossId));
		html = html.replace("%status%", formatStatusText(meta, status));
		html = html.replace("%status_color%", formatStatusColor(meta, status));
		html = html.replace("%respawn%", formatRespawnDisplay(bossId, meta, status, info));
		html = html.replace("%hp%", formatHpDetail(bossId, liveBoss, info, template));
		html = html.replace("%players%", String.valueOf(getPlayersInside(bossId, meta)));
		html = html.replace("%actions%", buildDetailActions(bossId, meta, status));
		html = html.replace("%notes%", buildBossNotes(meta));
		sendHtml(activeChar, html);
	}
	
	private void sendConfirmPage(Player activeChar, Action action, int bossId)
	{
		if (bossId < 0)
		{
			return;
		}
		
		final NpcTemplate template = NpcData.getInstance().getTemplate(bossId);
		final BossMeta meta = resolveMeta(bossId);
		final int status = GrandBossManager.getInstance().getStatus(bossId);
		final StatSet info = GrandBossManager.getInstance().getStatSet(bossId);
		
		String html = HtmCache.getInstance().getHtm(activeChar, HTML_DIR + "grandboss_confirm.htm");
		html = html.replace("%action%", action.label());
		html = html.replace("%boss_name%", template.getName());
		html = html.replace("%boss_id%", String.valueOf(bossId));
		html = html.replace("%current_status%", formatStatusText(meta, status));
		html = html.replace("%current_respawn%", formatRespawnDate(info, meta, status));
		html = html.replace("%description%", buildActionDescription(action, bossId, template.getName(), meta));
		html = html.replace("%result%", buildActionResult(action, meta));
		html = html.replace("%confirm_bypass%", "admin_grandboss act " + action.name().toLowerCase(Locale.ENGLISH) + " " + bossId);
		html = html.replace("%back_bypass%", "admin_grandboss view " + bossId);
		sendHtml(activeChar, html);
	}
	
	private void executeAction(Player activeChar, Action action, int bossId)
	{
		if (bossId < 0)
		{
			return;
		}
		
		if (!isActionSupported(action, bossId, resolveMeta(bossId), GrandBossManager.getInstance().getStatus(bossId)))
		{
			activeChar.sendMessage("Action '" + action.label() + "' is not supported for this boss in the current state.");
			sendDetailPage(activeChar, bossId);
			return;
		}
		
		final NpcTemplate template = NpcData.getInstance().getTemplate(bossId);
		final String bossName = template.getName();
		
		boolean performed = true;
		switch (action)
		{
			case SET_DEAD_1D -> forceDead(activeChar, bossId, TimeUnit.DAYS.toMillis(1));
			case SET_DEAD_3D -> forceDead(activeChar, bossId, TimeUnit.DAYS.toMillis(3));
			case SET_DEAD_7D -> forceDead(activeChar, bossId, TimeUnit.DAYS.toMillis(7));
			case SET_ALIVE -> forceAlive(activeChar, bossId);
			case RESET_RESPAWN -> resetRespawn(activeChar, bossId);
			case SPAWN_RESPAWN -> performed = spawnRespawn(activeChar, bossId);
			case DELETE_SPAWN -> performed = deleteSpawn(activeChar, bossId);
			case ABORT_FIGHT -> abortFight(activeChar, bossId);
			case DESPAWN_MINIONS -> despawnMinions(activeChar, bossId);
			case SKIP_WAITING -> skipWaiting(activeChar, bossId);
		}
		
		if (performed && action.isLoggable())
		{
			logAction(activeChar, bossId, bossName, action);
		}
		sendDetailPage(activeChar, bossId);
	}
	
	private void forceDead(Player activeChar, int bossId, long respawnDelay)
	{
		final BossMeta meta = resolveMeta(bossId);
		final StatSet info = GrandBossManager.getInstance().getStatSet(bossId);
		final long respawnAt = System.currentTimeMillis() + respawnDelay;
		
		GrandBossManager.getInstance().removeBoss(bossId);
		info.set("respawn_time", respawnAt);
		GrandBossManager.getInstance().setStatSet(bossId, info);
		GrandBossManager.getInstance().setStatus(bossId, meta.deadStatus());
		
		notifyBossQuest(meta, "ADMIN_FORCE_DEAD", activeChar);
		activeChar.sendMessage("Grand Boss set to dead. Respawn at: " + DATE_FORMAT.format(new Date(respawnAt)));
	}
	
	private void forceAlive(Player activeChar, int bossId)
	{
		final BossMeta meta = resolveMeta(bossId);
		final StatSet info = GrandBossManager.getInstance().getStatSet(bossId);
		
		info.set("respawn_time", 0L);
		GrandBossManager.getInstance().setStatSet(bossId, info);
		GrandBossManager.getInstance().setStatus(bossId, meta.aliveStatus());
		GrandBossManager.getInstance().removeBoss(bossId);
		
		notifyBossQuest(meta, "ADMIN_FORCE_ALIVE", activeChar);
		activeChar.sendMessage("Grand Boss set to alive.");
	}
	
	private void resetRespawn(Player activeChar, int bossId)
	{
		final StatSet info = GrandBossManager.getInstance().getStatSet(bossId);
		info.set("respawn_time", 0L);
		GrandBossManager.getInstance().setStatSet(bossId, info);
		activeChar.sendMessage("Respawn timer cleared.");
	}
	
	private boolean spawnRespawn(Player activeChar, int bossId)
	{
		if (GrandBossManager.getInstance().getBoss(bossId) != null)
		{
			activeChar.sendMessage("Boss is already spawned. Delete spawn first or use Set Alive.");
			return false;
		}
		
		forceAlive(activeChar, bossId);
		return true;
	}
	
	private boolean deleteSpawn(Player activeChar, int bossId)
	{
		final GrandBoss liveBoss = GrandBossManager.getInstance().getBoss(bossId);
		if (liveBoss != null)
		{
			GrandBossManager.getInstance().removeBoss(bossId);
		}
		notifyBossQuest(resolveMeta(bossId), "ADMIN_DELETE_SPAWN", activeChar);
		if (liveBoss == null)
		{
			activeChar.sendMessage("No active boss spawn found. Encounter cleanup performed.");
			return false;
		}
		activeChar.sendMessage("Active boss spawn deleted.");
		return true;
	}
	
	private void abortFight(Player activeChar, int bossId)
	{
		final BossMeta meta = resolveMeta(bossId);
		notifyBossQuest(meta, meta.capabilities().abortEvent(), activeChar);
	}
	
	private void despawnMinions(Player activeChar, int bossId)
	{
		notifyBossQuest(resolveMeta(bossId), "DESPAWN_MINIONS", activeChar);
	}
	
	private void skipWaiting(Player activeChar, int bossId)
	{
		notifyBossQuest(resolveMeta(bossId), "SKIP_WAITING", activeChar);
	}
	
	private void teleport(Player activeChar, String target, int bossId)
	{
		final StatSet info = GrandBossManager.getInstance().getStatSet(bossId);
		final BossMeta meta = resolveMeta(bossId);
		final GrandBoss liveBoss = GrandBossManager.getInstance().getBoss(bossId);
		
		final Location loc = switch (target.toLowerCase(Locale.ENGLISH))
		{
			case "entry" -> meta.entryTeleport() != null ? meta.entryTeleport() : new Location(info.getInt("loc_x"), info.getInt("loc_y"), info.getInt("loc_z"));
			default -> liveBoss != null ? new Location(liveBoss.getX(), liveBoss.getY(), liveBoss.getZ()) : new Location(info.getInt("loc_x"), info.getInt("loc_y"), info.getInt("loc_z"));
		};
		
		activeChar.teleToLocation(loc);
	}
	
	private static void notifyBossQuest(BossMeta meta, String event, Player activeChar)
	{
		if (!meta.capabilities().adminHooks())
		{
			if (activeChar != null)
			{
				activeChar.sendMessage("Boss AI hooks are not configured for this boss. Database state was updated.");
			}
			return;
		}
		
		if (meta.questName() == null)
		{
			if (activeChar != null)
			{
				activeChar.sendMessage("No boss AI script is registered for this boss.");
			}
			return;
		}
		
		final Quest quest = QuestManager.getInstance().getQuest(meta.questName());
		if (quest == null)
		{
			if (activeChar != null)
			{
				activeChar.sendMessage("Boss AI script '" + meta.questName() + "' is not loaded.");
			}
			return;
		}
		
		quest.notifyEvent(event, null, activeChar);
	}
	
	private static boolean isActionSupported(Action action, int bossId, BossMeta meta, int status)
	{
		final BossCapabilities caps = meta.capabilities();
		return switch (action)
		{
			case SET_DEAD_1D, SET_DEAD_3D, SET_DEAD_7D, SET_ALIVE, RESET_RESPAWN, SPAWN_RESPAWN, DELETE_SPAWN -> true;
			case ABORT_FIGHT -> caps.abortFight() && status >= caps.abortMinStatus();
			case DESPAWN_MINIONS -> caps.despawnMinions() && status >= caps.despawnMinionsStatus();
			case SKIP_WAITING -> caps.skipWaiting() && status == caps.skipWaitingStatus();
		};
	}
	
	private static String formatBossDisplayName(int bossId, NpcTemplate template)
	{
		if (bossId == 29068)
		{
			return "Antharas";
		}
		return template.getName();
	}
	
	private static String buildDetailActions(int bossId, BossMeta meta, int status)
	{
		final StringBuilder sb = new StringBuilder();
		sb.append(detailButton("Teleport to Boss", "admin_grandboss teleport boss " + bossId));
		if (meta.entryTeleport() != null)
		{
			sb.append(detailButton("Teleport to Entry", "admin_grandboss teleport entry " + bossId));
		}
		sb.append(detailButton("Set Alive", confirmBypass(Action.SET_ALIVE, bossId)));
		sb.append(detailButton("Set Dead 1 Day", confirmBypass(Action.SET_DEAD_1D, bossId)));
		sb.append(detailButton("Set Dead 3 Days", confirmBypass(Action.SET_DEAD_3D, bossId)));
		sb.append(detailButton("Set Dead 7 Days", confirmBypass(Action.SET_DEAD_7D, bossId)));
		sb.append(detailButton("Spawn / Respawn", confirmBypass(Action.SPAWN_RESPAWN, bossId)));
		sb.append(detailButton("Delete Spawn", confirmBypass(Action.DELETE_SPAWN, bossId)));
		sb.append(detailButton("Reset Respawn", confirmBypass(Action.RESET_RESPAWN, bossId)));
		if (isActionSupported(Action.ABORT_FIGHT, bossId, meta, status))
		{
			sb.append(detailButton("Abort Fight", confirmBypass(Action.ABORT_FIGHT, bossId)));
		}
		if (isActionSupported(Action.SKIP_WAITING, bossId, meta, status))
		{
			sb.append(detailButton("Skip Waiting", actBypass(Action.SKIP_WAITING, bossId)));
		}
		if (isActionSupported(Action.DESPAWN_MINIONS, bossId, meta, status))
		{
			sb.append(detailButton("Despawn Minions", actBypass(Action.DESPAWN_MINIONS, bossId)));
		}
		sb.append(detailButton("Refresh", "admin_grandboss view " + bossId));
		sb.append(detailButton("Back", "admin_grandboss"));
		return sb.toString();
	}
	
	private static String buildBossNotes(BossMeta meta)
	{
		if (meta.capabilities().abortNote() != null)
		{
			return "<br><font color=\"a7a7a7\">Note: " + meta.capabilities().abortNote() + "</font>";
		}
		if (!meta.capabilities().adminHooks())
		{
			return "<br><font color=\"a7a7a7\">Note: Generic DB actions only. Boss AI hooks are not configured.</font>";
		}
		return "";
	}
	
	private static String confirmBypass(Action action, int bossId)
	{
		return "admin_grandboss confirm " + action.name().toLowerCase(Locale.ENGLISH) + " " + bossId;
	}
	
	private static String actBypass(Action action, int bossId)
	{
		return "admin_grandboss act " + action.name().toLowerCase(Locale.ENGLISH) + " " + bossId;
	}
	
	private static String detailButton(String label, String bypass)
	{
		return "<button value=\"" + label + "\" action=\"bypass -h " + bypass + "\" width=200 height=21 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"><br1>";
	}
	
	private static String buildActionDescription(Action action, int bossId, String bossName, BossMeta meta)
	{
		final String base = "<font color=\"LEVEL\">" + bossName + " (" + bossId + ")</font>";
		return switch (action)
		{
			case SET_DEAD_1D -> "Mark " + base + " as dead for 1 day. Active spawn will be removed, status set to dead, respawn timer saved.";
			case SET_DEAD_3D -> "Mark " + base + " as dead for 3 days. Active spawn will be removed, status set to dead, respawn timer saved.";
			case SET_DEAD_7D -> "Mark " + base + " as dead for 7 days. Active spawn will be removed, status set to dead, respawn timer saved.";
			case SET_ALIVE -> "Set " + base + " to alive, clear respawn timer, remove stale spawn, and invoke boss AI respawn logic.";
			case RESET_RESPAWN -> "Clear the stored respawn timer for " + base + " without changing current status.";
			case SPAWN_RESPAWN -> "Respawn " + base + " using Set Alive logic if no live spawn is registered.";
			case DELETE_SPAWN -> "Delete the active world spawn of " + base + " without changing stored status or respawn timer.";
			case ABORT_FIGHT -> "Abort the active fight for " + base + " using " + meta.capabilities().abortEvent() + ".";
			case DESPAWN_MINIONS -> "Despawn fight minions for " + base + ".";
			case SKIP_WAITING -> "Skip waiting time for " + base + " and start the encounter sequence immediately.";
		};
	}
	
	private static String buildActionResult(Action action, BossMeta meta)
	{
		return switch (action)
		{
			case SET_DEAD_1D, SET_DEAD_3D, SET_DEAD_7D -> "Status becomes <font color=\"FF0000\">Dead</font>, active spawn removed, respawn timer updated, boss AI scheduled if supported.";
			case SET_ALIVE, SPAWN_RESPAWN -> "Status becomes <font color=\"00FF00\">" + formatAliveLabel(meta) + "</font>, respawn timer cleared, boss respawned through AI.";
			case RESET_RESPAWN -> "Respawn timer cleared. Status unchanged.";
			case DELETE_SPAWN -> "Live spawn removed. Status and respawn timer unchanged.";
			case ABORT_FIGHT -> "Fight reset through boss AI. " + (meta.capabilities().abortNote() != null ? meta.capabilities().abortNote() : "Zone cleanup handled by script.");
			case DESPAWN_MINIONS -> "Fight minions despawned. Boss state unchanged.";
			case SKIP_WAITING -> "Waiting phase skipped and encounter sequence started.";
		};
	}
	
	private static String formatAliveLabel(BossMeta meta)
	{
		if (meta.multiState())
		{
			return "Alive/Dormant";
		}
		if (meta.deadStatus() == 2)
		{
			return "Normal";
		}
		return "Alive";
	}
	
	private static String formatStatusText(BossMeta meta, int status)
	{
		if (meta.multiState())
		{
			return switch (status)
			{
				case 0 -> "Alive";
				case 1 -> "Waiting";
				case 2 -> "In Fight";
				case 3 -> "Dead";
				default -> "Unknown (" + status + ")";
			};
		}
		if (status == 0)
		{
			return meta.deadStatus() == 2 ? "Normal" : "Alive";
		}
		if (status == 1 && meta.deadStatus() == 2)
		{
			return "Crazy";
		}
		return status >= 1 ? "Dead" : "Unknown (" + status + ")";
	}
	
	private static String formatStatusColor(BossMeta meta, int status)
	{
		if (meta.multiState())
		{
			return switch (status)
			{
				case 0 -> "00FF00";
				case 1 -> "FFFF00";
				case 2 -> "FF9900";
				case 3 -> "FF0000";
				default -> "a7a7a7";
			};
		}
		if (status == 1 && meta.deadStatus() == 2)
		{
			return "FF9900";
		}
		return status == 0 ? "00FF00" : "FF0000";
	}
	
	private static boolean isDeadStatus(BossMeta meta, int status)
	{
		if (meta.deadStatus() == 2)
		{
			return status == 2;
		}
		return meta.multiState() ? status >= meta.deadStatus() : status >= 1;
	}
	
	private static String formatRespawnDate(StatSet info, BossMeta meta, int status)
	{
		if (!isDeadStatus(meta, status))
		{
			return "-";
		}
		final long respawn = info.getLong("respawn_time");
		return respawn > 0 ? DATE_FORMAT.format(new Date(respawn)) : "Not scheduled";
	}
	
	private static String formatRespawnDisplay(int bossId, BossMeta meta, int status, StatSet info)
	{
		if (!isDeadStatus(meta, status))
		{
			return "-";
		}
		final long remain = info.getLong("respawn_time") - System.currentTimeMillis();
		if (remain <= 0)
		{
			return "Ready";
		}
		return formatRespawnDuration(remain);
	}
	
	private static String formatRespawnDuration(long millis)
	{
		if (millis <= 0)
		{
			return "-";
		}
		final long days = TimeUnit.MILLISECONDS.toDays(millis);
		final long hours = TimeUnit.MILLISECONDS.toHours(millis) % 24;
		final long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
		if (days > 0)
		{
			return days + "d " + hours + "h " + minutes + "m";
		}
		if (hours > 0)
		{
			return hours + "h " + minutes + "m";
		}
		return minutes + "m";
	}
	
	private static String formatHpDetail(int bossId, GrandBoss liveBoss, StatSet info, NpcTemplate template)
	{
		if (liveBoss != null && !liveBoss.isDead())
		{
			final double currentHp = liveBoss.getCurrentHp();
			final double maxHp = liveBoss.getMaxHp();
			final double percent = maxHp > 0 ? (currentHp / maxHp) * 100.0 : 0.0;
			return String.format(Locale.ENGLISH, "Live: %,.0f / %,.0f (%.1f%%)", currentHp, maxHp, percent);
		}
		final double storedHp = info.getDouble("currentHP");
		final double maxHp = template.getBaseHpMax();
		return String.format(Locale.ENGLISH, "Stored: %,.0f / %,.0f (no live spawn)", storedHp, maxHp);
	}
	
	private static int getPlayersInside(int bossId, BossMeta meta)
	{
		if (meta.zoneId() > 0)
		{
			final BossZone bossZone = ZoneManager.getInstance().getZoneById(meta.zoneId(), BossZone.class);
			if (bossZone != null)
			{
				return bossZone.getPlayersInside().size();
			}
			final NoRestartZone noRestart = ZoneManager.getInstance().getZoneById(meta.zoneId(), NoRestartZone.class);
			if (noRestart != null)
			{
				return noRestart.getPlayersInside().size();
			}
		}
		
		final StatSet info = GrandBossManager.getInstance().getStatSet(bossId);
		if (info != null)
		{
			final BossZone zone = GrandBossManager.getInstance().getZone(info.getInt("loc_x"), info.getInt("loc_y"), info.getInt("loc_z"));
			if (zone != null)
			{
				return zone.getPlayersInside().size();
			}
		}
		return 0;
	}
	
	private static void sendHtml(Player activeChar, String html)
	{
		final NpcHtmlMessage packet = new NpcHtmlMessage(0, 1);
		packet.setHtml(html);
		activeChar.sendPacket(packet);
	}
	
	private static void logAction(Player activeChar, int bossId, String bossName, Action action)
	{
		final int status = GrandBossManager.getInstance().getStatus(bossId);
		final long respawn = GrandBossManager.getInstance().getStatSet(bossId).getLong("respawn_time");
		final String respawnText = respawn > 0 ? DATE_FORMAT.format(new Date(respawn)) : "none";
		final String detail = "boss=" + bossName + "(" + bossId + ") action=" + action.name() + " status=" + status + " respawn=" + respawnText;
		LOGGER.info("GrandBoss admin: " + activeChar.getName() + " " + detail);
		GMAudit.auditGMAction(activeChar.getName() + " [" + activeChar.getObjectId() + "]", "grandboss_" + action.name().toLowerCase(Locale.ENGLISH), bossName, detail);
	}
	
	@Override
	public String[] getAdminCommandList()
	{
		return ADMIN_COMMANDS;
	}
}
