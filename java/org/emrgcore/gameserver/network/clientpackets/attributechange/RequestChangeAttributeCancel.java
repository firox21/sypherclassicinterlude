package org.emrgcore.gameserver.network.clientpackets.attributechange;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.attributechange.ExChangeAttributeFail;

public class RequestChangeAttributeCancel extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		player.sendPacket(ExChangeAttributeFail.STATIC);
	}
}