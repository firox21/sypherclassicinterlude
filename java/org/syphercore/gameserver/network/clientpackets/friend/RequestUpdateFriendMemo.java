package org.syphercore.gameserver.network.clientpackets.friend;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.friend.ExFriendDetailInfo;

public class RequestUpdateFriendMemo extends ClientPacket
{
	private String _name;
	private String _memo;
	
	@Override
	protected void readImpl()
	{
		_name = readString();
		_memo = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.updateFriendMemo(_name, _memo);
		player.sendPacket(new ExFriendDetailInfo(player, _name));
	}
}
