package org.syphercore.gameserver.network.clientpackets.dailymission;

import org.syphercore.gameserver.network.clientpackets.ClientPacket;

public class RequestTodoListHTML extends ClientPacket
{
	@SuppressWarnings("unused")
	private int _tab;
	@SuppressWarnings("unused")
	private String _linkName;
	
	@Override
	protected void readImpl()
	{
		_tab = readByte();
		_linkName = readString();
	}
	
	@Override
	protected void runImpl()
	{
	}
}
