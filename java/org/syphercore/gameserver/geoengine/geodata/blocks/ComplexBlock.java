package org.syphercore.gameserver.geoengine.geodata.blocks;

import java.nio.ByteBuffer;

import org.syphercore.gameserver.geoengine.geodata.Cell;
import org.syphercore.gameserver.geoengine.geodata.IBlock;

public class ComplexBlock implements IBlock
{
	private final short[] _data;
	
	public ComplexBlock(ByteBuffer bb)
	{
		_data = new short[IBlock.BLOCK_CELLS];
		for (int cellOffset = 0; cellOffset < IBlock.BLOCK_CELLS; cellOffset++)
		{
			_data[cellOffset] = bb.getShort();
		}
	}
	
	private short getCellData(int geoX, int geoY)
	{
		return _data[((geoX % IBlock.BLOCK_CELLS_X) * IBlock.BLOCK_CELLS_Y) + (geoY % IBlock.BLOCK_CELLS_Y)];
	}
	
	private byte getCellNSWE(int geoX, int geoY)
	{
		return (byte) (getCellData(geoX, geoY) & 0x000F);
	}
	
	private int getCellHeight(int geoX, int geoY)
	{
		return (short) (getCellData(geoX, geoY) & 0x0FFF0) >> 1;
	}
	
	@Override
	public boolean checkNearestNswe(int geoX, int geoY, int worldZ, int nswe)
	{
		return (getCellNSWE(geoX, geoY) & nswe) == nswe;
	}
	
	@Override
	public void setNearestNswe(int geoX, int geoY, int worldZ, byte nswe)
	{
		final short currentNswe = getNearestNswe(geoX, geoY, worldZ);
		if ((currentNswe & nswe) == 0)
		{
			final short currentHeight = (short) getCellHeight(geoX, geoY);
			final short encodedHeight = (short) (currentHeight << 1); // Shift left by 1 bit.
			final short newNswe = (short) (currentNswe | nswe); // Add NSWE.
			final short newCombinedData = (short) (encodedHeight | newNswe); // Combine height and NSWE.
			_data[((geoX % IBlock.BLOCK_CELLS_X) * IBlock.BLOCK_CELLS_Y) + (geoY % IBlock.BLOCK_CELLS_Y)] = (short) (newCombinedData & 0xffff);
		}
	}
	
	@Override
	public void unsetNearestNswe(int geoX, int geoY, int worldZ, byte nswe)
	{
		final short currentNswe = getNearestNswe(geoX, geoY, worldZ);
		if ((currentNswe & nswe) != 0)
		{
			final short currentHeight = (short) getCellHeight(geoX, geoY);
			final short encodedHeight = (short) (currentHeight << 1); // Shift left by 1 bit.
			final short newNswe = (short) (currentNswe & ~nswe); // Subtract NSWE.
			final short newCombinedData = (short) (encodedHeight | newNswe); // Combine height and NSWE.
			_data[((geoX % IBlock.BLOCK_CELLS_X) * IBlock.BLOCK_CELLS_Y) + (geoY % IBlock.BLOCK_CELLS_Y)] = (short) (newCombinedData & 0xffff);
		}
	}
	
	@Override
	public short getNearestNswe(int geoX, int geoY, int worldZ)
	{
		short nswe = 0;
		if (checkNearestNswe(geoX, geoY, worldZ, Cell.NSWE_NORTH))
		{
			nswe = (short) (nswe | Cell.NSWE_NORTH);
		}
		
		if (checkNearestNswe(geoX, geoY, worldZ, Cell.NSWE_EAST))
		{
			nswe = (short) (nswe | Cell.NSWE_EAST);
		}
		
		if (checkNearestNswe(geoX, geoY, worldZ, Cell.NSWE_SOUTH))
		{
			nswe = (short) (nswe | Cell.NSWE_SOUTH);
		}
		
		if (checkNearestNswe(geoX, geoY, worldZ, Cell.NSWE_WEST))
		{
			nswe = (short) (nswe | Cell.NSWE_WEST);
		}
		
		return nswe;
	}
	
	@Override
	public int getNearestZ(int geoX, int geoY, int worldZ)
	{
		return getCellHeight(geoX, geoY);
	}
	
	@Override
	public int getNextLowerZ(int geoX, int geoY, int worldZ)
	{
		final int cellHeight = getCellHeight(geoX, geoY);
		return cellHeight <= worldZ ? cellHeight : worldZ;
	}
	
	@Override
	public int getNextHigherZ(int geoX, int geoY, int worldZ)
	{
		final int cellHeight = getCellHeight(geoX, geoY);
		return cellHeight >= worldZ ? cellHeight : worldZ;
	}
	
	public short[] getData()
	{
		return _data;
	}
}
