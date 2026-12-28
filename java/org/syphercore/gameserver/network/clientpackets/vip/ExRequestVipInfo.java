package org.syphercore.gameserver.network.clientpackets.vip;

import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.vip.ReceiveVipInfo;

public class ExRequestVipInfo extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		getClient().sendPacket(new ReceiveVipInfo(getPlayer()));
	}
}
