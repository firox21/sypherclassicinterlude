package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.util.Util;

public class RequestRecipeShopMessageSet extends ClientPacket
{
	private static final int MAX_MSG_LENGTH = 29;
	
	private String _name;
	
	@Override
	protected void readImpl()
	{
		_name = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if ((_name != null) && (_name.length() > MAX_MSG_LENGTH))
		{
			Util.handleIllegalPlayerAction(player, player + " tried to overflow recipe shop message", Config.DEFAULT_PUNISH);
			return;
		}
		
		player.setStoreName(_name);
	}
}
