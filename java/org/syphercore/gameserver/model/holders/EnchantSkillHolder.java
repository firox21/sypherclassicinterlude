package org.syphercore.gameserver.model.holders;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.syphercore.gameserver.enums.SkillEnchantType;
import org.syphercore.gameserver.model.StatSet;

public class EnchantSkillHolder
{
	private final int _level;
	private final int _enchantFailLevel;
	private final Map<SkillEnchantType, Long> _sp = new EnumMap<>(SkillEnchantType.class);
	private final Map<SkillEnchantType, Integer> _chance = new EnumMap<>(SkillEnchantType.class);
	private final Map<SkillEnchantType, Set<ItemHolder>> _requiredItems = new EnumMap<>(SkillEnchantType.class);
	private final Map<SkillEnchantType, Long> _requiredExp = new EnumMap<>(SkillEnchantType.class); // Nuevo campo para EXP
	private final Map<SkillEnchantType, Map<Integer, Integer>> _levelChances = new EnumMap<>(SkillEnchantType.class); // Nuevo campo para chances por nivel
	
	public EnchantSkillHolder(StatSet set)
	{
		_level = set.getInt("level");
		_enchantFailLevel = set.getInt("enchantFailLevel");
	}
	
	public int getLevel()
	{
		return _level;
	}
	
	public int getEnchantFailLevel()
	{
		return _enchantFailLevel;
	}
	
	public void addSp(SkillEnchantType type, long sp)
	{
		_sp.put(type, sp);
	}
	
	public long getSp(SkillEnchantType type)
	{
		final Long val = _sp.get(type);
		return val != null ? val.longValue() : 0;
	}
	
	public void addChance(SkillEnchantType type, int chance)
	{
		_chance.put(type, chance);
	}
	
	public int getChance(SkillEnchantType type)
	{
		final Integer val = _chance.get(type);
		return val != null ? val.intValue() : 100;
	}
	
	public void addRequiredItem(SkillEnchantType type, ItemHolder item)
	{
		_requiredItems.computeIfAbsent(type, k -> new HashSet<>()).add(item);
	}
	
	public Set<ItemHolder> getRequiredItems(SkillEnchantType type)
	{
		return _requiredItems.getOrDefault(type, Collections.emptySet());
	}
	
	public void addRequiredExp(SkillEnchantType type, long exp)
	{
		_requiredExp.put(type, exp);
	}
	
	public long getRequiredExp(SkillEnchantType type)
	{
		final Long val = _requiredExp.get(type);
		return val != null ? val.longValue() : 0;
	}
	
	public void addLevelChance(SkillEnchantType type, int playerLevel, int chance)
	{
		_levelChances.computeIfAbsent(type, k -> new HashMap<>()).put(playerLevel, chance);
	}
	
	public int getLevelChance(SkillEnchantType type, int playerLevel)
	{
		return _levelChances.getOrDefault(type, Collections.emptyMap()).getOrDefault(playerLevel, getChance(type));
	}
	
}
