package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.instancemanager.FortManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.siege.Fort;
import org.emrgcore.gameserver.network.serverpackets.ExShowFortressSiegeInfo;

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
