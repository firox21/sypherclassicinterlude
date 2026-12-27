package org.emrgcore.gameserver.model.zone.type;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.zone.ZoneId;
import org.emrgcore.gameserver.model.zone.ZoneType;

/**
 * The Monster Derby Track Zone
 */
public class DerbyTrackZone extends ZoneType
{
	public DerbyTrackZone(int id)
	{
		super(id);
	}
	
	@Override
	protected void onEnter(Creature creature)
	{
		if (creature.isPlayable())
		{
			creature.setInsideZone(ZoneId.MONSTER_TRACK, true);
		}
	}
	
	@Override
	protected void onExit(Creature creature)
	{
		if (creature.isPlayable())
		{
			creature.setInsideZone(ZoneId.MONSTER_TRACK, false);
		}
	}
}
