package org.syphercore.gameserver.network.clientpackets;

/**
 * Format: (c) ddd d: dx d: dy d: dz
 */
public class MoveWithDelta extends ClientPacket
{
	@SuppressWarnings("unused")
	private int _dx;
	@SuppressWarnings("unused")
	private int _dy;
	@SuppressWarnings("unused")
	private int _dz;
	
	@Override
	protected void readImpl()
	{
		_dx = readInt();
		_dy = readInt();
		_dz = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		// TODO this
	}
}
