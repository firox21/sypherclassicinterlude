package org.emrgcore.gameserver.model.instancezone.conditions;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.instancezone.InstanceTemplate;
import org.emrgcore.gameserver.network.SystemMessageId;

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
