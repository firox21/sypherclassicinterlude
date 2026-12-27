package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.zone.ZoneId;

/**
 * The Class ConditionPlayerLandingZone.
 */
public class ConditionPlayerLandingZone extends Condition
{
	private final boolean _value;
	
	/**
	 * Instantiates a new condition player landing zone.
	 * @param value the value
	 */
	public ConditionPlayerLandingZone(boolean value)
	{
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		return effector.isInsideZone(ZoneId.LANDING) == _value;
	}
}
