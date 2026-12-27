package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.data.xml.HennaData;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.Henna;
import org.emrgcore.gameserver.network.PacketLogger;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;
import org.emrgcore.gameserver.network.serverpackets.HennaItemDrawInfo;

public class RequestHennaItemInfo extends ClientPacket
{
	private int _symbolId;
	
	@Override
	protected void readImpl()
	{
		_symbolId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Henna henna = HennaData.getInstance().getHenna(_symbolId);
		if (henna == null)
		{
			if (_symbolId != 0)
			{
				PacketLogger.warning(getClass().getSimpleName() + ": Invalid Henna Id: " + _symbolId + " from " + player);
			}
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.sendPacket(new HennaItemDrawInfo(henna, player));
	}
}
