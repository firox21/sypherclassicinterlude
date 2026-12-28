package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.instancemanager.FortManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.siege.Fort;
import org.syphercore.gameserver.network.serverpackets.ExShowFortressSiegeInfo;

public class RequestFortressSiegeInfo extends ClientPacket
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
		
		for (Fort fort : FortManager.getInstance().getForts())
		{
			if ((fort != null) && fort.getSiege().isInProgress())
			{
				player.sendPacket(new ExShowFortressSiegeInfo(fort));
			}
		}
	}
}
