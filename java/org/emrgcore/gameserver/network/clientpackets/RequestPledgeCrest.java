package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.PledgeCrest;

public class RequestPledgeCrest extends ClientPacket
{
	private int _crestId;
	
	@Override
	protected void readImpl()
	{
		_crestId = readInt();
		readInt(); // Clan id.
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new PledgeCrest(_crestId));
	}
}
