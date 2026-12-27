package org.emrgcore.gameserver.model.zone.type;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.zone.ZoneId;
import org.emrgcore.gameserver.model.zone.ZoneType;

/**
 * Zone where store is not allowed.
 */
public class NoStoreZone extends ZoneType
{
	public NoStoreZone(int id)
	{
		super(id);
	}
	
	@Override
	protected void onEnter(Creature creature)
	{
		if (creature.isPlayer())
		{
			creature.setInsideZone(ZoneId.NO_STORE, true);
		}
	}
	
	@Override
	protected void onExit(Creature creature)
	{
		if (creature.isPlayer())
		{
			creature.setInsideZone(ZoneId.NO_STORE, false);
		}
	}
}
