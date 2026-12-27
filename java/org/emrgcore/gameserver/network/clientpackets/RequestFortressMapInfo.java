package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.instancemanager.FortManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.siege.Fort;
import org.emrgcore.gameserver.network.PacketLogger;
import org.emrgcore.gameserver.network.serverpackets.ActionFailed;
import org.emrgcore.gameserver.network.serverpackets.ExShowFortressMapInfo;

public class RequestFortressMapInfo extends ClientPacket
{
	private int _fortressId;
	
	@Override
	protected void readImpl()
	{
		_fortressId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Fort fort = FortManager.getInstance().getFortById(_fortressId);
		if (fort == null)
		{
			PacketLogger.warning("Fort is not found with id (" + _fortressId + ") in all forts with size of (" + FortManager.getInstance().getForts().size() + ") called by player (" + player + ")");
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.sendPacket(new ExShowFortressMapInfo(fort));
	}
}
