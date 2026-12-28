package org.syphercore.gameserver.model.instancezone.conditions;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.instancezone.InstanceTemplate;
import org.syphercore.gameserver.network.SystemMessageId;

/**
 * Instance party condition
 */
public class ConditionParty extends Condition
{
	public ConditionParty(InstanceTemplate template, StatSet parameters, boolean onlyLeader, boolean showMessageAndHtml)
	{
		super(template, parameters, true, showMessageAndHtml);
		setSystemMessage(SystemMessageId.YOU_ARE_NOT_CURRENTLY_IN_A_PARTY_SO_YOU_CANNOT_ENTER);
	}
	
	@Override
	public boolean test(Player player, Npc npc)
	{
		return player.isInParty();
	}
}
