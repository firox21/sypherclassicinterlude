package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.data.xml.HennaData;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.Henna;
import org.emrgcore.gameserver.network.PacketLogger;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;
import org.emrgcore.gameserver.network.serverpackets.HennaItemRemoveInfo;

public class RequestHennaItemRemoveInfo extends ClientPacket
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
		if ((player == null) || (_symbolId == 0))
		{
			return;
		}
		
		final Henna henna = HennaData.getInstance().getHenna(_symbolId);
		if (henna == null)
		{
			PacketLogger.warning(getClass().getName() + ": Invalid Henna Id: " + _symbolId + " from " + player);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.sendPacket(new HennaItemRemoveInfo(henna, player));
	}
}
