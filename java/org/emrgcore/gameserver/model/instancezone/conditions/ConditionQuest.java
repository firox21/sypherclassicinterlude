package org.emrgcore.gameserver.model.instancezone.conditions;

import org.emrgcore.gameserver.instancemanager.QuestManager;
import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.instancezone.InstanceTemplate;
import org.emrgcore.gameserver.model.quest.Quest;
import org.emrgcore.gameserver.model.quest.QuestState;
import org.emrgcore.gameserver.network.SystemMessageId;

/**
 * Instance quest condition
 */
public class ConditionQuest extends Condition
{
	public ConditionQuest(InstanceTemplate template, StatSet parameters, boolean onlyLeader, boolean showMessageAndHtml)
	{
		super(template, parameters, onlyLeader, showMessageAndHtml);
		// Set message
		setSystemMessage(SystemMessageId.C1_S_QUEST_REQUIREMENT_IS_NOT_SUFFICIENT_AND_CANNOT_BE_ENTERED, (message, player) -> message.addString(player.getName()));
	}
	
	@Override
	protected boolean test(Player player, Npc npc)
	{
		final int id = getParameters().getInt("id");
		final Quest q = QuestManager.getInstance().getQuest(id);
		if (q == null)
		{
			return false;
		}
		
		final QuestState qs = player.getQuestState(q.getName());
		if (qs == null)
		{
			return false;
		}
		
		final int cond = getParameters().getInt("cond", -1);
		return (cond == -1) || qs.isCond(cond);
	}
}
