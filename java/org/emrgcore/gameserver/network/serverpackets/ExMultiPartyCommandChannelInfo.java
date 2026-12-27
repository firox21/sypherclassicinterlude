package org.emrgcore.gameserver.network.serverpackets;

import java.util.Objects;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.CommandChannel;
import org.emrgcore.gameserver.model.Party;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExMultiPartyCommandChannelInfo extends ServerPacket
{
	private final CommandChannel _channel;
	
	public ExMultiPartyCommandChannelInfo(CommandChannel channel)
	{
		Objects.requireNonNull(channel);
		_channel = channel;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_MULTI_PARTY_COMMAND_CHANNEL_INFO.writeId(this, buffer);
		buffer.writeString(_channel.getLeader().getName());
		buffer.writeInt(0); // Channel loot 0 or 1
		buffer.writeInt(_channel.getMemberCount());
		buffer.writeInt(_channel.getParties().size());
		for (Party p : _channel.getParties())
		{
			buffer.writeString(p.getLeader().getName());
			buffer.writeInt(p.getLeaderObjectId());
			buffer.writeInt(p.getMemberCount());
		}
	}
}
