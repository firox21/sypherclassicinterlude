package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.enums.Element;

public class ConditionPlayerElementSeeds extends Condition
{
	private final int _value;
	
	public ConditionPlayerElementSeeds(int value)
	{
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
		
		int count = 0;
		for (Element element : Element.values())
		{
			if (player.getElementSeedCount(element) >= 1)
			{
				count++;
			}
		}
		
		return count >= _value;
	}
}
