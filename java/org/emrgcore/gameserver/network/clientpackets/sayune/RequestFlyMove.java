package org.emrgcore.gameserver.network.clientpackets.sayune;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.request.SayuneRequest;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;

public class RequestFlyMove extends ClientPacket
{
	private int _locationId;
	
	@Override
	protected void readImpl()
	{
		_locationId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final SayuneRequest request = player.getRequest(SayuneRequest.class);
		if (request == null)
		{
			return;
		}
		
		request.move(player, _locationId);
	}
}
