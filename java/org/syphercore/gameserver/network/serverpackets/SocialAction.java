package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class SocialAction extends ServerPacket {
	// TODO: Enum
	public static final int LEVEL_UP = 2122;
	public static final int GIVE_HERO = 20016;

	private final int _objectId;
	private final int _actionId;

	public SocialAction(final int objectId, final int actionId) {
		_objectId = objectId;
		_actionId = actionId;
	}

	public @Override void writeImpl(final GameClient client, final WritableBuffer buffer) {
		ServerPackets.SOCIAL_ACTION.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_actionId);
		buffer.writeInt(0x00); // TODO: Find me!
	}

	public @Override final boolean canBeDropped(final GameClient client) {
		return true;
	}
}