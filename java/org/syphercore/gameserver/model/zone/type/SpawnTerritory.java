package org.syphercore.gameserver.model.zone.type;

import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.zone.ZoneForm;

/**
 * Just dummy zone, needs only for geometry calculations
 */
public class SpawnTerritory
{
	private final String _name;
	private final ZoneForm _territory;
	
	public SpawnTerritory(String name, ZoneForm territory)
	{
		_name = name;
		_territory = territory;
	}
	
	public String getName()
	{
		return _name;
	}
	
	public Location getRandomPoint()
	{
		return _territory.getRandomPoint();
	}
	
	public Location getCenterPoint()
	{
		return _territory.getCenterPoint();
	}
	
	public boolean isInsideZone(int x, int y, int z)
	{
		return _territory.isInsideZone(x, y, z);
	}
	
	public int getHighZ()
	{
		return _territory.getHighZ();
	}
	
	public void visualizeZone(int z)
	{
		_territory.visualizeZone(z);
	}
}