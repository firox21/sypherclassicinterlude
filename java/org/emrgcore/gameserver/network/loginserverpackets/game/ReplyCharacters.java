package org.emrgcore.gameserver.network.loginserverpackets.game;

import java.util.List;

import org.emrgcore.commons.network.base.BaseWritablePacket;

public class ReplyCharacters extends BaseWritablePacket
{
	public ReplyCharacters(String account, int chars, List<Long> timeToDel)
	{
		writeByte(0x08);
		writeString(account);
		writeByte(chars);
		writeByte(timeToDel.size());
		for (long time : timeToDel)
		{
			writeLong(time);
		}
	}
}
