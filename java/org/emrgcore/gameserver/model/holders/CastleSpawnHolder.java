package org.emrgcore.gameserver.model.holders;

import org.emrgcore.gameserver.model.Location;

public class CastleSpawnHolder extends Location
{
	private final int _npcId;
	
	public CastleSpawnHolder(int npcId, int x, int y, int z, int heading)
	{
		super(x, y, z, heading);
		_npcId = npcId;
		
	}
	
	public int getNpcId()
	{
		return _npcId;
	}
	
}
