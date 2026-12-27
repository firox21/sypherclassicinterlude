package org.emrgcore.gameserver.network.serverpackets;

import java.util.Set;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExMPCCPartymasterList extends ServerPacket
{
	private final Set<String> _leadersName;
	
	public ExMPCCPartymasterList(Set<String> leadersName)
	{
		_leadersName = leadersName;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_MPCC_PARTYMASTER_LIST.writeId(this, buffer);
		buffer.writeInt(_leadersName.size());
		_leadersName.forEach(buffer::writeString);
	}
}
