package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.QuestType;
import org.syphercore.gameserver.instancemanager.QuestManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.Containers;
import org.syphercore.gameserver.model.events.EventDispatcher;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerQuestAbort;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.network.serverpackets.QuestList;

public class RequestQuestAbort extends ClientPacket
{
	private int _questId;
	
	@Override
	protected void readImpl()
	{
		_questId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Quest qe = QuestManager.getInstance().getQuest(_questId);
		if (qe != null)
		{
			final QuestState qs = player.getQuestState(qe.getName());
			if (qs != null)
			{
				qs.setSimulated(false);
				qs.exitQuest(QuestType.REPEATABLE);
				player.sendPacket(new QuestList(player));
				
				if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_QUEST_ABORT, player, Containers.Players()))
				{
					EventDispatcher.getInstance().notifyEventAsync(new OnPlayerQuestAbort(player, _questId), player, Containers.Players());
				}
				
				qe.onQuestAborted(player);
			}
		}
	}
}