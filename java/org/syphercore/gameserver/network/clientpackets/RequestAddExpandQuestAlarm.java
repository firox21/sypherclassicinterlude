package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.instancemanager.QuestManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.quest.Quest;

public class RequestAddExpandQuestAlarm extends ClientPacket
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
		
		final Quest quest = QuestManager.getInstance().getQuest(_questId);
		if (quest != null)
		{
			quest.sendNpcLogList(player);
		}
	}
}
