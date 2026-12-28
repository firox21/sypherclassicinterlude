package org.syphercore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.templates.PlayerTemplate;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class NewCharacterSuccess extends ServerPacket
{
	private final List<PlayerTemplate> _chars = new ArrayList<>();
	
	public void addChar(PlayerTemplate template)
	{
		_chars.add(template);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.NEW_CHARACTER_SUCCESS.writeId(this, buffer);
		buffer.writeInt(_chars.size());
		for (PlayerTemplate chr : _chars)
		{
			if (chr == null)
			{
				continue;
			}
			// TODO: Unhardcode these
			buffer.writeInt(chr.getRace().ordinal());
			buffer.writeInt(chr.getClassId().getId());
			buffer.writeInt(99);
			buffer.writeInt(chr.getBaseSTR());
			buffer.writeInt(1);
			buffer.writeInt(99);
			buffer.writeInt(chr.getBaseDEX());
			buffer.writeInt(1);
			buffer.writeInt(99);
			buffer.writeInt(chr.getBaseCON());
			buffer.writeInt(1);
			buffer.writeInt(99);
			buffer.writeInt(chr.getBaseINT());
			buffer.writeInt(1);
			buffer.writeInt(99);
			buffer.writeInt(chr.getBaseWIT());
			buffer.writeInt(1);
			buffer.writeInt(99);
			buffer.writeInt(chr.getBaseMEN());
			buffer.writeInt(1);
		}
	}
}
