package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;

/**
 * @structure chddSdS
 */
public class RequestModifyBookMarkSlot extends ClientPacket
{
	private int _id;
	private int _icon;
	private String _name;
	private String _tag;
	
	@Override
	protected void readImpl()
	{
		_id = readInt();
		_name = readString();
		_icon = readInt();
		_tag = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.teleportBookmarkModify(_id, _icon, _tag, _name);
	}
}
