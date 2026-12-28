package org.syphercore.gameserver.network.serverpackets;

import java.util.Set;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExShowContactList extends ServerPacket
{
	private final Set<String> _contacts;
	
	public ExShowContactList(Player player)
	{
		_contacts = player.getContactList().getAllContacts();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_RECEIVE_SHOW_POST_FRIEND.writeId(this, buffer);
		buffer.writeInt(_contacts.size());
		_contacts.forEach(buffer::writeString);
	}
}
