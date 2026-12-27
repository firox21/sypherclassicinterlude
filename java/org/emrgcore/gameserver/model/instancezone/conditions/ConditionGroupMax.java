package org.emrgcore.gameserver.model.instancezone.conditions;

import java.util.List;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.instancezone.InstanceTemplate;
import org.emrgcore.gameserver.network.SystemMessageId;

/**
 * Instance enter group max size
 */
public class ConditionGroupMax extends Condition
{
	public ConditionGroupMax(InstanceTemplate template, StatSet parameters, boolean onlyLeader, boolean showMessageAndHtml)
	{
		super(template, parameters, true, showMessageAndHtml);
		setSystemMessage(SystemMessageId.YOU_CANNOT_ENTER_DUE_TO_THE_PARTY_HAVING_EXCEEDED_THE_LIMIT);
	}
	
	@Override
	protected boolean test(Player player, Npc npc, List<Player> group)
	{
		return group.size() <= getLimit();
	}
	
	public int getLimit()
	{
		return getParameters().getInt("limit");
	}
}