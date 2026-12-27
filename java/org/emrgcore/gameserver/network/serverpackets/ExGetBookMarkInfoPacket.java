package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.TeleportBookmark;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExGetBookMarkInfoPacket extends ServerPacket
{
	private final Player _player;
	
	public ExGetBookMarkInfoPacket(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_GET_BOOK_MARK_INFO.writeId(this, buffer);
		buffer.writeInt(0); // Dummy
		buffer.writeInt(_player.getBookMarkSlot());
		buffer.writeInt(_player.getTeleportBookmarks().size());
		for (TeleportBookmark tpbm : _player.getTeleportBookmarks())
		{
			buffer.writeInt(tpbm.getId());
			buffer.writeInt(tpbm.getX());
			buffer.writeInt(tpbm.getY());
			buffer.writeInt(tpbm.getZ());
			buffer.writeString(tpbm.getName());
			buffer.writeInt(tpbm.getIcon());
			buffer.writeString(tpbm.getTag());
		}
	}
}
