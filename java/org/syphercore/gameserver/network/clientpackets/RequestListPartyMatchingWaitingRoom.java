package org.syphercore.gameserver.network.clientpackets;

import java.util.LinkedList;
import java.util.List;

import org.syphercore.gameserver.enums.ClassId;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ExListPartyMatchingWaitingRoom;

public class RequestListPartyMatchingWaitingRoom extends ClientPacket
{
	private int _page;
	private int _minLevel;
	private int _maxLevel;
	private List<ClassId> _classId; // 1 - waitlist 0 - room waitlist
	private String _query;
	
	@Override
	protected void readImpl()
	{
		_page = readInt();
		_minLevel = readInt();
		_maxLevel = readInt();
		final int size = readInt();
		if ((size > 0) && (size < 128))
		{
			_classId = new LinkedList<>();
			for (int i = 0; i < size; i++)
			{
				_classId.add(ClassId.getClassId(readInt()));
			}
		}
		if (remaining() > 0)
		{
			_query = readString();
		}
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new ExListPartyMatchingWaitingRoom(_page, _minLevel, _maxLevel, _classId, _query));
	}
}