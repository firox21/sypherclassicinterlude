package org.emrgcore.gameserver.model.instancezone.conditions;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.instancezone.InstanceTemplate;

/**
 * Instance no party condition
 */
public class ConditionNoParty extends Condition
{
	public ConditionNoParty(InstanceTemplate template, StatSet parameters, boolean onlyLeader, boolean showMessageAndHtml)
	{
		super(template, parameters, true, showMessageAndHtml);
	}
	
	@Override
	public boolean test(Player player, Npc npc)
	{
		return !player.isInParty();
	}
}
