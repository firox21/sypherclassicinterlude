package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.QuestState;

public class RequestTutorialClientEvent extends ClientPacket
{
	int _eventId = 0;
	
	@Override
	protected void readImpl()
	{
		_eventId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		// TODO: UNHARDCODE ME!
		final QuestState qs = player.getQuestState("255_Tutorial");
		if (qs != null)
		{
			qs.getQuest().notifyEvent("CE" + _eventId + "", null, player);
		}
	}
}
