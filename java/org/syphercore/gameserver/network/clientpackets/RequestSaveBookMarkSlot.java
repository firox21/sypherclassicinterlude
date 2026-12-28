package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;

/**
 * @structure chdSdS
 */
public class RequestSaveBookMarkSlot extends ClientPacket
{
	private int icon;
	private String name;
	private String tag;
	
	@Override
	protected void readImpl()
	{
		name = readString();
		icon = readInt();
		tag = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		player.teleportBookmarkAdd(player.getX(), player.getY(), player.getZ(), icon, tag, name);
	}
}
