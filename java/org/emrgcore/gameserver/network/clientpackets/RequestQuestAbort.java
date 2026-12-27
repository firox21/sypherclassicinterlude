package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.enums.QuestType;
import org.emrgcore.gameserver.instancemanager.QuestManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.Containers;
import org.emrgcore.gameserver.model.events.EventDispatcher;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.creature.player.OnPlayerQuestAbort;
import org.emrgcore.gameserver.model.quest.Quest;
import org.emrgcore.gameserver.model.quest.QuestState;
import org.emrgcore.gameserver.network.serverpackets.QuestList;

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