package org.syphercore.gameserver.model.zone.type;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.model.zone.ZoneRespawn;

/**
 * based on Kerberos work for custom CastleTeleportZone
 */
public class ResidenceTeleportZone extends ZoneRespawn
{
	private int _residenceId;
	
	public ResidenceTeleportZone(int id)
	{
		super(id);
	}
	
	@Override
	public void setParameter(String name, String value)
	{
		if (name.equals("residenceId"))
		{
			_residenceId = Integer.parseInt(value);
		}
		else
		{
			super.setParameter(name, value);
		}
	}
	
	@Override
	protected void onEnter(Creature creature)
	{
		creature.setInsideZone(ZoneId.NO_SUMMON_FRIEND, true); // FIXME: Custom ?
	}
	
	@Override
	protected void onExit(Creature creature)
	{
		creature.setInsideZone(ZoneId.NO_SUMMON_FRIEND, false); // FIXME: Custom ?
	}
	
	@Override
	public void oustAllPlayers()
	{
		for (Player player : getPlayersInside())
		{
			if ((player != null) && player.isOnline())
			{
				player.teleToLocation(getSpawnLoc(), 200);
			}
		}
	}
	
	public int getResidenceId()
	{
		return _residenceId;
	}
}
