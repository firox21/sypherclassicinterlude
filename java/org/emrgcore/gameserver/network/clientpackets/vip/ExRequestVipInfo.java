package org.emrgcore.gameserver.network.clientpackets.vip;

import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.vip.ReceiveVipInfo;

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
