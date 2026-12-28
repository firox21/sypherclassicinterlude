package org.syphercore.gameserver.model.instancezone.conditions;

import org.syphercore.gameserver.model.AbstractPlayerGroup;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.instancezone.InstanceTemplate;
import org.syphercore.gameserver.network.SystemMessageId;

/**
 * Command channel leader condition
 */
public class ConditionCommandChannelLeader extends Condition
{
	public ConditionCommandChannelLeader(InstanceTemplate template, StatSet parameters, boolean onlyLeader, boolean showMessageAndHtml)
	{
		super(template, parameters, true, showMessageAndHtml);
		setSystemMessage(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
	}
	
	@Override
	public boolean test(Player player, Npc npc)
	{
		final AbstractPlayerGroup group = player.getCommandChannel();
		return (group != null) && group.isLeader(player);
	}
}