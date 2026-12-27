package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class TutorialShowQuestionMark extends ServerPacket
{
	private final int _markId;
	private final int _markType;
	
	public TutorialShowQuestionMark(int markId, int markType)
	{
		_markId = markId;
		_markType = markType;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.TUTORIAL_SHOW_QUESTION_MARK.writeId(this, buffer);
		buffer.writeByte(_markType);
		buffer.writeInt(_markId);
	}
}