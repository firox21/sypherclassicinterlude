package org.syphercore.gameserver.network.clientpackets;

/**
 * Format: (c) dddd d: dx d: dy d: dz d: AirShip id ??
 */
public class ExGetOnAirShip extends ClientPacket
{
	@SuppressWarnings("unused")
	private int _x;
	@SuppressWarnings("unused")
	private int _y;
	@SuppressWarnings("unused")
	private int _z;
	@SuppressWarnings("unused")
	private int _shipId;
	
	@Override
	protected void readImpl()
	{
		_x = readInt();
		_y = readInt();
		_z = readInt();
		_shipId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		// PacketLogger.info("[T1:ExGetOnAirShip] x: " + _x);
		// PacketLogger.info("[T1:ExGetOnAirShip] y: " + _y);
		// PacketLogger.info("[T1:ExGetOnAirShip] z: " + _z);
		// PacketLogger.info("[T1:ExGetOnAirShip] ship ID: " + _shipId);
	}
}
