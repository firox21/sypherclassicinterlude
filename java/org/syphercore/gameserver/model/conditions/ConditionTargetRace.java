package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * The Class ConditionTargetRace.
 */
public class ConditionTargetRace extends Condition
{
	private final Race _race;
	
	/**
	 * Instantiates a new condition target race.
	 * @param race containing the allowed race.
	 */
	public ConditionTargetRace(Race race)
	{
		_race = race;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		return _race == effected.getRace();
	}
}
