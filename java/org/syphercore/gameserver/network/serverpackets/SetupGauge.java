package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class SetupGauge extends ServerPacket {
	public static final int BLUE = 0;
	public static final int RED = 1;
	public static final int CYAN = 2;

	private final int _dat1;
	private final int _time;
	private final int _time2;
	private final int _objectId;

	public SetupGauge(final int objectId, final int dat1, final int time) {
		_objectId = objectId;
		_dat1 = dat1; // color 0-blue 1-red 2-cyan 3-green
		_time = time;
		_time2 = time;
	}

	public SetupGauge(final int objectId, final int color, final int currentTime, final int maxTime) {
		_objectId = objectId;
		_dat1 = color; // color 0-blue 1-red 2-cyan 3-green
		_time = currentTime;
		_time2 = maxTime;
	}

	public @Override void writeImpl(final GameClient client, final WritableBuffer buffer) {
		ServerPackets.SETUP_GAUGE.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_dat1);
		buffer.writeInt(_time);
		buffer.writeInt(_time2);
	}
}
