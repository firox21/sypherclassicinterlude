package org.syphercore.gameserver.data.xml;

import java.io.File;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;

import org.syphercore.commons.util.IXmlReader;
import org.syphercore.gameserver.model.holders.SkillHolder;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Skill enchanting with High Five rules: every enchantable route of a skill belongs to a cost group of EnchantSkillGroups.xml.<br>
 * A skill's sub level is route * 1000 + enchant level, for example 3007 is +7 on the third route.
 */
public class EnchantSkillGroupsData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(EnchantSkillGroupsData.class.getName());
	
	public static final int NORMAL_ENCHANT_BOOK = 6622; // Giant's Codex
	public static final int SAFE_ENCHANT_BOOK = 9627; // Giant's Codex - Mastery
	public static final int CHANGE_ENCHANT_BOOK = 9626; // Giant's Codex - Discipline
	public static final int SAFE_ENCHANT_COST_MULTIPLIER = 5;
	
	/** Cost of one enchant level and the success rate for character levels 76 to 85. */
	public static class Entry
	{
		private final long _sp;
		private final long _adena;
		private final int[] _chances = new int[10];
		
		public long getSp()
		{
			return _sp;
		}
		
		public long getAdena()
		{
			return _adena;
		}
		
		public int getChance(int playerLevel)
		{
			return playerLevel < 76 ? 0 : _chances[Math.min(playerLevel, 85) - 76];
		}
		
		private Entry(long sp, long adena)
		{
			_sp = sp;
			_adena = adena;
		}
	}
	
	private final Map<Integer, Map<Integer, Entry>> _groups = new HashMap<>();
	private final Map<SkillHolder, Map<Integer, Integer>> _routes = new ConcurrentHashMap<>(); // skill and level -> route -> group
	
	protected EnchantSkillGroupsData()
	{
		load();
	}
	
	@Override
	public void load()
	{
		_groups.clear();
		parseDatapackFile("data/EnchantSkillGroups.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _groups.size() + " enchant cost groups.");
	}
	
	@Override
	public void parseDocument(Document doc, File f)
	{
		forEach(doc, "list", listNode -> forEach(listNode, "group", groupNode ->
		{
			final Map<Integer, Entry> levels = new HashMap<>();
			forEach(groupNode, "enchant", enchantNode ->
			{
				final Entry entry = new Entry(parseLong(enchantNode.getAttributes(), "sp"), parseLong(enchantNode.getAttributes(), "adena"));
				for (int i = 0; i < entry._chances.length; i++)
				{
					entry._chances[i] = parseInteger(enchantNode.getAttributes(), "chance" + (76 + i), 0);
				}
				levels.put(parseInteger(enchantNode.getAttributes(), "level"), entry);
			});
			_groups.put(parseInteger(groupNode.getAttributes(), "id"), levels);
		}));
	}
	
	public void addRouteForSkill(int skillId, int level, int route, int group)
	{
		_routes.computeIfAbsent(new SkillHolder(skillId, level), k -> new ConcurrentHashMap<>()).put(route, group);
	}
	
	/**
	 * @return the first sub level (1001, 2001, ...) of every route of the skill.
	 */
	public Set<Integer> getRouteForSkill(int skillId, int level)
	{
		final Map<Integer, Integer> routes = _routes.get(new SkillHolder(skillId, level));
		if (routes == null)
		{
			return Collections.emptySet();
		}
		
		final Set<Integer> result = new TreeSet<>();
		routes.keySet().forEach(route -> result.add((route * 1000) + 1));
		return result;
	}
	
	/**
	 * @return the highest enchant level of this route, High Five has 30 for most skills and 15 for some.
	 */
	public int getMaxEnchantLevel(int skillId, int level, int route)
	{
		final Map<Integer, Integer> routes = _routes.get(new SkillHolder(skillId, level));
		final Integer group = routes == null ? null : routes.get(route);
		return group == null ? 0 : _groups.getOrDefault(group, Collections.emptyMap()).size();
	}
	
	/**
	 * @return the cost of reaching the given sub level, or {@code null} if the skill cannot have it.
	 */
	public Entry getEntry(int skillId, int level, int subLevel)
	{
		final Map<Integer, Integer> routes = _routes.get(new SkillHolder(skillId, level));
		final Integer group = routes == null ? null : routes.get(subLevel / 1000);
		return group == null ? null : _groups.getOrDefault(group, Collections.emptyMap()).get(subLevel % 1000);
	}
	
	public boolean isEnchantable(Skill skill)
	{
		return _routes.containsKey(new SkillHolder(skill.getId(), skill.getLevel()));
	}
	
	public static EnchantSkillGroupsData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final EnchantSkillGroupsData INSTANCE = new EnchantSkillGroupsData();
	}
}
