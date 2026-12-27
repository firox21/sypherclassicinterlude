package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * The Class ConditionPlayerSubclass.
 */
public class ConditionPlayerSubclass extends Condition
{
	private final boolean _value;
	
	/**
	 * Instantiates a new condition player subclass.
	 * @param value the value
	 */
	public ConditionPlayerSubclass(boolean value)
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
		
		return player.isSubClassActive() == _value;
	}
}
