package org.syphercore.gameserver.geoengine.geodata.blocks;

import java.nio.ByteBuffer;

import org.syphercore.gameserver.geoengine.geodata.Cell;
import org.syphercore.gameserver.geoengine.geodata.IBlock;

public class FlatBlock implements IBlock
{
	private final short _height;
	
	public FlatBlock(ByteBuffer bb)
	{
		_height = bb.getShort();
	}
	
	@Override
	public boolean checkNearestNswe(int geoX, int geoY, int worldZ, int nswe)
	{
		return true;
	}
	
	@Override
	public void setNearestNswe(int geoX, int geoY, int worldZ, byte nswe)
	{
		throw new RuntimeException("Cannot set NSWE on a flat block!");
	}
	
	@Override
	public void unsetNearestNswe(int geoX, int geoY, int worldZ, byte nswe)
	{
		throw new RuntimeException("Cannot unset NSWE on a flat block!");
	}
	
	@Override
	public short getNearestNswe(int geoX, int geoY, int worldZ)
	{
		return Cell.NSWE_ALL;
	}
	
	@Override
	public int getNearestZ(int geoX, int geoY, int worldZ)
	{
		return _height;
	}
	
	@Override
	public int getNextLowerZ(int geoX, int geoY, int worldZ)
	{
		return _height <= worldZ ? _height : worldZ;
	}
	
	@Override
	public int getNextHigherZ(int geoX, int geoY, int worldZ)
	{
		return _height >= worldZ ? _height : worldZ;
	}
	
	public short getHeight()
	{
		return _height;
	}
}
