package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

/**
 * Dialog with input field<br>
 * type 0 = char name (Selection screen)<br>
 * type 1 = clan name
 */
public class ExNeedToChangeName extends ServerPacket
{
	private final int _type;
	private final int _subType;
	private final String _name;
	
	public ExNeedToChangeName(int type, int subType, String name)
	{
		_type = type;
		_subType = subType;
		_name = name;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_NEED_TO_CHANGE_NAME.writeId(this, buffer);
		buffer.writeInt(_type);
		buffer.writeInt(_subType);
		buffer.writeString(_name);
	}
}
