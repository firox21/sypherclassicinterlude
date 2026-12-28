package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

/**
 * Send Private (Friend) Message
 */
public class L2FriendSay extends ServerPacket
{
	private final String _sender;
	private final String _receiver;
	private final String _message;
	
	public L2FriendSay(String sender, String reciever, String message)
	{
		_sender = sender;
		_receiver = reciever;
		_message = message;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.L2_FRIEND_SAY.writeId(this, buffer);
		buffer.writeInt(0); // ??
		buffer.writeString(_receiver);
		buffer.writeString(_sender);
		buffer.writeString(_message);
	}
}
