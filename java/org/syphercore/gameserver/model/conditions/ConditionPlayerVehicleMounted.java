package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

public class ConditionPlayerVehicleMounted extends Condition
{
	private final boolean _value;
	
	/**
	 * @param value the value
	 */
	public ConditionPlayerVehicleMounted(boolean value)
	{
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		final Player player = effector.asPlayer();
		if (player == null)
		{
			return true;
		}
		
		return player.isInVehicle() == _value;
	}
}
