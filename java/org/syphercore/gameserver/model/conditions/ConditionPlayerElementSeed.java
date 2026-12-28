package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.enums.Element;

public class ConditionPlayerElementSeed extends Condition
{
	private final Element _element;
	private final int _value;
	
	public ConditionPlayerElementSeed(Element element, int value)
	{
		_element = element;
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		final Player player = effector.asPlayer();
		if (player == null)
		{
			return false;
		}
		
		return player.getElementSeedCount(_element) >= _value;
	}
}
