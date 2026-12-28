package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.enums.ChatType;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class Snoop extends ServerPacket
{
	private final int _convoId;
	private final String _name;
	private final ChatType _type;
	private final String _speaker;
	private final String _msg;
	
	public Snoop(int id, String name, ChatType type, String speaker, String msg)
	{
		_convoId = id;
		_name = name;
		_type = type;
		_speaker = speaker;
		_msg = msg;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.SNOOP.writeId(this, buffer);
		buffer.writeInt(_convoId);
		buffer.writeString(_name);
		buffer.writeInt(0); // ??
		buffer.writeInt(_type.getClientId());
		buffer.writeString(_speaker);
		buffer.writeString(_msg);
	}
}