package org.syphercore.gameserver.model.conditions;

import java.util.Set;

import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Condition which checks if you are within the given range of a summoned by you npc.
 */
public class ConditionPlayerRangeFromSummonedNpc extends Condition
{
	/** NPC Ids. */
	private final Set<Integer> _npcIds;
	/** Radius to check. */
	private final int _radius;
	/** Expected value. */
	private final boolean _value;
	
	public ConditionPlayerRangeFromSummonedNpc(Set<Integer> npcIds, int radius, boolean value)
	{
		_npcIds = npcIds;
		_radius = radius;
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		boolean existNpc = false;
		if (!_npcIds.isEmpty() && (_radius > 0))
		{
			for (Npc target : World.getInstance().getVisibleObjectsInRange(effector, Npc.class, _radius))
			{
				if (_npcIds.contains(target.getId()) && (effector == target.getSummoner()))
				{
					existNpc = true;
					break;
				}
			}
		}
		return existNpc == _value;
	}
}
