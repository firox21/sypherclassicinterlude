package handlers.effecthandlers;

import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * Call Party effect implementation.
 */
public class CallParty extends AbstractEffect
{
	public CallParty(StatSet params)
	{
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		final Party party = effector.getParty();
		if (party == null)
		{
			return;
		}
		
		for (Player partyMember : party.getMembers())
		{
			if (CallPc.checkSummonTargetStatus(partyMember, effector.asPlayer()) && (effector != partyMember))
			{
				partyMember.teleToLocation(effector.getLocation(), true);
			}
		}
	}
}
