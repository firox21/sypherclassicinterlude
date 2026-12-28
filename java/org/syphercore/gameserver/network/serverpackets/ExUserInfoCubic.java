package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExUserInfoCubic extends ServerPacket {
	private final Player _player;

	public ExUserInfoCubic(final Player player) {
		_player = player;
	}

	public @Override void writeImpl(GameClient client, WritableBuffer buffer) {
		ServerPackets.EX_USER_INFO_CUBIC.writeId(this, buffer);
		buffer.writeInt(_player.getObjectId());
		buffer.writeShort(_player.getCubics().size());
		_player.getCubics().keySet().forEach(buffer::writeShort);
		buffer.writeInt(_player.getAgathionId());
	}
}
