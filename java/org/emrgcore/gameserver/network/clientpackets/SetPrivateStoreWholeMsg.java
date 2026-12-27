package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.Config;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExPrivateStoreSetWholeMsg;
import org.emrgcore.gameserver.util.Util;

public class SetPrivateStoreWholeMsg extends ClientPacket
{
	private static final int MAX_MSG_LENGTH = 29;
	
	private String _msg;
	
	@Override
	protected void readImpl()
	{
		_msg = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null) || (player.getSellList() == null))
		{
			return;
		}
		
		if ((_msg != null) && (_msg.length() > MAX_MSG_LENGTH))
		{
			Util.handleIllegalPlayerAction(player, player + " tried to overflow private store whole message", Config.DEFAULT_PUNISH);
			return;
		}
		
		player.getSellList().setTitle(_msg);
		player.sendPacket(new ExPrivateStoreSetWholeMsg(player));
	}
}
