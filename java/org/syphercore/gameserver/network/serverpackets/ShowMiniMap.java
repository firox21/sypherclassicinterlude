package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.sevensigns.SevenSigns;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ShowMiniMap extends ServerPacket {
	private final int _mapId;

	public ShowMiniMap(final int mapId) {
		_mapId = mapId;
	}

	public @Override void writeImpl(final GameClient client, final WritableBuffer buffer) {
		ServerPackets.SHOW_MINIMAP.writeId(this, buffer);
		buffer.writeInt(_mapId);
		buffer.writeByte(SevenSigns.getInstance().getCurrentPeriod());
	}
}