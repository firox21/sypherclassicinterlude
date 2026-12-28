package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExBRNewIconCashBtnWnd extends ServerPacket
{
	private final short _active;
	
	public ExBRNewIconCashBtnWnd(short active)
	{
		_active = active;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_BR_NEW_ICON_CASH_BTN_WND.writeId(this, buffer);
		buffer.writeShort(_active);
	}
}
