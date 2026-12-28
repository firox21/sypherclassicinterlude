package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.network.PacketLogger;

/**
 * Format: (ch) S
 */
public class RequestPCCafeCouponUse extends ClientPacket
{
	private String _str;
	
	@Override
	protected void readImpl()
	{
		_str = readString();
	}
	
	@Override
	protected void runImpl()
	{
		PacketLogger.info("C5: RequestPCCafeCouponUse: S: " + _str);
	}
}
