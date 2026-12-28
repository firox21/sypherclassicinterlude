package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;

public class ExSendSelectedQuestZoneID extends ClientPacket
{
	private int _questZoneId;
	
	@Override
	protected void readImpl()
	{
		_questZoneId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.setQuestZoneId(_questZoneId);
	}
}
