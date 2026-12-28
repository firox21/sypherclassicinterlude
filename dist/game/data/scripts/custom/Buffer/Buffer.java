package custom.Buffer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.syphercore.Config;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.handler.BypassHandler;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.handler.IVoicedCommandHandler;
import org.syphercore.gameserver.handler.VoicedCommandHandler;
import org.syphercore.gameserver.model.EffectList;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.Summon;
import org.syphercore.gameserver.model.skill.AbnormalType;
import org.syphercore.gameserver.model.skill.BuffInfo;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.serverpackets.ExShowScreenMessage;
import org.syphercore.gameserver.network.serverpackets.MagicSkillUse;
import org.syphercore.gameserver.network.serverpackets.TutorialShowHtml;

import ai.AbstractNpcAI;

/**
 * Christina, a free buffer in its own frameless window (the client's tutorial window, so DisableTutorial must stay on).<br>
 * Pages are in data/html/CommunityBoard/Custom/christina, their textures in the client file SysTextures/ChristinaV1.utx.<br>
 * Page buttons use "bypass Christina COMMAND": open PAGE, buff SKILL_ID PAGE, all PAGE, auto, set fighter|mage, repeat,
 * save SLOT, use SLOT, icon SLOT, share SLOT, heal PAGE, cancel PAGE, target PAGE.<br>
 * Every buff lasts {@link #BUFF_SECONDS}. Buffs already on the player are never taken off, only "cancel" (Remove all) removes buffs.
 */
public class Buffer extends AbstractNpcAI implements IBypassHandler, IVoicedCommandHandler
{
	private static final int BUFFER = 50100;
	private static final String NAME = "Christina";
	private static final String HTML_PATH = "data/html/CommunityBoard/Custom/christina/";
	private static final int BUFF_SECONDS = 3600;
	private static final int BAR_WIDTH = 150;
	private static final String LAST_VARIABLE = "CUSTOM_BUFFER_LAST";
	/** The client has a picture for every minute up to this one. */
	private static final int MAX_SHOWN_MINUTES = 60;
	
	private static final String BYPASS = "Christina";
	private static final String OPEN_COMMAND = "buff";
	private static final String NAME_COMMAND = "buffname";
	private static final String CODE_COMMAND = "buffcode";
	
	/** Shortest time between two clicks of one player, in milliseconds. */
	private static final int CLICK_PAUSE = 400;
	private static final int WARNING_SECONDS = 300;
	private static final int WARNING_CHECK = 15000;
	private static final int WARNING_SHOWN = 6000;
	
	// Visual show the NPC performs while players are nearby: Prophecy of Fire, Water, Wind.
	private static final int[] SHOW_SKILLS =
	{
		1356,
		1355,
		1357
	};
	private static final int SHOW_INTERVAL = 25000;
	private static final int SHOW_RANGE = 1200;
	private static final int CAST_TIME = 1000;
	private static final int SET_SKILL = 1363;
	
	private static final Set<String> REPEATABLE = Set.of("all", "auto", "set", "use");
	// Highest level the Classic Interlude client knows where the server has more. Above it the client shows neither icon nor name.
	private static final Map<Integer, Integer> CLIENT_LEVELS = Map.ofEntries( //
		Map.entry(1068, 3), Map.entry(1086, 2), Map.entry(1077, 3), Map.entry(1242, 3), Map.entry(1240, 3), //
		Map.entry(1059, 3), Map.entry(1085, 3), Map.entry(1078, 6), Map.entry(1040, 3), Map.entry(1036, 2), //
		Map.entry(1045, 6), Map.entry(1048, 6), Map.entry(1204, 2), Map.entry(1087, 3), Map.entry(1304, 3), //
		Map.entry(269, 1), Map.entry(274, 1), Map.entry(1356, 1), Map.entry(1355, 1), Map.entry(1357, 1), Map.entry(1363, 1));
	private static final Map<String, Integer> SET_ANIMATION = Map.of("mage", 1413, "fighter", 1363);
	/** True when the core counts buffs and songs/dances apart (EffectList of this package). */
	private static final boolean SEPARATE_LIMITS = hasSeparateLimits();
	
	private final Set<Npc> _npcs = ConcurrentHashMap.newKeySet();
	private final Set<Integer> _summonTargets = ConcurrentHashMap.newKeySet();
	private final Map<Integer, Long> _lastClicks = new ConcurrentHashMap<>();
	private final Map<Integer, Long> _lastWarnings = new ConcurrentHashMap<>();
	private int _showIndex = 0;
	
	/** Counts of one round of buffing. */
	private static class Result
	{
		int applied;
		int buffsFull;
		int songsFull;
		int blocked;
		String lastName = "";
	}
	
	private Buffer()
	{
		addStartNpc(BUFFER);
		addFirstTalkId(BUFFER);
		addTalkId(BUFFER);
		addSpawnId(BUFFER);
		BypassHandler.getInstance().registerHandler(this);
		VoicedCommandHandler.getInstance().registerHandler(this);
		ThreadPool.scheduleAtFixedRate(this::playShow, SHOW_INTERVAL, SHOW_INTERVAL);
		ThreadPool.scheduleAtFixedRate(this::warnPlayers, WARNING_CHECK, WARNING_CHECK);
		if (!SEPARATE_LIMITS)
		{
			super.LOGGER.warning("Buffer: the gameserver still counts buffs and songs/dances together. Rebuild it with the EffectList.java of the Christina package, otherwise full profiles do not fit.");
		}
	}
	
	private static boolean hasSeparateLimits()
	{
		try
		{
			return EffectList.class.getField("SEPARATE_BUFF_LIMITS").getBoolean(null);
		}
		catch (Exception e)
		{
			return false;
		}
	}
	
	@Override
	public String onSpawn(Npc npc)
	{
		_npcs.add(npc);
		return super.onSpawn(npc);
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		showPage(player, "main");
		return null;
	}
	
	@Override
	public String[] getBypassList()
	{
		return new String[]
		{
			BYPASS
		};
	}
	
	@Override
	public String[] getVoicedCommandList()
	{
		return new String[]
		{
			OPEN_COMMAND,
			NAME_COMMAND,
			CODE_COMMAND
		};
	}
	
	@Override
	public boolean useVoicedCommand(String command, Player player, String params)
	{
		if (!canReach(player))
		{
			player.sendMessage(NAME + " answers only in peaceful zones.");
			return false;
		}
		
		final String text = params == null ? "" : params.trim();
		if (command.equals(NAME_COMMAND))
		{
			BufferSlots.rename(player, text);
		}
		else if (command.equals(CODE_COMMAND))
		{
			BufferSlots.load(player, text);
		}
		showPage(player, "main");
		return true;
	}
	
	@Override
	public boolean useBypass(String command, Player player, Creature origin)
	{
		if (!canReach(player))
		{
			player.sendMessage(NAME + " answers only in peaceful zones or when you stand next to her.");
			return false;
		}
		
		final String[] args = command.trim().split("\\s+");
		if (args.length > 1)
		{
			run(player, args[1], args.length > 2 ? args[2] : "", args.length > 3 ? args[3] : "main");
		}
		return true;
	}
	
	private void run(Player player, String action, String value, String page)
	{
		switch (action)
		{
			case "open":
			{
				showPage(player, value);
				return;
			}
			case "target":
			{
				switchTarget(player);
				showPage(player, value);
				return;
			}
			case "icon":
			{
				BufferSlots.changeIcon(player, parseNumber(value));
				showPage(player, "main");
				return;
			}
			case "repeat":
			{
				repeat(player);
				return;
			}
		}
		
		final String refusal = getRefusal(player);
		if (refusal != null)
		{
			player.sendMessage(refusal);
			return;
		}
		if (isTooFast(player))
		{
			player.sendMessage("Slow down a little, then click again.");
			return;
		}
		
		final boolean emptySlot = isSlotAction(action) && BufferSlots.read(player, parseNumber(value)).isEmpty();
		if (REPEATABLE.contains(action) && !emptySlot)
		{
			player.getVariables().set(LAST_VARIABLE, (action + " " + value).trim());
		}
		switch (action)
		{
			case "buff":
			{
				castOne(player, parseNumber(value));
				showPage(player, page);
				break;
			}
			case "all":
			{
				report(player, castAll(player, getTargets(player), BufferSets.PAGES.getOrDefault(value, List.of()), 0));
				showPage(player, value);
				break;
			}
			case "auto":
			{
				castSet(player, BufferSets.getSetFor(player));
				showPage(player, "main");
				break;
			}
			case "set":
			{
				castSet(player, value);
				showPage(player, "main");
				break;
			}
			case "save":
			case "use":
			case "share":
			{
				// An empty set has one wide "Save" button made of the three cells, so all three save it.
				if (emptySlot || action.equals("save"))
				{
					saveSlot(player, parseNumber(value));
				}
				else if (action.equals("use"))
				{
					useSlot(player, parseNumber(value));
				}
				else
				{
					BufferSlots.share(player, parseNumber(value));
				}
				showPage(player, "main");
				break;
			}
			case "heal":
			{
				heal(player);
				showPage(player, value);
				break;
			}
			case "cancel":
			{
				getTargets(player).forEach(target -> target.getEffectList().stopEffects(info -> isBuffOrSong(info) && (BufferSets.isAllowed(info.getSkill().getId()) || info.getSkill().canBeDispelled()), true, true));
				player.sendMessage("All buffs, songs and dances were removed.");
				showPage(player, value);
				break;
			}
		}
	}
	
	private static boolean isSlotAction(String action)
	{
		return action.equals("save") || action.equals("use") || action.equals("share");
	}
	
	/** @return why the player may not be buffed now, or null */
	private static String getRefusal(Player player)
	{
		if (player.isInOlympiadMode())
		{
			return NAME + " does not buff in the Olympiad.";
		}
		if (player.isInSiege() || player.isInsideZone(ZoneId.SIEGE))
		{
			return NAME + " does not buff during a siege.";
		}
		if (player.getReputation() < 0)
		{
			return NAME + " does not help players with karma.";
		}
		if (player.isDead())
		{
			return NAME + " cannot buff you while you are dead.";
		}
		if (player.isInCombat() || player.isInDuel() || (player.getPvpFlag() > 0))
		{
			return NAME + " cannot buff you while you are fighting or flagged.";
		}
		return null;
	}
	
	private boolean isTooFast(Player player)
	{
		final long now = System.currentTimeMillis();
		final Long last = _lastClicks.get(player.getObjectId());
		if ((last != null) && ((now - last) < CLICK_PAUSE))
		{
			return true;
		}
		_lastClicks.put(player.getObjectId(), now);
		return false;
	}
	
	/** @return true when the player stands next to Christina or in a peaceful zone */
	private boolean canReach(Player player)
	{
		return player.isInsideZone(ZoneId.PEACE) || (findNpc(player) != null);
	}
	
	private Npc findNpc(Player player)
	{
		return _npcs.stream().filter(npc -> npc.isSpawned() && player.isInsideRadius3D(npc, Npc.INTERACTION_DISTANCE)).findFirst().orElse(null);
	}
	
	/** @return the one who casts: Christina when she is near, otherwise the player */
	private Creature getCaster(Player player)
	{
		final Npc npc = findNpc(player);
		return npc == null ? player : npc;
	}
	
	private static void playCast(Creature caster, Creature target, int skillId, int level)
	{
		caster.broadcastPacket(new MagicSkillUse(caster, target, skillId, level, CAST_TIME, 0));
	}
	
	private void showPage(Player player, String page)
	{
		final String path = HTML_PATH + (BufferSets.isPage(page) ? page : "main") + ".html";
		String html = HtmCache.getInstance().getHtm(player, path);
		if (html == null)
		{
			super.LOGGER.warning("Buffer: missing page " + path);
			player.sendMessage("The page of " + NAME + " is missing.");
			return;
		}
		
		final List<Creature> targets = getTargets(player);
		final Creature shown = targets.isEmpty() ? player : targets.get(0);
		final EffectList effects = shown.getEffectList();
		html = fillBar(html, "buff", effects.getBuffCount(), shown.getStat().getMaxBuffCount());
		html = fillBar(html, "song", effects.getDanceCount(), Config.DANCES_MAX_AMOUNT);
		html = html.replace("%target%", isSummonTarget(player) ? "TargetSummon" : "TargetMe");
		html = html.replace(".Set_" + BufferSets.getSetFor(player) + "\"", ".Set_" + BufferSets.getSetFor(player) + "_on\"");
		for (int slot = 1; slot <= BufferSlots.COUNT; slot++)
		{
			html = fillSlot(html, player, slot);
		}
		
		// Cards of active buffs use their lit texture and end with the minutes left.
		for (BuffInfo info : effects.getEffects())
		{
			if (!info.isInUse())
			{
				continue;
			}
			final int skillId = info.getSkill().getId();
			final int minutes = (info.getTime() + 59) / 60;
			html = html.replace(".b" + skillId + "\"", ".b" + skillId + "_on\"").replace("%time" + skillId + "%", "T_" + Math.clamp(minutes, 0, MAX_SHOWN_MINUTES));
		}
		html = html.replaceAll("%time\\d+%", "T_off");
		player.sendPacket(new TutorialShowHtml(html));
	}
	
	private static String fillBar(String html, String name, int count, int max)
	{
		return html.replace("%" + name + "s%", count + " / " + max).replace("%" + name + "bar%", getBarWidth(count, max)).replace("%" + name + "art%", count >= max ? "BarFull" : "Bar");
	}
	
	/** An empty set has one wide button that saves, a saved one can be taken, shared or saved again. */
	private static String fillSlot(String html, Player player, int slot)
	{
		final int count = BufferSlots.read(player, slot).size();
		return html.replace("%name" + slot + "%", BufferSlots.getName(player, slot)) //
			.replace("%slot" + slot + "%", count == 0 ? "Empty" : count + " buffs") //
			.replace("%icon" + slot + "%", "Icon_" + BufferSlots.getIcon(player, slot)) //
			.replace("%use" + slot + "%", count == 0 ? "UseEmpty" : "Use") //
			.replace("%share" + slot + "%", count == 0 ? "ShareEmpty" : "Share") //
			.replace("%save" + slot + "%", count == 0 ? "SaveEmpty" : "Save");
	}
	
	private static String getBarWidth(int count, int max)
	{
		return String.valueOf(max < 1 ? 1 : Math.clamp(((long) count * BAR_WIDTH) / max, 1, BAR_WIDTH));
	}
	
	/** One card of a page: puts the buff on, or renews it for another hour when it is already on. */
	private void castOne(Player player, int skillId)
	{
		final Skill skill = getAllowedSkill(skillId);
		if (skill == null)
		{
			return;
		}
		
		final List<Creature> targets = getTargets(player);
		final Result result = new Result();
		final Creature caster = getCaster(player);
		targets.forEach(target -> apply(caster, target, skill, result));
		if (result.applied > 0)
		{
			playCast(caster, targets.get(0), skill.getId(), skill.getLevel());
		}
		report(player, result);
	}
	
	private void castSet(Player player, String profile)
	{
		final List<Integer> buffs = BufferSets.getBuffs(profile);
		if (buffs.isEmpty())
		{
			return;
		}
		report(player, castAll(player, getTargets(player), buffs, SET_ANIMATION.getOrDefault(profile, SET_SKILL)));
	}
	
	private void repeat(Player player)
	{
		final String[] last = player.getVariables().getString(LAST_VARIABLE, "").split(" ");
		if (!REPEATABLE.contains(last[0]))
		{
			player.sendMessage("Take a profile or a set first, then you can repeat it.");
			showPage(player, "main");
			return;
		}
		run(player, last[0], last.length > 1 ? last[1] : "", "main");
	}
	
	private Result castAll(Player player, List<Creature> targets, Collection<Integer> skillIds, int animationId)
	{
		final Result result = new Result();
		final List<Skill> skills = new ArrayList<>();
		for (int skillId : skillIds)
		{
			final Skill skill = getAllowedSkill(skillId);
			if (skill != null)
			{
				skills.add(skill);
			}
		}
		if (targets.isEmpty() || skills.isEmpty())
		{
			return result;
		}
		
		final Creature caster = getCaster(player);
		for (Creature target : targets)
		{
			for (Skill skill : skills)
			{
				apply(caster, target, skill, result);
			}
		}
		if (result.applied > 0)
		{
			playCast(caster, targets.get(0), animationId > 0 ? animationId : skills.get(0).getId(), 1);
		}
		return result;
	}
	
	/** Puts one buff on for {@link #BUFF_SECONDS}, only when it does not push another buff of the target out. */
	private static void apply(Creature caster, Creature target, Skill skill, Result result)
	{
		if (!hasRoom(target, skill))
		{
			if (skill.getBuffType().isDance())
			{
				result.songsFull++;
			}
			else
			{
				result.buffsFull++;
			}
			return;
		}
		
		skill.applyEffects(caster, target, false, false, true, BUFF_SECONDS, null);
		final BuffInfo info = target.getEffectList().getBuffInfoBySkillId(skill.getId());
		if ((info != null) && info.isInUse())
		{
			result.applied++;
			result.lastName = skill.getName();
		}
		else
		{
			result.blocked++;
		}
	}
	
	/** @return true when the buff renews or replaces one that is on, or when a free slot of its kind is left */
	private static boolean hasRoom(Creature target, Skill skill)
	{
		final EffectList effects = target.getEffectList();
		final AbnormalType type = skill.getAbnormalType();
		if (effects.isAffectedBySkill(skill.getId()) || (!type.isNone() && effects.hasAbnormalType(type)))
		{
			return true;
		}
		
		final int buffs = effects.getBuffCount();
		final int songs = effects.getDanceCount();
		final int maxBuffs = target.getStat().getMaxBuffCount();
		if (SEPARATE_LIMITS)
		{
			if (skill.getBuffType().isDance())
			{
				return songs < Config.DANCES_MAX_AMOUNT;
			}
			return !skill.getBuffType().isBuff() || (buffs < maxBuffs);
		}
		
		// Old core: one shared limit for buffs and songs/dances.
		if (skill.getBuffType().isDance())
		{
			return (songs < (Config.DANCES_MAX_AMOUNT - 1)) && ((buffs + songs) < (maxBuffs - 1));
		}
		return !skill.getBuffType().isBuff() || ((buffs + songs) < (maxBuffs - 1));
	}
	
	/** Short chat lines that tell what happened. */
	private static void report(Player player, Result result)
	{
		if (result.applied == 1)
		{
			player.sendMessage(NAME + ": " + result.lastName + " for " + (BUFF_SECONDS / 60) + " minutes.");
		}
		else if (result.applied > 1)
		{
			player.sendMessage(NAME + ": " + result.applied + " buffs for " + (BUFF_SECONDS / 60) + " minutes.");
		}
		if (result.buffsFull > 0)
		{
			player.sendMessage("Your buff slots are full: " + result.buffsFull + " buff(s) skipped. Remove some buffs to make room.");
		}
		if (result.songsFull > 0)
		{
			player.sendMessage("Your song and dance slots are full: " + result.songsFull + " skipped. Remove some to make room.");
		}
		if (result.blocked > 0)
		{
			player.sendMessage(result.blocked + " buff(s) did not take, a stronger effect of the same kind is on.");
		}
		if ((result.applied + result.buffsFull + result.songsFull + result.blocked) == 0)
		{
			player.sendMessage(NAME + " has nothing to cast here.");
		}
	}
	
	private void heal(Player player)
	{
		for (Creature target : getTargets(player))
		{
			target.setCurrentHpMp(target.getMaxHp(), target.getMaxMp());
			target.setCurrentCp(target.getMaxCp());
		}
	}
	
	private void saveSlot(Player player, int slot)
	{
		if (!BufferSlots.isSlot(slot))
		{
			return;
		}
		
		final List<Creature> targets = getTargets(player);
		final Creature shown = targets.isEmpty() ? player : targets.get(0);
		final List<Integer> ids = shown.getEffectList().getEffects().stream() //
			.filter(BuffInfo::isInUse) //
			.map(info -> info.getSkill().getId()) //
			.filter(BufferSets::isAllowed) //
			.distinct() //
			.toList();
		if (ids.isEmpty())
		{
			player.sendMessage("You wear no buffs of " + NAME + ". Take some buffs first, then save them.");
			return;
		}
		
		BufferSlots.write(player, slot, ids);
		player.sendMessage(BufferSlots.getName(player, slot) + " saved: " + ids.size() + " buffs.");
	}
	
	private void useSlot(Player player, int slot)
	{
		final List<Integer> ids = BufferSlots.read(player, slot);
		if (ids.isEmpty())
		{
			saveSlot(player, slot);
			return;
		}
		report(player, castAll(player, getTargets(player), ids, SET_SKILL));
	}
	
	private void switchTarget(Player player)
	{
		if (_summonTargets.remove(player.getObjectId()))
		{
			player.sendMessage(NAME + " now buffs you.");
			return;
		}
		if (getSummons(player).isEmpty())
		{
			player.sendMessage("You do not have a summon.");
			return;
		}
		_summonTargets.add(player.getObjectId());
		player.sendMessage(NAME + " now buffs your summon.");
	}
	
	/** @return true while the player buffs the summon; goes back to the player once the summon is gone */
	private boolean isSummonTarget(Player player)
	{
		if (!_summonTargets.contains(player.getObjectId()))
		{
			return false;
		}
		if (getSummons(player).isEmpty())
		{
			_summonTargets.remove(player.getObjectId());
			return false;
		}
		return true;
	}
	
	private List<Creature> getTargets(Player player)
	{
		return isSummonTarget(player) ? getSummons(player) : List.of(player);
	}
	
	private static List<Creature> getSummons(Player player)
	{
		final List<Creature> result = new ArrayList<>(player.getServitors().values());
		final Summon pet = player.getPet();
		if (pet != null)
		{
			result.add(pet);
		}
		return result;
	}
	
	private static boolean isBuffOrSong(BuffInfo info)
	{
		return info.getSkill().getBuffType().isBuff() || info.getSkill().getBuffType().isDance();
	}
	
	private static Skill getAllowedSkill(int skillId)
	{
		if (!BufferSets.isAllowed(skillId))
		{
			return null;
		}
		final int maxLevel = SkillData.getInstance().getMaxLevel(skillId);
		return SkillData.getInstance().getSkill(skillId, Math.min(maxLevel, CLIENT_LEVELS.getOrDefault(skillId, maxLevel)));
	}
	
	static int parseNumber(String value)
	{
		return value.matches("\\d{1,6}") ? Integer.parseInt(value) : 0;
	}
	
	/** Tells players that their buffs end soon, once for all buffs that were taken together. */
	private void warnPlayers()
	{
		final long now = System.currentTimeMillis();
		_lastClicks.values().removeIf(time -> (now - time) > CLICK_PAUSE);
		_lastWarnings.values().removeIf(time -> (now - time) > (WARNING_SECONDS * 1000L));
		for (Player player : World.getInstance().getPlayers())
		{
			if (!_lastWarnings.containsKey(player.getObjectId()) && player.getEffectList().getEffects().stream().anyMatch(Buffer::isEndingSoon))
			{
				_lastWarnings.put(player.getObjectId(), now);
				final String text = "Buffs of " + NAME + " end in " + (WARNING_SECONDS / 60) + " minutes";
				player.sendPacket(new ExShowScreenMessage(text, WARNING_SHOWN));
				player.sendMessage(text + ".");
			}
		}
	}
	
	/** @return true only in the first checks after the buff passed the warning time */
	private static boolean isEndingSoon(BuffInfo info)
	{
		final int secondsPassed = WARNING_SECONDS - info.getTime();
		return BufferSets.isAllowed(info.getSkill().getId()) && (secondsPassed >= 0) && (secondsPassed < ((2 * WARNING_CHECK) / 1000));
	}
	
	private void playShow()
	{
		final int skillId = SHOW_SKILLS[_showIndex++ % SHOW_SKILLS.length];
		_npcs.removeIf(npc -> !npc.isSpawned());
		for (Npc npc : _npcs)
		{
			if (!World.getInstance().getVisibleObjectsInRange(npc, Player.class, SHOW_RANGE).isEmpty())
			{
				npc.broadcastPacket(new MagicSkillUse(npc, npc, skillId, 1, CAST_TIME, 0));
			}
		}
	}
	
	public static void main(String[] args)
	{
		new Buffer();
	}
}
