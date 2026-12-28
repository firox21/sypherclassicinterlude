package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.instancemanager.MailManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExUnReadMailCount extends ServerPacket
{
	private final int _mailUnreadCount;
	
	public ExUnReadMailCount(Player player)
	{
		_mailUnreadCount = (int) MailManager.getInstance().getUnreadCount(player);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_UN_READ_MAIL_COUNT.writeId(this, buffer);
		buffer.writeInt(_mailUnreadCount);
	}
}
