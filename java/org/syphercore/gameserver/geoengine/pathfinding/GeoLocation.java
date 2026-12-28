package org.syphercore.gameserver.geoengine.pathfinding;

import org.syphercore.gameserver.geoengine.GeoEngine;
import org.syphercore.gameserver.geoengine.geodata.Cell;

public class GeoLocation
{
	private int _x;
	private int _y;
	private int _nswe;
	private int _geoHeight;
	
	public GeoLocation(int x, int y, int z)
	{
		set(x, y, z);
	}
	
	public void set(int x, int y, int z)
	{
		_x = x;
		_y = y;
		_nswe = 0; // Reset the bitmask.
		
		// Set the NSWE bitmask based on movement possibilities.
		final GeoEngine geoEngine = GeoEngine.getInstance();
		if (geoEngine.checkNearestNswe(x, y, z, Cell.NSWE_NORTH))
		{
			_nswe |= Cell.NSWE_NORTH;
		}
		if (geoEngine.checkNearestNswe(x, y, z, Cell.NSWE_EAST))
		{
			_nswe |= Cell.NSWE_EAST;
		}
		if (geoEngine.checkNearestNswe(x, y, z, Cell.NSWE_SOUTH))
		{
			_nswe |= Cell.NSWE_SOUTH;
		}
		if (geoEngine.checkNearestNswe(x, y, z, Cell.NSWE_WEST))
		{
			_nswe |= Cell.NSWE_WEST;
		}
		
		_geoHeight = geoEngine.getNearestZ(x, y, z);
	}
	
	public boolean canGoNorth()
	{
		return (_nswe & Cell.NSWE_NORTH) != 0;
	}
	
	public boolean canGoEast()
	{
		return (_nswe & Cell.NSWE_EAST) != 0;
	}
	
	public boolean canGoSouth()
	{
		return (_nswe & Cell.NSWE_SOUTH) != 0;
	}
	
	public boolean canGoWest()
	{
		return (_nswe & Cell.NSWE_WEST) != 0;
	}
	
	public boolean canGoNone()
	{
		return _nswe == 0;
	}
	
	public boolean canGoAll()
	{
		return _nswe == Cell.NSWE_ALL;
	}
	
	public int getX()
	{
		return GeoEngine.getWorldX(_x);
	}
	
	public int getY()
	{
		return GeoEngine.getWorldY(_y);
	}
	
	public int getZ()
	{
		return _geoHeight;
	}
	
	public void setZ(short z)
	{
	}
	
	public int getNodeX()
	{
		return _x;
	}
	
	public int getNodeY()
	{
		return _y;
	}
	
	@Override
	public int hashCode()
	{
		final int prime = 31;
		int result = 1;
		result = (prime * result) + _x;
		result = (prime * result) + _y;
		
		// Combine the geo height and the NSWE bitmask into the hash.
		result = (prime * result) + (((_geoHeight & 0xFFFF) << 1) | _nswe);
		
		return result;
	}
	
	@Override
	public boolean equals(Object obj)
	{
		if (this == obj)
		{
			return true;
		}
		
		if ((obj == null) || (getClass() != obj.getClass()))
		{
			return false;
		}
		
		// Compare _x, _y, _geoHeight, and the bitmask _nswe directly.
		final GeoLocation other = (GeoLocation) obj;
		return (_x == other._x) && (_y == other._y) && (_geoHeight == other._geoHeight) && (_nswe == other._nswe);
	}
}