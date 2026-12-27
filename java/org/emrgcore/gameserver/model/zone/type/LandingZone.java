package org.emrgcore.gameserver.model.zone.type;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.zone.ZoneId;
import org.emrgcore.gameserver.model.zone.ZoneType;

/**
 * A landing zone
 */
public class LandingZone extends ZoneType
{
	public LandingZone(int id)
	{
		super(id);
	}
	
	@Override
	protected void onEnter(Creature creature)
	{
		if (creature.isPlayer())
		{
			creature.setInsideZone(ZoneId.LANDING, true);
		}
	}
	
	@Override
	protected void onExit(Creature creature)
	{
		if (creature.isPlayer())
		{
			creature.setInsideZone(ZoneId.LANDING, false);
		}
	}
}
