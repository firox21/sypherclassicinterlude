package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.data.xml.ActionData;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExBasicActionList extends ServerPacket {
	public static final ExBasicActionList STATIC_PACKET = new ExBasicActionList(ActionData.getInstance().getActionIdList());

	private final int[] _actionIds;

	public ExBasicActionList(final int[] actionIds) {
		_actionIds = actionIds;
	}

	public @Override void writeImpl(GameClient client, WritableBuffer buffer) {
		ServerPackets.EX_BASIC_ACTION_LIST.writeId(this, buffer);
		buffer.writeInt(_actionIds.length);
		for (int actionId : _actionIds) {
			buffer.writeInt(actionId);
		}
	}
}