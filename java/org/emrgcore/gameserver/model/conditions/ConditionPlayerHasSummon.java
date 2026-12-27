package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

public class ConditionPlayerHasSummon extends Condition
{
	private final boolean _hasSummon;
	
	public ConditionPlayerHasSummon(boolean hasSummon)
	{
		_hasSummon = hasSummon;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		final Player player = effector.asPlayer();
		if (player == null)
		{
			return false;
		}
		
		return _hasSummon == player.hasSummon();
	}
}
