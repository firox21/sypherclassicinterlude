package org.syphercore.gameserver.network.clientpackets.primeshop;

import org.syphercore.gameserver.data.xml.PrimeShopData;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;

public class RequestBRProductInfo extends ClientPacket
{
	private int _brId;
	
	@Override
	protected void readImpl()
	{
		_brId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player != null)
		{
			PrimeShopData.getInstance().showProductInfo(player, _brId);
		}
	}
}
