package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExInzoneWaiting;

public class RequestInzoneWaitingTime extends ClientPacket
{
	private boolean _hide;
	
	@Override
	protected void readImpl()
	{
		_hide = readByte() == 0;
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new ExInzoneWaiting(player, _hide));
	}
}
