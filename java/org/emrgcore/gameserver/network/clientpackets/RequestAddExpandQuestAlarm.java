package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.instancemanager.QuestManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.quest.Quest;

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
