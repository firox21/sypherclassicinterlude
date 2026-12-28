package org.syphercore.gameserver.network.clientpackets;

/**
 * Format: (c) S S: pledge name?
 */
public class RequestPledgeExtendedInfo extends ClientPacket
{
	@Override
	protected void readImpl()
	{
		readString(); // name?
	}
	
	@Override
	protected void runImpl()
	{
	}
}
