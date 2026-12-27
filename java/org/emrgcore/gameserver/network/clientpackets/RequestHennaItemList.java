package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.HennaEquipList;

public class RequestHennaItemList extends ClientPacket
{
	@Override
	protected void readImpl()
	{
		readInt(); // Unknown.
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player != null)
		{
			player.sendPacket(new HennaEquipList(player));
		}
	}
}
