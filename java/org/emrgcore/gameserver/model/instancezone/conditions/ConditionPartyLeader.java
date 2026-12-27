package org.emrgcore.gameserver.model.instancezone.conditions;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.instancezone.InstanceTemplate;
import org.emrgcore.gameserver.network.SystemMessageId;

/**
 * Instance party leader condition
 */
public class ConditionPartyLeader extends Condition
{
	public ConditionPartyLeader(InstanceTemplate template, StatSet parameters, boolean onlyLeader, boolean showMessageAndHtml)
	{
		super(template, parameters, true, showMessageAndHtml);
		setSystemMessage(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
	}
	
	@Override
	public boolean test(Player player, Npc npc)
	{
		return player.isInParty() && player.getParty().isLeader(player);
	}
}