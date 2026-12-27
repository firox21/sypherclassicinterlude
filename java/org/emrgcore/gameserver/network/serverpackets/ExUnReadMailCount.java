package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.instancemanager.MailManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
