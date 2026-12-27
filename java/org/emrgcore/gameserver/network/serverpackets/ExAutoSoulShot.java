package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExAutoSoulShot extends ServerPacket
{
	private final int _itemId;
	private final boolean _enable;
	private final int _type;
	
	/**
	 * @param itemId
	 * @param enable
	 * @param type
	 */
	public ExAutoSoulShot(int itemId, boolean enable, int type)
	{
		_itemId = itemId;
		_enable = enable;
		_type = type;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_AUTO_SOUL_SHOT.writeId(this, buffer);
		buffer.writeInt(_itemId);
		buffer.writeInt(_enable);
		buffer.writeInt(_type);
	}
}
