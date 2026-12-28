package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.enums.QuestType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerQuestComplete implements IBaseEvent
{
	private final Player _player;
	private final int _questId;
	private final QuestType _questType;
	
	public OnPlayerQuestComplete(Player player, int questId, QuestType questType)
	{
		_player = player;
		_questId = questId;
		_questType = questType;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public int getQuestId()
	{
		return _questId;
	}
	
	public QuestType getQuestType()
	{
		return _questType;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_QUEST_COMPLETE;
	}
}
