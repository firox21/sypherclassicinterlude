package org.emrgcore.gameserver.model.zone.type;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.zone.ZoneRespawn;

public abstract class ResidenceZone extends ZoneRespawn
{
	private int _residenceId;
	
	protected ResidenceZone(int id)
	{
		super(id);
	}
	
	public void banishForeigners(int owningClanId)
	{
		for (Player temp : getPlayersInside())
		{
			if ((owningClanId != 0) && (temp.getClanId() == owningClanId))
			{
				continue;
			}
			temp.teleToLocation(getBanishSpawnLoc(), true);
		}
	}
	
	protected void setResidenceId(int residenceId)
	{
		_residenceId = residenceId;
	}
	
	public int getResidenceId()
	{
		return _residenceId;
	}
}
