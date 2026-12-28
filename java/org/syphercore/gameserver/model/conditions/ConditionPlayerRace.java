package org.syphercore.gameserver.model.conditions;

import java.util.Set;

import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * The Class ConditionPlayerRace.
 */
public class ConditionPlayerRace extends Condition
{
	private final Set<Race> _races;
	
	/**
	 * Instantiates a new condition player race.
	 * @param races the list containing the allowed races.
	 */
	public ConditionPlayerRace(Set<Race> races)
	{
		_races = races;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		if ((effector == null) || !effector.isPlayer())
		{
			return false;
		}
		
		return _races.contains(effector.asPlayer().getRace());
	}
}
