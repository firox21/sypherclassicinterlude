package org.emrgcore.gameserver.model.conditions;

import java.util.Set;

import org.emrgcore.gameserver.instancemanager.ZoneManager;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.zone.ZoneType;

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
