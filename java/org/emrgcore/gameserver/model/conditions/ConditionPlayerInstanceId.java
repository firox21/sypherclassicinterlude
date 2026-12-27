package org.emrgcore.gameserver.model.conditions;

import java.util.Set;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.instancezone.Instance;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * The Class ConditionPlayerInstanceId.
 */
public class ConditionPlayerInstanceId extends Condition
{
	private final Set<Integer> _instanceIds;
	
	/**
	 * Instantiates a new condition player instance id.
	 * @param instanceIds the instance ids
	 */
	public ConditionPlayerInstanceId(Set<Integer> instanceIds)
	{
		_instanceIds = instanceIds;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		final Player player = effector.asPlayer();
		if (player == null)
		{
			return false;
		}
		
		final Instance instance = player.getInstanceWorld();
		return (instance != null) && _instanceIds.contains(instance.getTemplateId());
	}
}
