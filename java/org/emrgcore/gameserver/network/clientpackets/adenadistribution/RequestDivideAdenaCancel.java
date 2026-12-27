package org.emrgcore.gameserver.network.clientpackets.adenadistribution;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.request.AdenaDistributionRequest;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.adenadistribution.ExDivideAdenaCancel;

public class RequestDivideAdenaCancel extends ClientPacket
{
	private boolean _cancel;
	
	@Override
	protected void readImpl()
	{
		_cancel = readByte() == 0;
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (_cancel)
		{
			final AdenaDistributionRequest request = player.getRequest(AdenaDistributionRequest.class);
			for (Player p : request.getPlayers())
			{
				if (p != null)
				{
					p.sendPacket(SystemMessageId.ADENA_DISTRIBUTION_HAS_BEEN_CANCELLED);
					p.sendPacket(ExDivideAdenaCancel.STATIC_PACKET);
					p.removeRequest(AdenaDistributionRequest.class);
				}
			}
		}
	}
}
