package org.syphercore.gameserver.model.options;

import org.syphercore.gameserver.model.skill.Skill;

public class OptionSkillHolder
{
	private final Skill _skill;
	private final double _chance;
	private final OptionSkillType _type;
	
	/**
	 * @param skill
	 * @param type
	 * @param chance
	 */
	public OptionSkillHolder(Skill skill, double chance, OptionSkillType type)
	{
		_skill = skill;
		_chance = chance;
		_type = type;
	}
	
	public Skill getSkill()
	{
		return _skill;
	}
	
	public double getChance()
	{
		return _chance;
	}
	
	public OptionSkillType getSkillType()
	{
		return _type;
	}
}
