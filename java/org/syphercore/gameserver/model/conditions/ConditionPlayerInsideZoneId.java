package org.syphercore.gameserver.model.conditions;

import java.util.Set;

import org.syphercore.gameserver.instancemanager.ZoneManager;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.zone.ZoneType;

public class ConditionPlayerInsideZoneId extends Condition
{
	private final Set<Integer> _zones;
	
	public ConditionPlayerInsideZoneId(Set<Integer> zones)
	{
		_zones = zones;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		if (effector.asPlayer() == null)
		{
			return false;
		}
		
		for (ZoneType zone : ZoneManager.getInstance().getZones(effector))
		{
			if (_zones.contains(zone.getId()))
			{
				return true;
			}
		}
		return false;
	}
}
